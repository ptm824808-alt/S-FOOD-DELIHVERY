package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = lightColorScheme(
    primary = PrimarySaffron,
    secondary = SecondarySlate,
    tertiary = TomatoRed,
    background = DarkBackground,
    surface = DarkSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = TextCream,
    onSurface = TextCream,
    surfaceVariant = SecondaryLight,
    onSurfaceVariant = TextCream
)

// Fallback light scheme (but we default to our premium editorial light theme)
private val LightColorScheme = lightColorScheme(
    primary = PrimarySaffron,
    secondary = SecondarySlate,
    tertiary = TomatoRed,
    background = DarkBackground,
    surface = DarkSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = TextCream,
    onSurface = TextCream,
    surfaceVariant = SecondaryLight,
    onSurfaceVariant = TextCream
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Default to our beautiful editorial light theme
    dynamicColor: Boolean = false, // Use our handcrafted luxury palette
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        content = content
    )
}
