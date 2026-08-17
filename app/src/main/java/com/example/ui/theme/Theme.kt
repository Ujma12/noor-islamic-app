package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = NoorGoldRadiant,
    onPrimary = NoorDarkBackground,
    primaryContainer = NoorEmeraldContainer,
    onPrimaryContainer = NoorGoldLight,
    secondary = NoorTealAccent,
    onSecondary = NoorDarkBackground,
    secondaryContainer = NoorDarkCard,
    onSecondaryContainer = NoorLightText,
    tertiary = NoorAmber,
    onTertiary = NoorDarkBackground,
    background = NoorDarkBackground,
    onBackground = NoorLightText,
    surface = NoorDarkSurface,
    onSurface = NoorLightText,
    surfaceVariant = NoorDarkCard,
    onSurfaceVariant = NoorLightMuted,
    outline = NoorDarkOutline
)

private val LightColorScheme = lightColorScheme(
    primary = NoorEmeraldPrimary,
    onPrimary = NoorSandSurface,
    primaryContainer = NoorEmeraldSubtle,
    onPrimaryContainer = NoorEmeraldDark,
    secondary = NoorGold,
    onSecondary = NoorEmeraldDark,
    secondaryContainer = NoorGoldLight,
    onSecondaryContainer = NoorGoldContainer,
    tertiary = NoorTealAccent,
    onTertiary = NoorSandSurface,
    background = NoorSandBackground,
    onBackground = NoorSlateText,
    surface = NoorSandSurface,
    onSurface = NoorSlateText,
    surfaceVariant = NoorSandCard,
    onSurfaceVariant = NoorMutedText,
    outline = NoorSandOutline
)

@Composable
fun NoorTheme(
    themeMode: String = "system",
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> systemDark
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isDark -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDark
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
