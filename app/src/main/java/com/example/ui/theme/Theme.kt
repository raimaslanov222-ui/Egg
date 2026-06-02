package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val GameColorScheme = darkColorScheme(
    primary = NeonIndigo,
    secondary = NeonAmber,
    tertiary = NeonRose,
    background = ArcadeDarkBg,
    surface = ArcadeDarkSurface,
    surfaceVariant = ArcadeDarkSurfaceVariant,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onTertiary = Color.White,
    onBackground = TextLightPrimary,
    onSurface = TextLightPrimary,
    onSurfaceVariant = TextLightSecondary
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force Dark theme for cinematic game visuals
    dynamicColor: Boolean = false, // Disable dynamic colors to preserve retro neon palette
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GameColorScheme,
        typography = Typography,
        content = content
    )
}
