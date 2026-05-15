package com.rbh.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = White,
    primaryContainer = SecondaryGreen,
    onPrimaryContainer = SecondaryGreenDark,
    secondary = Amber,
    onSecondary = White,
    background = Cream,
    onBackground = TextDark,
    surface = White,
    onSurface = TextDark,
    surfaceVariant = MutedBg,
    onSurfaceVariant = MutedForeground,
    outline = Border,
    error = DestructiveRed,
    onError = White,
)

@Composable
fun RaithaBharosaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
