package com.antigravity.montagnedellafollia.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val DeepArctic = Color(0xFF090E14)
val SlateIce = Color(0xFF131D29)
val CardSlate = Color(0xFF1B2838)
val GlacialCyan = Color(0xFF5CE1E6)
val BrassGold = Color(0xFFD4AF37)
val CrimsonBlood = Color(0xFFC62828)
val Parchment = Color(0xFFEDE4D0)
val TextIce = Color(0xFFE6EEF6)
val TextMuted = Color(0xFF8FA3B8)

val CrateRed = Color(0xFFD32F2F)
val PickaxeYellow = Color(0xFFFBC02D)
val PistolGreen = Color(0xFF388E3C)
val BookBlue = Color(0xFF1976D2)
val ArcanePurple = Color(0xFF8E24AA)

private val ArcticColorScheme = darkColorScheme(
    primary = GlacialCyan,
    onPrimary = DeepArctic,
    secondary = BrassGold,
    onSecondary = DeepArctic,
    tertiary = CrimsonBlood,
    background = DeepArctic,
    onBackground = TextIce,
    surface = SlateIce,
    onSurface = TextIce,
    surfaceVariant = CardSlate,
    onSurfaceVariant = TextMuted,
    error = CrimsonBlood
)

@Composable
fun MontagneTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ArcticColorScheme,
        content = content
    )
}
