package com.handvision.app.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.handvision.app.TrackingViewModel
import com.handvision.app.camera.CameraView
import com.handvision.app.camera.rememberCameraPermission
import com.handvision.app.tracking.HandData
import com.handvision.app.ui.theme.HvBad
import com.handvision.app.ui.theme.HvBlue
import com.handvision.app.ui.theme.HvCyan
import com.handvision.app.ui.theme.HvGood
import com.handvision.app.ui.theme.HvWarn

/** Pairs of landmark indices that form the hand skeleton. */
val HandConnections: List<Pair<Int, Int>> = listOf(
    0 to 1, 1 to 2, 2 to 3, 3 to 4,            // thumb
    0 to 5, 5 to 6, 6 to 7, 7 to 8,            // index
    5 to 9, 9 to 10, 10 to 11, 11 to 12,       // middle
    9 to 13, 13 to 14, 14 to 15, 15 to 16,     // ring
    13 to 17, 17 to 18, 18 to 19, 19 to 20,    // pinky
    0 to 17
)
private val FingerTips = setOf(4, 8, 12, 16, 20)

/** Frosted-glass panel with a soft border. */
@Composable
fun GlassCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    val tint = MaterialTheme.colorScheme.onSurface
    Column(
        modifier = modifier
            .clip(shape)
            .background(Brush.verticalGradient(listOf(tint.copy(alpha = 0.10f), tint.copy(alpha = 0.04f))))
            .border(1.dp, tint.copy(alpha = 0.12f), shape)
            .padding(16.dp),
        content = content
    )
}

@Composable
fun BrandTitle(modifier: Modifier = Modifier) {
    val text = buildAnnotatedString {
        withStyle(SpanStyle(color = MaterialTheme.colorScheme.onBackground)) { append("HAND") }
        withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) { append("VISION") }
    }
    Text(text, style = MaterialTheme.typography.displaySmall, modifier = modifier)
}

@Composable
fun ScreenHeader(title: String, subtitle: String) {
    Column(Modifier.padding(top = 12.dp, bottom = 16.dp)) {
        Text(title, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun SectionLabel(text: String) {
    Text(
        text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 20.dp, bottom = 8.dp)
    )
}

@Composable
fun PulseDot(color: Color, modifier: Modifier = Modifier, pulsing: Boolean = true) {
    val t = rememberInfiniteTransition(label = "pulse")
    val a by t.animateFloat(
        initialValue = 0.35f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "alpha"
    )
    Box(modifier.size(8.dp).clip(CircleShape).background(color.copy(alpha = if (pulsing) a else 1f)))
}

/** Small dark pill used on top of the camera image. */
@Composable
fun OverlayChip(text: String, modifier: Modifier = Modifier, dot: Color? = null, pulsing: Boolean = false) {
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0xB3000000))
            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (dot != null) { PulseDot(dot, pulsing = pulsing); Spacer(Modifier.width(8.dp)) }
        Text(text, color = Color.White, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
fun LabelValue(label: String, value: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        Text(value, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    GlassCard(modifier) {
        Text(value, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun ProgressBar(progress: Float, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.primary) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), tween(250), label = "bar")
    val track = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
    Box(modifier.height(6.dp).clip(RoundedCornerShape(50)).background(track)) {
        Box(Modifier.fillMaxWidth(animated).height(6.dp).clip(RoundedCornerShape(50)).background(color))
    }
}

@Composable
fun PrimaryButton(text: String, icon: ImageVector? = null, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = modifier.height(52.dp), shape = RoundedCornerShape(16.dp)) {
        if (icon != null) { Icon(icon, null); Spacer(Modifier.width(8.dp)) }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun SecondaryButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = modifier.height(48.dp), shape = RoundedCornerShape(16.dp)) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

/** Draws the glowing hand skeleton (dots + lines) over the camera image. */
@Composable
fun HandOverlay(
    hands: List<HandData>,
    showLandmarks: Boolean,
    showConnections: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier) {
        val dot = 3.5.dp.toPx()
        for (hand in hands) {
            val color = if (hand.label == "Left") HvBlue else HvCyan
            val pts = hand.landmarks.map { Offset(it.x * size.width, it.y * size.height) }
            if (pts.size < 21) continue
            if (showConnections) {
                for ((a, b) in HandConnections) {
                    drawLine(color.copy(alpha = 0.22f), pts[a], pts[b], strokeWidth = 9.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(color, pts[a], pts[b], strokeWidth = 2.5.dp.toPx(), cap = StrokeCap.Round)
                }
            }
            if (showLandmarks) {
                pts.forEachIndexed { i, o ->
                    val r = if (i in FingerTips) dot * 1.35f else dot
                    drawCircle(color.copy(alpha = 0.30f), r * 2.1f, o)
                    drawCircle(Color.White, r, o)
                    drawCircle(color, r * 0.55f, o)
                }
            }
        }
    }
}

/** Message card shown inside the camera frame (permission needed, paused, ...). */
@Composable
private fun StagePrompt(
    title: String, body: String,
    primaryText: String? = null, onPrimary: () -> Unit = {},
    secondaryText: String? = null, onSecondary: () -> Unit = {}
) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Filled.Videocam, null, tint = HvBlue, modifier = Modifier.size(44.dp))
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, color = Color.White, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(body, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFB4BCCB), textAlign = TextAlign.Center)
        if (primaryText != null) { Spacer(Modifier.height(16.dp)); PrimaryButton(primaryText, onClick = onPrimary) }
        if (secondaryText != null) { Spacer(Modifier.height(8.dp)); SecondaryButton(secondaryText, onClick = onSecondary) }
    }
}

