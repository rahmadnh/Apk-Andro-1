package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val BrandColorScheme = darkColorScheme(
    primary = NeonPurple,
    secondary = NeonBlue,
    tertiary = NeonPink,
    background = BgMain,
    surface = BgSurface,
    surfaceVariant = BgCard,
    outline = BorderColor,
    onPrimary = TextPrimary,
    onSecondary = BgMain,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary,
    error = DangerRed
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark theme by default for RhmdStore's dark futuristic experience
    dynamicColor: Boolean = false, // Disable dynamic colors to keep our signature branding
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BrandColorScheme,
        typography = Typography,
        content = content
    )
}
