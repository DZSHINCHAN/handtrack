package com.handvision.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.handvision.app.TrackingViewModel
import com.handvision.app.analysis.Gesture
import com.handvision.app.ui.components.CameraStage
import com.handvision.app.ui.components.GlassCard
import com.handvision.app.ui.components.ProgressBar
import com.handvision.app.ui.components.ScreenHeader
import com.handvision.app.ui.components.SectionLabel
import com.handvision.app.ui.theme.HvGood
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GestureScreen(vm: TrackingViewModel) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val frame by vm.frame.collectAsStateWithLifecycle()
    val history by vm.history.collectAsStateWithLifecycle()

    val primary = frame.hands.firstOrNull { it.gesture != Gesture.NONE } ?: frame.hands.firstOrNull()
    val active = frame.hands.map { it.gesture }.toSet()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
    ) {
        ScreenHeader("Gesture Recognition", "Hold a gesture steady for a moment to lock it in.")

        if (!settings.gestureRecognition) {
            GlassCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Gesture recognition is off", style = MaterialTheme.typography.titleMedium)
                        Text("Turn it on to detect gestures.", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = false, onCheckedChange = { vm.update { s -> s.copy(gestureRecognition = true) } })
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        CameraStage(vm, Modifier.fillMaxWidth(0.72f).align(Alignment.CenterHorizontally))

        Spacer(Modifier.height(16.dp))
        GlassCard(Modifier.fillMaxWidth()) {
            Text("DETECTED", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            AnimatedContent(
                targetState = primary?.gesture ?: Gesture.NONE,
                transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.9f)) togetherWith (fadeOut() + scaleOut(targetScale = 0.9f)) },
                label = "bigGesture"
            ) { g ->
                Column {
                    Text(g.label, style = MaterialTheme.typography.headlineMedium)
                    Text(g.hint, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(12.dp))
            val conf = primary?.gestureConfidence ?: 0f
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProgressBar(conf, Modifier.weight(1f), HvGood)
                Spacer(Modifier.padding(start = 12.dp))
                Text("${(conf * 100).toInt()}%", style = MaterialTheme.typography.titleMedium)
            }
        }

        SectionLabel("Supported gestures")
        Gesture.recognisable.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { g -> GestureCell(g, g in active, Modifier.weight(1f)) }
                if (row.size == 1) Box(Modifier.weight(1f))
            }
        }

        SectionLabel("Recent")
        GlassCard(Modifier.fillMaxWidth()) {
            if (history.isEmpty()) {
                Text("Nothing recognised yet.", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                val fmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                history.forEach {
                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${it.gesture.label}  (${it.handLabel})", style = MaterialTheme.typography.bodyMedium)
                        Text(fmt.format(Date(it.timeMillis)), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun GestureCell(g: Gesture, active: Boolean, modifier: Modifier) {
    val shape = RoundedCornerShape(16.dp)
    val primary = MaterialTheme.colorScheme.primary
    Column(
        modifier
            .clip(shape)
            .background(if (active) primary.copy(alpha = 0.18f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
            .border(1.dp, if (active) primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f), shape)
            .padding(12.dp)
    ) {
        Text(g.label, style = MaterialTheme.typography.titleMedium, color = if (active) primary else MaterialTheme.colorScheme.onSurface)
        Text(g.hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
