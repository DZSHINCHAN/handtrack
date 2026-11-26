package com.handvision.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.handvision.app.TrackingViewModel
import com.handvision.app.ui.components.BrandTitle
import com.handvision.app.ui.components.CameraStage
import com.handvision.app.ui.components.GlassCard
import com.handvision.app.ui.components.OverlayChip
import com.handvision.app.ui.components.PrimaryButton
import com.handvision.app.ui.components.trackingStatus
import com.handvision.app.ui.theme.HvBlue

@Composable
fun LiveScreen(vm: TrackingViewModel, onOpenSettings: () -> Unit) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val frame by vm.frame.collectAsStateWithLifecycle()
    val tracking by vm.trackingEnabled.collectAsStateWithLifecycle()
    val cameraError by vm.cameraError.collectAsStateWithLifecycle()
    val modelError by vm.modelError.collectAsStateWithLifecycle()
    val (statusText, statusColor) = trackingStatus(tracking, cameraError != null || modelError != null, frame.hands.size)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BrandTitle(Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))

        CameraStage(vm, Modifier.fillMaxWidth()) {
            // Top-left: current gesture
            Box(Modifier.align(Alignment.TopStart).padding(12.dp)) {
                val summary = if (settings.gestureRecognition) frame.gestureSummary() else "Gestures off"
                AnimatedContent(
                    targetState = summary,
                    transitionSpec = {
                        (slideInVertically { it / 2 } + fadeIn()) togetherWith (slideOutVertically { -it / 2 } + fadeOut())
                    },
                    label = "gesture"
                ) { OverlayChip(it) }
            }
            // Top-right: FPS
            if (settings.showFps) {
                Box(Modifier.align(Alignment.TopEnd).padding(12.dp)) {
                    OverlayChip("${frame.fps} FPS")
                }
            }
            // Bottom-left: status
            Box(Modifier.align(Alignment.BottomStart).padding(12.dp)) {
                OverlayChip(statusText, dot = statusColor, pulsing = true)
            }
        }

        Spacer(Modifier.height(16.dp))
        GlassCard(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PrimaryButton(
                    text = if (tracking) "Stop tracking" else "Start tracking",
                    icon = if (tracking) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                    modifier = Modifier.weight(1f)
                ) { vm.toggleTracking() }
                FilledTonalIconButton(
                    onClick = { vm.update { it.copy(useFrontCamera = !it.useFrontCamera) } },
                    modifier = Modifier.size(52.dp)
                ) { Icon(Icons.Filled.Cameraswitch, contentDescription = "Switch camera") }
                FilledTonalIconButton(onClick = onOpenSettings, modifier = Modifier.size(52.dp)) {
                    Icon(Icons.Filled.Settings, contentDescription = "Settings")
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Using the ${if (settings.useFrontCamera) "front" else "rear"} camera  •  ${settings.quality.label} quality",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
