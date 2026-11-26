package com.handvision.app.tracking

import com.handvision.app.analysis.Gesture
import com.handvision.app.analysis.HandMetrics
import com.handvision.app.analysis.Pt

/** One tracked hand in one frame, ready for the UI. */
data class HandData(
    val key: String,
    /** "Left" or "Right" (the user's real hand). */
    val label: String,
    /** MediaPipe's confidence that this hand is correctly detected, 0..1. */
    val score: Float,
    /** 21 smoothed landmarks, x/y normalised 0..1 across the (upright) camera image. */
    val landmarks: List<Pt>,
    val metrics: HandMetrics,
    /** Gesture after anti-flicker smoothing. */
    val gesture: Gesture,
    val gestureConfidence: Float,
    /** Palm speed in screen-widths per second. */
    val speed: Float,
    val direction: String
)

data class TrackingFrame(
    val hands: List<HandData> = emptyList(),
    val fps: Int = 0,
    val latencyMs: Long = 0,
    val imageWidth: Int = 0,
    val imageHeight: Int = 0
) {
    val averageScore: Float get() = if (hands.isEmpty()) 0f else hands.map { it.score }.average().toFloat()

    /** Short text for the "current gesture" chip. */
    fun gestureSummary(): String = when {
        hands.isEmpty() -> "No hand"
        hands.size == 1 -> hands[0].gesture.label
        else -> hands.joinToString(" + ") { it.gesture.label }
    }

    companion object { val EMPTY = TrackingFrame() }
}
