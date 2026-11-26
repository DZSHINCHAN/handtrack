package com.handvision.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.handvision.app.TrackingViewModel
import com.handvision.app.camera.rememberCameraPermission
import com.handvision.app.settings.AppSettings
import com.handvision.app.settings.TrackingQuality
import com.handvision.app.ui.components.GlassCard
import com.handvision.app.ui.components.ScreenHeader
import com.handvision.app.ui.components.SecondaryButton
import com.handvision.app.ui.components.SectionLabel
import com.handvision.app.ui.theme.HvBad
import com.handvision.app.ui.theme.HvGood

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(vm: TrackingViewModel, onOpenAbout: () -> Unit) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val permission = rememberCameraPermission()
    fun change(t: (AppSettings) -> AppSettings) = vm.update(t)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
    ) {
        ScreenHeader("Settings", "Changes are saved automatically.")

        SectionLabel("Camera")
        GlassCard(Modifier.fillMaxWidth()) {
            Text("Camera to use", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = s.useFrontCamera, onClick = { change { it.copy(useFrontCamera = true) } },
                    label = { Text("Front") })
                FilterChip(selected = !s.useFrontCamera, onClick = { change { it.copy(useFrontCamera = false) } },
                    label = { Text("Rear") })
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text("Camera permission", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (permission.granted) "Granted" else "Not granted",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (permission.granted) HvGood else HvBad
                    )
                }
                if (!permission.granted) {
                    SecondaryButton("Allow") { permission.request() }
                }
            }
            if (!permission.granted) {
                Spacer(Modifier.height(8.dp))
                SecondaryButton("Open app settings", Modifier.fillMaxWidth()) { permission.openAppSettings() }
            }
        }

        SectionLabel("Tracking quality")
        GlassCard(Modifier.fillMaxWidth()) {
            TrackingQuality.values().forEach { q ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(q.label, style = MaterialTheme.typography.titleMedium)
                        Text(q.description, style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    FilterChip(selected = s.quality == q, onClick = { change { it.copy(quality = q) } },
                        label = { Text(if (s.quality == q) "Selected" else "Choose") })
                }
            }
        }

        SectionLabel("Display")
        GlassCard(Modifier.fillMaxWidth()) {
            ToggleRow("Show landmarks", "Dots on every joint", s.showLandmarks) { v -> change { it.copy(showLandmarks = v) } }
            ToggleRow("Show skeleton lines", "Lines connecting the joints", s.showConnections) { v -> change { it.copy(showConnections = v) } }
            ToggleRow("Show FPS", "Frames per second counter", s.showFps) { v -> change { it.copy(showFps = v) } }
            ToggleRow("Dark theme", "Black and charcoal interface", s.darkTheme) { v -> change { it.copy(darkTheme = v) } }
        }

        SectionLabel("Features")
        GlassCard(Modifier.fillMaxWidth()) {
            ToggleRow("Gesture recognition", "Detect gestures like peace or thumbs up", s.gestureRecognition) { v -> change { it.copy(gestureRecognition = v) } }
            ToggleRow("Vibration feedback", "Short buzz when a gesture is recognised", s.vibration) { v -> change { it.copy(vibration = v) } }
        }

        Spacer(Modifier.height(16.dp))
        SecondaryButton("About HANDVISION", Modifier.fillMaxWidth(), onOpenAbout)
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
