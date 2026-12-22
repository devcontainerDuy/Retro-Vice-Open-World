package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SunsetBayColorScheme = darkColorScheme(
    primary = SunsetCoral,
    onPrimary = TwilightNight,
    primaryContainer = TwilightSurfaceHigh,
    onPrimaryContainer = CreamStucco,
    secondary = LagoonMint,
    onSecondary = TwilightNight,
    secondaryContainer = ColorTokens.TealContainer,
    onSecondaryContainer = CreamStucco,
    tertiary = SunsetPeach,
    onTertiary = TwilightNight,
    background = TwilightNight,
    onBackground = CreamStucco,
    surface = TwilightDeep,
    onSurface = CreamStucco,
    surfaceVariant = TwilightSurface,
    onSurfaceVariant = LavenderMuted,
    outline = TwilightBorder,
    error = AlertRose,
    onError = TwilightNight,
)

private object ColorTokens {
    val TealContainer = androidx.compose.ui.graphics.Color(0xFF1F5E62)
}

val SunsetBayShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

@Composable
fun SunsetBayTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SunsetBayColorScheme,
        typography = SunsetBayTypography,
        shapes = SunsetBayShapes,
        content = content,
    )
}
