package com.dayplan.app.ui.theme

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = Blue40,
    onPrimary = Neutral99,
    primaryContainer = Blue90,
    onPrimaryContainer = Blue30,
    secondary = Teal40,
    onSecondary = Neutral99,
    secondaryContainer = Teal90,
    onSecondaryContainer = Teal30,
    tertiary = Purple40,
    onTertiary = Neutral99,
    tertiaryContainer = Purple80,
    onTertiaryContainer = PurpleGrey40,
    error = Error40,
    onError = Neutral99,
    errorContainer = Error80,
    onErrorContainer = Color(0xFF410002),
    background = Neutral99,
    onBackground = Neutral10,
    surface = Neutral99,
    onSurface = Neutral10,
    surfaceVariant = Neutral90,
    onSurfaceVariant = Neutral30,
    outline = Neutral50,
    outlineVariant = Neutral80,
    inverseSurface = Neutral20,
    inverseOnSurface = Neutral95,
    inversePrimary = Blue80,
    surfaceBright = Neutral99,
    surfaceDim = Neutral90,
    surfaceContainerLowest = Neutral99,
    surfaceContainerLow = Neutral95,
    surfaceContainer = Neutral90,
    surfaceContainerHigh = Color(0xFFE0DBE0),
    surfaceContainerHighest = Color(0xFFDAD4DA)
)

private val DarkColorScheme = darkColorScheme(
    primary = Blue80,
    onPrimary = Blue30,
    primaryContainer = Blue40,
    onPrimaryContainer = Blue90,
    secondary = Teal80,
    onSecondary = Teal30,
    secondaryContainer = Teal40,
    onSecondaryContainer = Teal90,
    tertiary = Purple80,
    onTertiary = PurpleGrey40,
    tertiaryContainer = Purple40,
    onTertiaryContainer = PurpleGrey80,
    error = Error80,
    onError = Color(0xFF690005),
    errorContainer = Error40,
    onErrorContainer = Error80,
    background = Neutral10,
    onBackground = Neutral90,
    surface = Neutral10,
    onSurface = Neutral90,
    surfaceVariant = Neutral30,
    onSurfaceVariant = Neutral80,
    outline = Neutral60,
    outlineVariant = Neutral30,
    inverseSurface = Neutral90,
    inverseOnSurface = Neutral20,
    inversePrimary = Blue40,
    surfaceBright = Neutral30,
    surfaceDim = Neutral10,
    surfaceContainerLowest = Color(0xFF0F0D10),
    surfaceContainerLow = Neutral20,
    surfaceContainer = Neutral20,
    surfaceContainerHigh = Neutral30,
    surfaceContainerHighest = Neutral40
)

@Composable
fun DayPlanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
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
            @Suppress("DEPRECATION")
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = DayPlanTypography,
        shapes = DayPlanShapes,
        content = content
    )
}
