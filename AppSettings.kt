package com.handvision.app.settings

/** Speed/accuracy presets. Higher quality = more accurate and smoother, but heavier. */
enum class TrackingQuality(
    val label: String,
    val description: String,
    /** Minimum MediaPipe confidence for detection / presence / tracking. */
    val minConfidence: Float,
    /** Smoothing strength (lower = smoother, higher = more responsive). */
    val minAlpha: Float,
    val cameraWidth: Int,
    val cameraHeight: Int
) {
    FAST("Fast", "Lowest latency, light smoothing", 0.5f, 0.55f, 640, 480),
    BALANCED("Balanced", "Recommended for most phones", 0.6f, 0.35f, 640, 480),
    PRECISE("Precise", "HD camera, strongest smoothing", 0.7f, 0.25f, 1280, 960)
}

/** All user-changeable settings. */
data class AppSettings(
    val useFrontCamera: Boolean = true,
    val showLandmarks: Boolean = true,
    val showConnections: Boolean = true,
    val gestureRecognition: Boolean = true,
    val quality: TrackingQuality = TrackingQuality.BALANCED,
    val showFps: Boolean = true,
    val vibration: Boolean = false,
    val darkTheme: Boolean = true
)
