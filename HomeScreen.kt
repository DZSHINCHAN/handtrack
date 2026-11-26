package com.handvision.app.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.handvision.app.ui.components.BrandTitle
import com.handvision.app.ui.components.GlassCard
import com.handvision.app.ui.components.HandConnections
import com.handvision.app.ui.components.PrimaryButton
import com.handvision.app.ui.components.SecondaryButton
import com.handvision.app.ui.theme.HvBlue
import com.handvision.app.ui.theme.HvCyan

// A sample open hand (normalised 0..1) used for the animated hero illustration.
private val SampleHand = listOf(
    0.50f to 0.92f,
    0.38f to 0.84f, 0.28f to 0.72f, 0.20f to 0.60f, 0.14f to 0.50f,
    0.36f to 0.58f, 0.33f to 0.40f, 0.32f to 0.27f, 0.31f to 0.15f,
    0.47f to 0.55f, 0.46f to 0.35f, 0.46f to 0.20f, 0.46f to 0.06f,
    0.58f to 0.58f, 0.60f to 0.40f, 0.61f to 0.27f, 0.62f to 0.16f,
    0.69f to 0.66f, 0.73f to 0.52f, 0.76f to 0.43f, 0.78f to 0.34f
)

@Composable
fun HomeScreen(
    onStart: () -> Unit,
    onOpenGestures: () -> Unit,
    onOpenAnalysis: () -> Unit,
    onOpenAbout: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        BrandTitle()
        Text(
            "Real-time AI hand tracking, running entirely on your phone.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        GlassCard(Modifier.fillMaxWidth()) {
            HeroHand(Modifier.fillMaxWidth().height(260.dp))
            Spacer(Modifier.height(12.dp))
            PrimaryButton("Start tracking", Icons.Filled.PlayArrow, Modifier.fillMaxWidth(), onStart)
        }

        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FeatureCard("Gestures", "10 gestures, instantly recognised", Icons.Filled.TouchApp, Modifier.weight(1f), onOpenGestures)
            FeatureCard("Analysis", "Live finger and palm numbers", Icons.Filled.Analytics, Modifier.weight(1f), onOpenAnalysis)
        }

        Spacer(Modifier.height(16.dp))
        GlassCard(Modifier.fillMaxWidth()) {
            Text("What you get", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            listOf(
                "Up to two hands, 21 landmarks each",
                "Left / right identification",
                "Finger, palm and rotation analysis",
                "Works offline. Video never leaves your phone."
            ).forEach {
                Text("•  $it", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Spacer(Modifier.height(12.dp))
        SecondaryButton("About HANDVISION", Modifier.fillMaxWidth(), onOpenAbout)
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun FeatureCard(title: String, body: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    GlassCard(modifier.clickable(onClick = onClick)) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
        Spacer(Modifier.height(8.dp))
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun HeroHand(modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "hero")
    val glow by t.animateFloat(
        0.15f, 0.45f, infiniteRepeatable(tween(1600), RepeatMode.Reverse), label = "glow"
    )
    Canvas(modifier) {
        val side = minOf(size.width, size.height)
        val left = (size.width - side) / 2f
        val pts = SampleHand.map { Offset(left + it.first * side, it.second * side) }
        for ((a, b) in HandConnections) {
            drawLine(HvBlue.copy(alpha = glow), pts[a], pts[b], strokeWidth = 10.dp.toPx(), cap = StrokeCap.Round)
            drawLine(HvBlue, pts[a], pts[b], strokeWidth = 2.5.dp.toPx(), cap = StrokeCap.Round)
        }
        pts.forEachIndexed { i, o ->
            val tip = i in setOf(4, 8, 12, 16, 20)
            val r = if (tip) 6.dp.toPx() else 4.5.dp.toPx()
            drawCircle(HvCyan.copy(alpha = glow), r * 2f, o)
            drawCircle(Color.White, r, o)
            drawCircle(HvCyan, r * 0.55f, o)
        }
    }
}
