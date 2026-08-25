package com.dedaa.echoreport.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Teal = Color(0xFF0E7C7B)
val TealDark = Color(0xFF08514F)
val TealSoft = Color(0xFFE3F1F0)
val Alert = Color(0xFFB3261E)
val Ink = Color(0xFF16211F)
val Muted = Color(0xFF6B7A78)
val PaperGrey = Color(0xFFEEF1F1)

private val LightColors = lightColorScheme(
    primary = Teal,
    onPrimary = Color.White,
    primaryContainer = TealSoft,
    onPrimaryContainer = TealDark,
    secondary = TealDark,
    onSecondary = Color.White,
    background = Color(0xFFF7F9F9),
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFECF2F1),
    onSurfaceVariant = Muted,
    error = Alert,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF61D0CD),
    onPrimary = Color(0xFF00312F),
    primaryContainer = Color(0xFF00504E),
    onPrimaryContainer = Color(0xFFB6ECEA),
    background = Color(0xFF101615),
    surface = Color(0xFF161D1C),
    error = Color(0xFFFFB4AB),
)

private val AppTypography = Typography(
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.sp),
    bodyMedium = TextStyle(fontSize = 14.sp),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium),
)

@Composable
fun EchoReportTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content,
    )
}