/**
 * The camera window used by Live Tracking, Gesture Recognition and Hand Analysis:
 * live preview + skeleton overlay, with permission / paused / error states handled.
 * [overlayContent] is drawn on top of the camera while tracking is running.
 */
@Composable
fun CameraStage(
    vm: TrackingViewModel,
    modifier: Modifier = Modifier,
    overlayContent: @Composable BoxScope.() -> Unit = {}
) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val frame by vm.frame.collectAsStateWithLifecycle()
    val tracking by vm.trackingEnabled.collectAsStateWithLifecycle()
    val cameraError by vm.cameraError.collectAsStateWithLifecycle()
    val modelError by vm.modelError.collectAsStateWithLifecycle()
    val permission = rememberCameraPermission()
    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier
            .aspectRatio(3f / 4f)
            .clip(shape)
            .background(Color(0xFF0A0C12))
            .border(1.dp, HvBlue.copy(alpha = 0.35f), shape)
    ) {
        when {
            !permission.granted -> StagePrompt(
                "Camera access needed",
                "Video is analysed on your phone only and is never sent anywhere.",
                "Allow camera", { permission.request() },
                "Open app settings", { permission.openAppSettings() }
            )
            !tracking -> StagePrompt("Tracking paused", "Tap Start to resume hand tracking.")
            else -> {
                CameraView(
                    useFrontCamera = settings.useFrontCamera,
                    quality = settings.quality,
                    onFrame = vm::onCameraFrame,
                    onCameraError = vm::onCameraError,
                    modifier = Modifier.fillMaxSize()
                )
                HandOverlay(frame.hands, settings.showLandmarks, settings.showConnections, Modifier.fillMaxSize())
                overlayContent()
                val error = cameraError ?: modelError
                if (error != null) {
                    Box(Modifier.align(Alignment.BottomCenter).padding(12.dp)) {
                        Column(
                            Modifier.clip(RoundedCornerShape(16.dp)).background(Color(0xE6200A0E))
                                .border(1.dp, HvBad.copy(alpha = 0.6f), RoundedCornerShape(16.dp)).padding(12.dp)
                        ) {
                            Text("Problem", color = HvBad, style = MaterialTheme.typography.labelMedium)
                            Text(error, color = Color.White, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

/** Human-readable tracking status + colour. */
fun trackingStatus(tracking: Boolean, hasError: Boolean, handCount: Int): Pair<String, Color> = when {
    !tracking -> "PAUSED" to HvWarn
    hasError -> "ERROR" to HvBad
    handCount == 0 -> "SEARCHING" to HvWarn
    handCount == 1 -> "TRACKING 1 HAND" to HvGood
    else -> "TRACKING 2 HANDS" to HvGood
}
