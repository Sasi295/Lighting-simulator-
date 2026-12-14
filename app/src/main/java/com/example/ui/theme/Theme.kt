package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = LightningCyan,
    onPrimary = Color.Black,
    primaryContainer = LightningCyanGlow,
    onPrimaryContainer = LightningCyan,
    secondary = LightningCyanDim,
    onSecondary = Color.Black,
    tertiary = LightningAmber,
    background = LightningNavyDark,
    onBackground = TextPrimary,
    surface = LightningSurface,
    onSurface = TextPrimary,
    surfaceVariant = LightningSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = LightningBorder,
    outlineVariant = LightningSurfaceVariant
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
