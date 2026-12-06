package com.manoffajr.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = NavyDeep,
    primaryContainer = NavySurface,
    onPrimaryContainer = GoldLight,
    secondary = EmeraldAccent,
    onSecondary = NavyDeep,
    background = NavyDeep,
    onBackground = TextPrimaryDark,
    surface = NavyBackground,
    onSurface = TextPrimaryDark,
    surfaceVariant = NavySurface,
    onSurfaceVariant = TextSecondaryDark,
    outline = GoldMuted
)

private val LightColorScheme = lightColorScheme(
    primary = GoldDarkAccent,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF6EED7),
    onPrimaryContainer = NavyInk,
    secondary = NavySurface,
    onSecondary = Color.White,
    background = IvoryBackground,
    onBackground = NavyInk,
    surface = IvorySurface,
    onSurface = NavyInk,
    surfaceVariant = Color(0xFFE9E4D6),
    onSurfaceVariant = TextSecondaryLight,
    outline = GoldDarkAccent
)

@Composable
fun ManOfFajrTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ManOfFajrTypography,
        content = content
    )
}
