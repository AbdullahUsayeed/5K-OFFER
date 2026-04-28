package com.usayeedautomotives.carlauncher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.Color

private val CarDarkColorScheme = darkColorScheme(
    primary          = AccentBlue,
    secondary        = AccentTeal,
    tertiary         = AccentAmber,
    background       = BackgroundDeep,
    surface          = BackgroundSurface,
    surfaceVariant   = CardBackground,
    onPrimary        = TextPrimary,
    onSecondary      = TextPrimary,
    onBackground     = TextPrimary,
    onSurface        = TextPrimary,
    onSurfaceVariant = TextSecondary,
    outline          = CardBorder,
    error            = StatusRed
)

private val CarLightColorScheme = lightColorScheme(
    primary          = AccentBlue,
    secondary        = AccentTeal,
    tertiary         = AccentAmber,
    background       = BackgroundDeep,
    surface          = BackgroundSurface,
    surfaceVariant   = CardBackground,
    onPrimary        = Color.White,
    onSecondary      = Color.White,
    onBackground     = TextPrimary,
    onSurface        = TextPrimary,
    onSurfaceVariant = TextSecondary,
    outline          = CardBorder,
    error            = StatusRed
)

@Composable
fun CarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    SideEffect {
        CarThemeTokens.darkMode = darkTheme
    }

    MaterialTheme(
        colorScheme = if (darkTheme) CarDarkColorScheme else CarLightColorScheme,
        typography  = CarTypography,
        content     = content
    )
}
