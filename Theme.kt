package com.handvision.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val HvBlack = Color(0xFF05060A)
val HvCharcoal = Color(0xFF0E1118)
val HvPanel = Color(0xFF161A23)
val HvBlue = Color(0xFF2D9CFF)
val HvCyan = Color(0xFF4DE1FF)
val HvText = Color(0xFFE8ECF4)
val HvMuted = Color(0xFF8A93A6)
val HvGood = Color(0xFF3DDC97)
val HvWarn = Color(0xFFFFB84D)
val HvBad = Color(0xFFFF5C6C)

private val DarkColors = darkColorScheme(
    primary = HvBlue, onPrimary = Color.Black,
    secondary = HvCyan, onSecondary = Color.Black,
    background = HvBlack, onBackground = HvText,
    surface = HvCharcoal, onSurface = HvText,
    surfaceVariant = HvPanel, onSurfaceVariant = HvMuted,
    outline = Color(0x33FFFFFF), error = HvBad
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF0A6CFF), onPrimary = Color.White,
    secondary = Color(0xFF00A8D6), onSecondary = Color.White,
    background = Color(0xFFF3F5FA), onBackground = Color(0xFF0B0F1A),
    surface = Color.White, onSurface = Color(0xFF0B0F1A),
    surfaceVariant = Color(0xFFE6EAF2), onSurfaceVariant = Color(0xFF5B6478),
    outline = Color(0x33000000), error = Color(0xFFD93A4A)
)

private val Sans = FontFamily.SansSerif

private val HvTypography = Typography(
    displaySmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Black, fontSize = 34.sp, letterSpacing = 4.sp),
    headlineMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Bold, fontSize = 26.sp, letterSpacing = 0.5.sp),
    headlineSmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Bold, fontSize = 22.sp),
    titleLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 20.sp),
    titleMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, letterSpacing = 0.2.sp),
    bodyLarge = TextStyle(fontFamily = Sans, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = Sans, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = Sans, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, letterSpacing = 0.6.sp),
    labelMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 12.sp, letterSpacing = 0.8.sp),
    labelSmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 11.sp, letterSpacing = 0.8.sp)
)

@Composable
fun HandVisionTheme(darkTheme: Boolean = true, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = HvTypography,
        content = content
    )
}
