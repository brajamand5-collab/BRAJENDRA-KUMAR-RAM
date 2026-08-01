package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = AurionaSecondary,
    onPrimary = AurionaOnSecondary,
    primaryContainer = AurionaPrimary,
    onPrimaryContainer = AurionaPrimaryContainer,
    secondary = AurionaSecondary,
    onSecondary = AurionaOnSecondary,
    tertiary = AurionaTertiary,
    background = AurionaBackgroundDark,
    surface = AurionaSurfaceDark,
    onBackground = AurionaOnSurfaceDark,
    onSurface = AurionaOnSurfaceDark
)

private val LightColorScheme = lightColorScheme(
    primary = AurionaPrimary,
    onPrimary = AurionaOnPrimary,
    primaryContainer = AurionaPrimaryContainer,
    onPrimaryContainer = AurionaOnPrimaryContainer,
    secondary = AurionaSecondary,
    onSecondary = AurionaOnSecondary,
    secondaryContainer = AurionaSecondaryContainer,
    onSecondaryContainer = AurionaOnSecondaryContainer,
    tertiary = AurionaTertiary,
    onTertiary = AurionaOnTertiary,
    tertiaryContainer = AurionaTertiaryContainer,
    onTertiaryContainer = AurionaOnTertiaryContainer,
    background = AurionaBackgroundLight,
    surface = AurionaSurfaceLight,
    surfaceVariant = AurionaSurfaceVariantLight,
    onBackground = AurionaOnSurfaceLight,
    onSurface = AurionaOnSurfaceLight,
    outline = AurionaBorderLight
)

@Composable
fun AurionaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    AurionaTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
}

