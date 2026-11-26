package com.handvision.app.analysis

/** A 3D point. For raw MediaPipe output x/y are normalised 0..1 and z is relative depth. */
data class Pt(val x: Float, val y: Float, val z: Float = 0f)

/** The gestures HANDVISION can recognise. */
enum class Gesture(val label: String, val hint: String) {
    NONE("No gesture", "Show your hand to the camera"),
    OPEN_PALM("Open Palm", "All five fingers extended"),
    FIST("Closed Fist", "All fingers curled"),
    PEACE("Peace Sign", "Index and middle finger up"),
    THREE_FINGERS("Three Fingers", "Index, middle and ring up"),
    FOUR_FINGERS("Four Fingers", "Four fingers up, thumb tucked"),
    THUMBS_UP("Thumbs Up", "Thumb pointing up, fingers curled"),
    THUMBS_DOWN("Thumbs Down", "Thumb pointing down, fingers curled"),
    POINTING("Pointing", "Only the index finger extended"),
    OK_SIGN("OK Sign", "Thumb and index touch, other fingers up"),
    PINCH("Pinch", "Thumb and index fingertips touching");

    companion object {
        /** Every real gesture (everything except NONE), in display order. */
        val recognisable: List<Gesture> = values().filter { it != NONE }
    }
}

enum class FingerName(val label: String) {
    THUMB("Thumb"), INDEX("Index"), MIDDLE("Middle"), RING("Ring"), PINKY("Pinky")
}

enum class FingerState(val label: String) {
    EXTENDED("Extended"), BENT("Bent"), CURLED("Curled")
}

data class FingerInfo(
    val name: FingerName,
    val state: FingerState,
    /** 0 = fully straight, 100 = fully curled. */
    val curlPercent: Int,
    val extended: Boolean,
    /** Joint angle in degrees (180 = perfectly straight). */
    val angleDeg: Float
)

/** Everything we compute about one hand from a single frame of landmarks. */
data class HandMetrics(
    val fingers: List<FingerInfo>,
    /** Palm centre in normalised image coordinates (x, y in 0..1). */
    val palmCenter: Pt,
    /** 0 = fingers pointing up, positive = tilted clockwise, range -180..180. */
    val rotationDeg: Float,
    /** Thumb-tip to index-tip distance divided by palm size. */
    val pinchRatio: Float,
    val gesture: Gesture,
    val gestureConfidence: Float
)
