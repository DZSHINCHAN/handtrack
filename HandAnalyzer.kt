package com.handvision.app.analysis

import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.sqrt

/**
 * Turns the 21 MediaPipe hand landmarks into finger states, palm position,
 * rotation, pinch distance and a raw (unsmoothed) gesture guess.
 *
 * Landmark numbering (MediaPipe): 0 wrist, 1-4 thumb, 5-8 index, 9-12 middle,
 * 13-16 ring, 17-20 pinky (each finger: MCP, PIP, DIP, TIP).
 */
object HandAnalyzer {

    private const val WRIST = 0
    private const val THUMB_MCP = 2
    private const val THUMB_IP = 3
    private const val THUMB_TIP = 4
    private const val INDEX_MCP = 5
    private const val INDEX_TIP = 8
    private const val MIDDLE_MCP = 9

    private const val FINGER_EXTENDED_ANGLE = 148f
    private const val FINGER_CURLED_ANGLE = 115f
    private const val THUMB_EXTENDED_ANGLE = 145f
    private const val PINCH_RATIO = 0.32f

    fun analyze(normalised: List<Pt>, imageWidth: Int, imageHeight: Int): HandMetrics? {
        if (normalised.size < 21 || imageWidth <= 0 || imageHeight <= 0) return null

        // Work in "pixel" space so distances/angles are not distorted by the image aspect ratio.
        val p = normalised.map { Pt(it.x * imageWidth, it.y * imageHeight, it.z * imageWidth) }
        val palm = dist(p[WRIST], p[MIDDLE_MCP]).coerceAtLeast(1e-3f)

        // ---- Thumb -------------------------------------------------------
        val thumbAngle = angle(p[THUMB_MCP], p[THUMB_IP], p[THUMB_TIP])
        val thumbToIndexMcp = dist(p[THUMB_TIP], p[INDEX_MCP]) / palm
        val thumbExt = thumbAngle >= THUMB_EXTENDED_ANGLE && thumbToIndexMcp >= 0.45f
        val thumbState = when {
            thumbExt -> FingerState.EXTENDED
            thumbAngle < 110f || thumbToIndexMcp < 0.35f -> FingerState.CURLED
            else -> FingerState.BENT
        }
        val fingers = ArrayList<FingerInfo>(5)
        fingers += FingerInfo(
            FingerName.THUMB, thumbState,
            (((180f - thumbAngle) / 120f).coerceIn(0f, 1f) * 100f).toInt(),
            thumbExt, thumbAngle
        )

        // ---- Index, middle, ring, pinky ----------------------------------
        val names = listOf(FingerName.INDEX, FingerName.MIDDLE, FingerName.RING, FingerName.PINKY)
        val bases = listOf(5, 9, 13, 17)
        for (i in names.indices) {
            val b = bases[i]
            val aPip = angle(p[b], p[b + 1], p[b + 2])
            val aDip = angle(p[b + 1], p[b + 2], p[b + 3])
            val a = 0.6f * aPip + 0.4f * aDip
            val tipFarther = dist(p[b + 3], p[WRIST]) > dist(p[b + 1], p[WRIST])
            val ext = a >= FINGER_EXTENDED_ANGLE && tipFarther
            val state = when {
                ext -> FingerState.EXTENDED
                a < FINGER_CURLED_ANGLE || !tipFarther -> FingerState.CURLED
                else -> FingerState.BENT
            }
            fingers += FingerInfo(
                names[i], state,
                (((180f - a) / 120f).coerceIn(0f, 1f) * 100f).toInt(),
                ext, a
            )
        }

        // ---- Palm centre, rotation, pinch --------------------------------
        val ids = intArrayOf(0, 5, 9, 13, 17)
        val palmCenter = Pt(
            ids.map { normalised[it].x }.average().toFloat(),
            ids.map { normalised[it].y }.average().toFloat(),
            ids.map { normalised[it].z }.average().toFloat()
        )
        val dx = p[MIDDLE_MCP].x - p[WRIST].x
        val dy = p[MIDDLE_MCP].y - p[WRIST].y
        val rotation = Math.toDegrees(atan2(dx.toDouble(), (-dy).toDouble())).toFloat()
        val pinchRatio = dist(p[THUMB_TIP], p[INDEX_TIP]) / palm

        val (gesture, conf) = classify(fingers, pinchRatio, p, palm)
        return HandMetrics(fingers, palmCenter, rotation, pinchRatio, gesture, conf)
    }

