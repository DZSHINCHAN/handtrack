package com.handvision.app.settings

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "handvision_settings")

/** Saves and loads [AppSettings] on the phone so they survive app restarts. */
class SettingsRepository(private val context: Context) {

    private object Keys {
        val FRONT = booleanPreferencesKey("front_camera")
        val LANDMARKS = booleanPreferencesKey("show_landmarks")
        val CONNECTIONS = booleanPreferencesKey("show_connections")
        val GESTURES = booleanPreferencesKey("gesture_recognition")
        val QUALITY = stringPreferencesKey("quality")
        val FPS = booleanPreferencesKey("show_fps")
        val VIBRATION = booleanPreferencesKey("vibration")
        val DARK = booleanPreferencesKey("dark_theme")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { read(it) }

    suspend fun update(transform: (AppSettings) -> AppSettings) {
        context.dataStore.edit { prefs ->
            val n = transform(read(prefs))
            prefs[Keys.FRONT] = n.useFrontCamera
            prefs[Keys.LANDMARKS] = n.showLandmarks
            prefs[Keys.CONNECTIONS] = n.showConnections
            prefs[Keys.GESTURES] = n.gestureRecognition
            prefs[Keys.QUALITY] = n.quality.name
            prefs[Keys.FPS] = n.showFps
            prefs[Keys.VIBRATION] = n.vibration
            prefs[Keys.DARK] = n.darkTheme
        }
    }

    private fun read(p: Preferences): AppSettings {
        val d = AppSettings()
        return AppSettings(
            useFrontCamera = p[Keys.FRONT] ?: d.useFrontCamera,
            showLandmarks = p[Keys.LANDMARKS] ?: d.showLandmarks,
            showConnections = p[Keys.CONNECTIONS] ?: d.showConnections,
            gestureRecognition = p[Keys.GESTURES] ?: d.gestureRecognition,
            quality = p[Keys.QUALITY]?.let { name -> TrackingQuality.values().firstOrNull { it.name == name } }
                ?: d.quality,
            showFps = p[Keys.FPS] ?: d.showFps,
            vibration = p[Keys.VIBRATION] ?: d.vibration,
            darkTheme = p[Keys.DARK] ?: d.darkTheme
        )
    }
}
