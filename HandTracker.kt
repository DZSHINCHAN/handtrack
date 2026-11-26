package com.handvision.app.tracking

import android.content.Context
import android.graphics.Bitmap
import android.os.SystemClock
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.framework.image.MPImage
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarkerResult
import com.handvision.app.analysis.Gesture
import com.handvision.app.analysis.GestureSmoother
import com.handvision.app.analysis.HandAnalyzer
import com.handvision.app.analysis.LandmarkSmoother
import com.handvision.app.analysis.Pt
import com.handvision.app.settings.TrackingQuality
import kotlin.math.abs
import kotlin.math.hypot

/**
 * Wraps Google's MediaPipe Hand Landmarker (runs 100% on the phone, no internet).
 *
 * Frames go in through [detect]; results come back on a MediaPipe thread through
 * [onFrame] after smoothing and gesture analysis.
 */
class HandTracker(
    context: Context,
    quality: TrackingQuality,
    private val onFrame: (TrackingFrame) -> Unit,
    private val onError: (String) -> Unit
) {
    private val lock = Any()
    private var landmarker: HandLandmarker? = null
    private var lastTimestamp = 0L

    // Settings that can change without rebuilding the model.
    @Volatile var frontCamera: Boolean = true
    @Volatile var gestureEnabled: Boolean = true
    private val minAlpha = quality.minAlpha

    // Per-hand state (keyed "Left#0", "Right#0"...).
    private val landmarkSmoothers = HashMap<String, LandmarkSmoother>()
    private val gestureSmoothers = HashMap<String, GestureSmoother>()
    private val lastPalm = HashMap<String, Pt>()
    private val lastPalmTime = HashMap<String, Long>()
    private var fpsEma = 0f
    private var lastResultTime = 0L

    init {
        try {
            val base = BaseOptions.builder().setModelAssetPath(MODEL_ASSET).build()
            val options = HandLandmarker.HandLandmarkerOptions.builder()
                .setBaseOptions(base)
                .setRunningMode(RunningMode.LIVE_STREAM)
                .setNumHands(2)
                .setMinHandDetectionConfidence(quality.minConfidence)
                .setMinHandPresenceConfidence(quality.minConfidence)
                .setMinTrackingConfidence(quality.minConfidence)
                .setResultListener { result, input -> handleResult(result, input) }
                .setErrorListener { e -> onError(e.message ?: "Hand tracking error") }
                .build()
            landmarker = HandLandmarker.createFromOptions(context.applicationContext, options)
        } catch (e: Exception) {
            onError(
                "Could not start the hand-tracking model (${e.message}). " +
                    "Make sure hand_landmarker.task is inside app/src/main/assets."
            )
        }
    }

    val isReady: Boolean get() = landmarker != null

    /** Send one upright camera frame for analysis. Returns immediately. */
    fun detect(bitmap: Bitmap) {
        synchronized(lock) {
            val lm = landmarker ?: return
            // MediaPipe requires strictly increasing timestamps.
            var ts = SystemClock.uptimeMillis()
            if (ts <= lastTimestamp) ts = lastTimestamp + 1
            lastTimestamp = ts
            try {
                lm.detectAsync(BitmapImageBuilder(bitmap).build(), ts)
            } catch (e: Exception) {
                onError(e.message ?: "Hand tracking error")
            }
        }
    }

    fun close() {
        synchronized(lock) {
            try { landmarker?.close() } catch (_: Exception) { }
            landmarker = null
        }
    }

    private fun handleResult(result: HandLandmarkerResult, input: MPImage) {
        val now = SystemClock.uptimeMillis()
        val w = input.width
        val h = input.height

        // FPS (smoothed).
        if (lastResultTime != 0L) {
            val inst = 1000f / (now - lastResultTime).coerceAtLeast(1L)
            fpsEma = if (fpsEma == 0f) inst else fpsEma * 0.85f + inst * 0.15f
        }
        lastResultTime = now

        val hands = ArrayList<HandData>()
        val seen = HashSet<String>()
        val occurrences = HashMap<String, Int>()

        for (i in result.landmarks().indices) {
            val lm = result.landmarks()[i]
            val category = result.handedness().getOrNull(i)?.firstOrNull()
            var label = category?.categoryName() ?: "Right"
            // MediaPipe assumes a mirrored (selfie) image. We mirror the front camera before
            // detection, so its labels are already correct; rear-camera labels must be swapped.
            if (!frontCamera) label = if (label == "Left") "Right" else "Left"

            val n = occurrences.merge(label, 1, Int::plus)!! - 1
            val key = "$label#$n"
            seen += key

            val raw = lm.map { Pt(it.x(), it.y(), it.z()) }
            val smoothed = landmarkSmoothers.getOrPut(key) { LandmarkSmoother(minAlpha) }.smooth(raw)
            val metrics = HandAnalyzer.analyze(smoothed, w, h) ?: continue

            val gestureSmoother = gestureSmoothers.getOrPut(key) { GestureSmoother() }
            val gesture: Gesture
            val gestureConf: Float
            if (gestureEnabled) {
                gesture = gestureSmoother.update(metrics.gesture, metrics.gestureConfidence)
                gestureConf = gestureSmoother.confidence
            } else {
                gestureSmoother.reset()
                gesture = Gesture.NONE
                gestureConf = 0f
            }

            // Movement of the palm centre.
            var speed = 0f
            var direction = "Still"
            val prev = lastPalm[key]
            val prevT = lastPalmTime[key]
            if (prev != null && prevT != null && now > prevT) {
                val dt = (now - prevT) / 1000f
                val dx = metrics.palmCenter.x - prev.x
                val dy = metrics.palmCenter.y - prev.y
                speed = hypot(dx, dy) / dt
                direction = if (speed < 0.08f) "Still"
                else if (abs(dx) > abs(dy)) (if (dx > 0) "Right" else "Left")
                else (if (dy > 0) "Down" else "Up")
            }
            lastPalm[key] = metrics.palmCenter
            lastPalmTime[key] = now

            hands += HandData(
                key = key, label = label, score = category?.score() ?: 0f,
                landmarks = smoothed, metrics = metrics,
                gesture = gesture, gestureConfidence = gestureConf,
                speed = speed, direction = direction
            )
        }

        // Forget hands that left the picture so a returning hand starts fresh.
        landmarkSmoothers.keys.retainAll(seen)
        gestureSmoothers.keys.retainAll(seen)
        lastPalm.keys.retainAll(seen)
        lastPalmTime.keys.retainAll(seen)

        onFrame(
            TrackingFrame(
                hands = hands,
                fps = fpsEma.toInt(),
                latencyMs = (now - result.timestampMs()).coerceAtLeast(0L),
                imageWidth = w,
                imageHeight = h
            )
        )
    }

    companion object {
        const val MODEL_ASSET = "hand_landmarker.task"
    }
}
