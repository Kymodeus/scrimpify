package com.dizon.taiwanexpenses.ui.theme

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
    primary = GreenLight,
    onPrimary = TextOnPrimary,
    primaryContainer = GreenDark,
    onPrimaryContainer = TextOnPrimary,
    secondary = GoldLight,
    onSecondary = TextOnSecondary,
    secondaryContainer = GoldDark,
    onSecondaryContainer = TextOnSecondary,
    tertiary = GoldLight,
    onTertiary = TextOnSecondary,
    tertiaryContainer = GoldDark,
    onTertiaryContainer = TextOnSecondary,
    background = SurfaceDark,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceLight,
    onSurfaceVariant = TextSecondary,
    error = Error,
    onError = TextOnPrimary,
    errorContainer = Error,
    onErrorContainer = TextOnPrimary,
    outline = SurfaceLight
)

private val LightColorScheme = lightColorScheme(
    primary = GreenPrimary,
    onPrimary = TextOnPrimary,
    primaryContainer = GreenLight,
    onPrimaryContainer = TextOnPrimary,
    secondary = GoldPrimary,
    onSecondary = TextOnSecondary,
    secondaryContainer = GoldLight,
    onSecondaryContainer = TextOnSecondary,
    tertiary = GoldPrimary,
    onTertiary = TextOnSecondary,
    tertiaryContainer = GoldLight,
    onTertiaryContainer = TextOnSecondary,
    background = SurfaceLight,
    onBackground = TextPrimary,
    surface = SurfaceLight,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceDark,
    onSurfaceVariant = TextSecondary,
    error = Error,
    onError = TextOnPrimary,
    errorContainer = Error,
    onErrorContainer = TextOnPrimary,
    outline = SurfaceDark
)

@Composable
fun TaiwanExpensesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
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
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}