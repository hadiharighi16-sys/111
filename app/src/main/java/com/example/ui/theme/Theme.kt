package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val VibeatDarkColorScheme = darkColorScheme(
    primary = ProLavenderPrimary,
    onPrimary = ProLavenderOnPrimary,
    primaryContainer = ProLavenderContainer,
    onPrimaryContainer = ProLavenderOnContainer,
    secondary = ProSecondary,
    onSecondary = ProOnSecondary,
    background = ProDarkBackground,
    onBackground = ProTextPrimaryDark,
    surface = ProDarkSurfaceContainer,
    onSurface = ProTextPrimaryDark,
    surfaceVariant = ProDarkSurfaceVariant,
    onSurfaceVariant = ProTextSecondaryDark
)

private val VibeatLightColorScheme = lightColorScheme(
    primary = ProLightPrimary,
    onPrimary = ProLightOnPrimary,
    primaryContainer = ProLightPrimaryContainer,
    secondary = ProLightPrimary,
    background = ProLightBackground,
    onBackground = ProTextPrimaryLight,
    surface = ProLightSurface,
    onSurface = ProTextPrimaryLight,
    surfaceVariant = ProLightSurfaceCard,
    onSurfaceVariant = ProTextSecondaryLight
)

@Composable
fun VibeatTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> VibeatDarkColorScheme
        else -> VibeatLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

