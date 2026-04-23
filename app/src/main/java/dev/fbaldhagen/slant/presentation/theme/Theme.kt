package dev.fbaldhagen.slant.presentation.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = SlantPrimary,
    secondary = SlantSecondary,
    background = SlantBackground,
    surface = SlantSurface,
    error = SlantError,
    onPrimary = SlantSurface,
    onSecondary = SlantSurface,
    onBackground = SlantPrimary,
    onSurface = SlantPrimary
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkSlantPrimary,
    secondary = SlantSecondary,
    background = DarkSlantBackground,
    surface = DarkSlantSurface,
    error = SlantError,
    onPrimary = DarkSlantBackground,
    onSecondary = DarkSlantBackground,
    onBackground = DarkSlantLine,
    onSurface = DarkSlantLine
)

@Composable
fun SlantPuzzleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SlantTypography,
        content = content
    )
}