    private fun classify(
        f: List<FingerInfo>, pinchRatio: Float, p: List<Pt>, palm: Float
    ): Pair<Gesture, Float> {
        val th = f[0]; val ix = f[1]; val md = f[2]; val rg = f[3]; val pk = f[4]
        val fourDec = listOf(ix, md, rg, pk).map { decisiveness(it) }.average().toFloat()
        val allDec = listOf(th, ix, md, rg, pk).map { decisiveness(it) }.average().toFloat()
        val pinchDec = 0.5f + 0.5f * ((PINCH_RATIO - pinchRatio) / 0.2f).coerceIn(0f, 1f)

        // 1) Thumb and index touching: OK sign or generic pinch.
        // Index must not be fully curled (otherwise it is just a fist with the thumb on top).
        if (pinchRatio < PINCH_RATIO && ix.angleDeg >= 105f) {
            return if (md.extended && rg.extended && pk.extended) {
                Gesture.OK_SIGN to ((pinchDec + decisiveness(md) + decisiveness(rg) + decisiveness(pk)) / 4f)
            } else {
                Gesture.PINCH to pinchDec
            }
        }

        // 2) Thumbs up / down: thumb out, four fingers not extended.
        if (th.extended && !ix.extended && !md.extended && !rg.extended && !pk.extended) {
            val vx = p[THUMB_TIP].x - p[THUMB_MCP].x
            val vy = p[THUMB_TIP].y - p[THUMB_MCP].y
            val len = sqrt(vx * vx + vy * vy).coerceAtLeast(1e-3f)
            val vertical = -vy / len // +1 = pointing straight up in the image
            val conf = (allDec + 0.5f + 0.5f * ((kotlin.math.abs(vertical) - 0.6f) / 0.4f).coerceIn(0f, 1f)) / 2f
            return when {
                vertical > 0.6f -> Gesture.THUMBS_UP to conf
                vertical < -0.6f -> Gesture.THUMBS_DOWN to conf
                else -> Gesture.NONE to 0f
            }
        }

        // 3) Finger-count gestures.
        val e = listOf(ix.extended, md.extended, rg.extended, pk.extended)
        return when {
            e.all { it } && th.extended -> Gesture.OPEN_PALM to allDec
            e.all { it } -> Gesture.FOUR_FINGERS to allDec
            e[0] && e[1] && e[2] && !e[3] -> Gesture.THREE_FINGERS to fourDec
            e[0] && e[1] && !e[2] && !e[3] -> Gesture.PEACE to fourDec
            e[0] && !e[1] && !e[2] && !e[3] -> Gesture.POINTING to fourDec
            e.none { it } && !th.extended -> Gesture.FIST to allDec
            else -> Gesture.NONE to 0f
        }
    }

    /** How clearly a finger is extended or curled, 0.5 (borderline) .. 1.0 (unmistakable). */
    private fun decisiveness(f: FingerInfo): Float =
        if (f.extended) 0.5f + 0.5f * ((f.angleDeg - 145f) / 30f).coerceIn(0f, 1f)
        else 0.5f + 0.5f * ((145f - f.angleDeg) / 45f).coerceIn(0f, 1f)

    private fun dist(a: Pt, b: Pt): Float {
        val dx = a.x - b.x; val dy = a.y - b.y; val dz = a.z - b.z
        return sqrt(dx * dx + dy * dy + dz * dz)
    }

    /** Angle at point b (degrees) formed by a-b-c. 180 means a straight line. */
    private fun angle(a: Pt, b: Pt, c: Pt): Float {
        val v1x = a.x - b.x; val v1y = a.y - b.y; val v1z = a.z - b.z
        val v2x = c.x - b.x; val v2y = c.y - b.y; val v2z = c.z - b.z
        val n1 = sqrt(v1x * v1x + v1y * v1y + v1z * v1z)
        val n2 = sqrt(v2x * v2x + v2y * v2y + v2z * v2z)
        if (n1 < 1e-6f || n2 < 1e-6f) return 180f
        val cos = ((v1x * v2x + v1y * v2y + v1z * v2z) / (n1 * n2)).coerceIn(-1f, 1f)
        return Math.toDegrees(acos(cos.toDouble())).toFloat()
    }
}
