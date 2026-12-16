package com.ezanvakti.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class ThemeMode {
    AUTO, LIGHT, DARK
}

private fun lightScheme(primary: Color) = lightColorScheme(
    primary = primary,
    onPrimary = PureWhite,
    primaryContainer = OrangeSoftContainer,
    onPrimaryContainer = NavyDark,
    secondary = NavyDark,
    onSecondary = PureWhite,
    secondaryContainer = Color(0xFFE3E9F0),
    onSecondaryContainer = NavyDark,
    tertiary = GoldAccent,
    background = SoftWhite,
    onBackground = NavyDark,
    surface = PureWhite,
    onSurface = NavyDark,
    surfaceVariant = Color(0xFFEEF1F6),
    onSurfaceVariant = NavyMuted,
    outline = CardBorderLight,
    error = ErrorRed
)

private fun darkScheme(primary: Color) = darkColorScheme(
    primary = primary,
    onPrimary = PureWhite,
    primaryContainer = Color(0xFF4A2800),
    onPrimaryContainer = OrangeLight,
    secondary = OrangeLight,
    onSecondary = NavyDark,
    secondaryContainer = NavyLight,
    onSecondaryContainer = PureWhite,
    tertiary = GoldAccent,
    background = NavyDark,
    onBackground = PureWhite,
    surface = NavyMedium,
    onSurface = PureWhite,
    surfaceVariant = NavyLight,
    onSurfaceVariant = Color(0xFFB8C4D4),
    outline = CardBorderDark,
    error = Color(0xFFEF5350)
)

@Composable
fun EzanVaktiTheme(
    themeMode: ThemeMode = ThemeMode.AUTO,
    accentColor: Color = OrangePrimary,
    fontScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.AUTO -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    MaterialTheme(
        colorScheme = if (useDark) darkScheme(accentColor) else lightScheme(accentColor),
        typography = ezanVaktiTypography(fontScale),
        content = content
    )
}
