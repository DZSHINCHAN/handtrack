package com.handvision.app

import android.app.Application
import android.graphics.Bitmap
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.handvision.app.analysis.Gesture
import com.handvision.app.settings.AppSettings
import com.handvision.app.settings.SettingsRepository
import com.handvision.app.tracking.HandTracker
import com.handvision.app.tracking.TrackingFrame
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** A gesture that was recognised, for the history list. */
data class GestureEvent(val gesture: Gesture, val handLabel: String, val timeMillis: Long)

/**
 * Holds everything the screens share: settings, the hand tracker, and live results.
 * Survives screen rotation and navigation between screens.
 */
class TrackingViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = SettingsRepository(app)

    val settings: StateFlow<AppSettings> =
        repository.settings.stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    private val _frame = MutableStateFlow(TrackingFrame.EMPTY)
    val frame: StateFlow<TrackingFrame> = _frame.asStateFlow()

    private val _trackingEnabled = MutableStateFlow(true)
    val trackingEnabled: StateFlow<Boolean> = _trackingEnabled.asStateFlow()

    private val _cameraError = MutableStateFlow<String?>(null)
    val cameraError: StateFlow<String?> = _cameraError.asStateFlow()

    private val _modelError = MutableStateFlow<String?>(null)
    val modelError: StateFlow<String?> = _modelError.asStateFlow()

    private val _history = MutableStateFlow<List<GestureEvent>>(emptyList())
    val history: StateFlow<List<GestureEvent>> = _history.asStateFlow()

    @Volatile private var tracker: HandTracker? = null
    private var lastGestures: Map<String, Gesture> = emptyMap()

    init {
        // (Re)create the AI model whenever the quality preset changes.
        viewModelScope.launch {
            settings.map { it.quality }.distinctUntilChanged().collect { quality ->
                withContext(Dispatchers.Default) {
                    tracker?.close()
                    _modelError.value = null
                    val t = HandTracker(
                        context = getApplication(),
                        quality = quality,
                        onFrame = ::onResult,
                        onError = { _modelError.value = it }
                    )
                    t.frontCamera = settings.value.useFrontCamera
                    t.gestureEnabled = settings.value.gestureRecognition
                    tracker = t
                }
            }
        }
        // Push cheap setting changes straight into the running tracker.
        viewModelScope.launch {
            settings.collect {
                tracker?.frontCamera = it.useFrontCamera
                tracker?.gestureEnabled = it.gestureRecognition
            }
        }
    }

    /** Called by the camera for every frame (on the camera thread). */
    fun onCameraFrame(bitmap: Bitmap) {
        if (!_trackingEnabled.value) return
        tracker?.detect(bitmap)
    }

    fun onCameraError(message: String?) { _cameraError.value = message }

    fun setTracking(enabled: Boolean) {
        _trackingEnabled.value = enabled
        if (!enabled) {
            _frame.value = TrackingFrame.EMPTY
            lastGestures = emptyMap()
        }
    }

    fun toggleTracking() = setTracking(!_trackingEnabled.value)

    fun update(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch { repository.update(transform) }
    }

    fun clearHistory() { _history.value = emptyList() }

    private fun onResult(frame: TrackingFrame) {
        if (!_trackingEnabled.value) return
        _frame.value = frame

        // Detect gesture changes for history + vibration feedback.
        val now = frame.hands.associate { it.key to it.gesture }
        var changed = false
        for (hand in frame.hands) {
            if (hand.gesture != Gesture.NONE && lastGestures[hand.key] != hand.gesture) {
                changed = true
                _history.value = (listOf(GestureEvent(hand.gesture, hand.label, System.currentTimeMillis())) + _history.value).take(8)
            }
        }
        lastGestures = now
        if (changed && settings.value.vibration) vibrate()
    }

    private fun vibrate() {
        try {
            val v = getApplication<Application>().getSystemService(android.content.Context.VIBRATOR_SERVICE) as? Vibrator
            v?.vibrate(VibrationEffect.createOneShot(25, VibrationEffect.DEFAULT_AMPLITUDE))
        } catch (_: Exception) { }
    }

    override fun onCleared() {
        tracker?.close()
        tracker = null
        super.onCleared()
    }
}
