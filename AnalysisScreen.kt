package com.handvision.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.handvision.app.TrackingViewModel
import com.handvision.app.analysis.FingerInfo
import com.handvision.app.analysis.FingerState
import com.handvision.app.tracking.HandData
import com.handvision.app.ui.components.CameraStage
import com.handvision.app.ui.components.GlassCard
import com.handvision.app.ui.components.LabelValue
import com.handvision.app.ui.components.ProgressBar
import com.handvision.app.ui.components.ScreenHeader
import com.handvision.app.ui.components.StatTile
import com.handvision.app.ui.theme.HvBlue
import com.handvision.app.ui.theme.HvCyan
import com.handvision.app.ui.theme.HvGood
import com.handvision.app.ui.theme.HvWarn
import java.util.Locale

private fun f1(v: Float) = String.format(Locale.US, "%.1f", v)
private fun f3(v: Float) = String.format(Locale.US, "%.3f", v)

@Composable
fun AnalysisScreen(vm: TrackingViewModel) {
    val frame by vm.frame.collectAsStateWithLifecycle()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
    ) {
        ScreenHeader("Hand Analysis", "Live numbers for every finger, straight from the AI model.")

        CameraStage(vm, Modifier.fillMaxWidth(0.6f).align(Alignment.CenterHorizontally))

        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile("Hands", "${frame.hands.size}", Modifier.weight(1f))
            StatTile("Confidence", "${(frame.averageScore * 100).toInt()}%", Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile("FPS", "${frame.fps}", Modifier.weight(1f))
            StatTile("Latency", "${frame.latencyMs} ms", Modifier.weight(1f))
        }

        Spacer(Modifier.height(16.dp))
        if (frame.hands.isEmpty()) {
            GlassCard(Modifier.fillMaxWidth()) {
                Text("No hand detected", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Hold a hand in front of the camera with good lighting.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            frame.hands.forEach { hand ->
                HandCard(hand)
                Spacer(Modifier.height(12.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun HandCard(hand: HandData) {
    val m = hand.metrics
    val accent = if (hand.label == "Left") HvBlue else HvCyan
    GlassCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("${hand.label} hand", style = MaterialTheme.typography.titleLarge, color = accent)
            Text("${(hand.score * 100).toInt()}% confident", style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(8.dp))
        m.fingers.forEach { FingerRow(it) }
        Spacer(Modifier.height(10.dp))
        LabelValue("Gesture", "${hand.gesture.label}  ${(hand.gestureConfidence * 100).toInt()}%")
        LabelValue("Palm X / Y", "${f3(m.palmCenter.x)} / ${f3(m.palmCenter.y)}")
        LabelValue("Palm depth (Z)", f3(m.palmCenter.z))
        LabelValue("Hand rotation", "${f1(m.rotationDeg)}°")
        LabelValue("Pinch distance", "${f3(m.pinchRatio)}  (${(m.pinchRatio * 100).toInt()}% of palm)")
        LabelValue("Movement", "${hand.direction}  ${f3(hand.speed)} /s")
    }
}

@Composable
private fun FingerRow(f: FingerInfo) {
    val color: Color = when (f.state) {
        FingerState.EXTENDED -> HvGood
        FingerState.BENT -> HvWarn
        FingerState.CURLED -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(f.name.label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.width(64.dp))
        Text(f.state.label, style = MaterialTheme.typography.labelLarge, color = color, modifier = Modifier.width(84.dp))
        ProgressBar(f.curlPercent / 100f, Modifier.weight(1f), color)
        Text("${f.angleDeg.toInt()}°", style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(48.dp).padding(start = 8.dp))
    }
}
