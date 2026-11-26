package com.handvision.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.handvision.app.ui.components.BrandTitle
import com.handvision.app.ui.components.GlassCard
import com.handvision.app.ui.components.LabelValue
import com.handvision.app.ui.components.SecondaryButton

@Composable
fun AboutScreen(onBack: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        BrandTitle()
        Text("Version 1.0.0", style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp, bottom = 16.dp))

        GlassCard(Modifier.fillMaxWidth()) {
            Text("What it is", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            Text(
                "HANDVISION tracks your hands with the phone camera, draws a live skeleton of 21 landmarks " +
                    "per hand, recognises gestures and shows detailed finger analysis.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(12.dp))
        GlassCard(Modifier.fillMaxWidth()) {
            Text("Privacy", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            Text(
                "All hand tracking runs on your phone. Camera images are never recorded, saved or sent " +
                    "over the internet. The app works fully offline.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(12.dp))
        GlassCard(Modifier.fillMaxWidth()) {
            Text("Technology", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            LabelValue("AI model", "MediaPipe Hand Landmarker")
            LabelValue("Camera", "CameraX")
            LabelValue("Interface", "Jetpack Compose, Material 3")
            LabelValue("Language", "Kotlin")
        }
        Spacer(Modifier.height(16.dp))
        SecondaryButton("Back", Modifier.fillMaxWidth(), onBack)
    }
}
