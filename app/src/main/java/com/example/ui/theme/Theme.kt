package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = IosBlueDark,
    onPrimary = Color.White,
    secondary = IosGreenDark,
    onSecondary = Color.White,
    tertiary = IosOrange,
    background = IosDarkBackground,
    onBackground = IosDarkLabel,
    surface = IosDarkSurface,
    onSurface = IosDarkLabel,
    surfaceVariant = IosDarkSecondarySurface,
    onSurfaceVariant = IosDarkSecondaryLabel,
    error = IosRedDark
)

private val LightColorScheme = lightColorScheme(
    primary = IosBlue,
    onPrimary = Color.White,
    secondary = IosGreen,
    onSecondary = Color.White,
    tertiary = IosOrange,
    background = IosLightBackground,
    onBackground = IosLightLabel,
    surface = IosLightSurface,
    onSurface = IosLightLabel,
    surfaceVariant = IosLightSecondarySurface,
    onSurfaceVariant = IosLightSecondaryLabel,
    error = IosRed
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
