package com.example.motorworld.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = VerdeLima,
    onPrimary = NegroCarbon,
    primaryContainer = PlataOscuroVariante,
    onPrimaryContainer = VerdeLima,
    secondary = AzulElectrico,
    onSecondary = NegroCarbon,
    secondaryContainer = PlataOscuroVariante,
    onSecondaryContainer = AzulElectrico,
    tertiary = MoradoNeon,
    onTertiary = BlancoPuro,
    background = NegroCarbon,
    onBackground = BlancoPuro,
    surface = PlataOscuroSuperficie,
    onSurface = BlancoPuro,
    surfaceVariant = PlataOscuroVariante,
    onSurfaceVariant = BlancoPuro,
    error = RojoError,
    onError = NegroCarbon
)

private val LightColorScheme = lightColorScheme(
    primary = VerdeLimaOscuro,
    onPrimary = BlancoPuro,
    primaryContainer = Color(0xFFD6F5BE),
    onPrimaryContainer = NegroCarbon,
    secondary = AzulElectricoOscuro,
    onSecondary = BlancoPuro,
    secondaryContainer = Color(0xFFD0EAFF),
    onSecondaryContainer = NegroCarbon,
    tertiary = MoradoOscuro,
    onTertiary = BlancoPuro,
    background = FondoClaroPerla,
    onBackground = NegroCarbon,
    surface = PlataClaroSuperficie,
    onSurface = NegroCarbon,
    surfaceVariant = PlataClaroVariante,
    onSurfaceVariant = NegroCarbon,
    error = RojoErrorOscuro,
    onError = BlancoPuro
)

@Composable
fun amarilloTema(): Color {
    return if (isSystemInDarkTheme()) AmarilloSol else AmarilloOscuro
}

@Composable
fun moradoTema(): Color {
    return if (isSystemInDarkTheme()) MoradoNeon else MoradoOscuro
}

@Composable
fun MotorWorldTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}