package com.raakesh.phoenixdesktop.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val PhoenixColors = darkColorScheme(
    primary = PhoenixPrimary,
    secondary = PhoenixSecondary,
    background = PhoenixBackground,
    surface = PhoenixSurface,
    onPrimary = PhoenixBackground,
    onBackground = PhoenixText,
    onSurface = PhoenixText
)

@Composable
fun PhoenixDesktopTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PhoenixColors,
        typography = Typography,
        content = content
    )
}