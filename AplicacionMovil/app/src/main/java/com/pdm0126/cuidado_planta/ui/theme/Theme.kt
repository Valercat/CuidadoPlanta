package com.pdm0126.cuidado_planta.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val AppColorScheme = darkColorScheme(
    primary = Green,
    onPrimary = OnGreen,
    secondary = GreenContainer,
    onSecondary = Green,
    background = Night,
    onBackground = Ink,
    surface = CardDark,
    onSurface = Ink,
    surfaceVariant = TrackDark,
    onSurfaceVariant = InkSoft,
    outline = OutlineDark,
    error = BarBad
)

@Composable
fun CuidadoPlantaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = Typography,
        content = content
    )
}