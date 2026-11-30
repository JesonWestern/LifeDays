package com.lifedays.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// 「岁月」的配色：紫罗兰主色 + 珊瑚橙点缀，搭配暖白背景，像一张生日贺卡。
private val LightColors = lightColorScheme(
    primary = Color(0xFF6C4CE0),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE7DEFF),
    onPrimaryContainer = Color(0xFF21005D),

    secondary = Color(0xFFE4572E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFDAD0),
    onSecondaryContainer = Color(0xFF3A0B00),

    tertiary = Color(0xFF0E9F8E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFB8F0E7),
    onTertiaryContainer = Color(0xFF00201B),

    background = Color(0xFFFBF8FF),
    onBackground = Color(0xFF1B1B22),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1B1B22),
    surfaceVariant = Color(0xFFEBE6F5),
    onSurfaceVariant = Color(0xFF49454F),
    outline = Color(0xFF7A757F),
    outlineVariant = Color(0xFFCBC4CF),

    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFC8B6FF),
    onPrimary = Color(0xFF32215B),
    primaryContainer = Color(0xFF49397A),
    onPrimaryContainer = Color(0xFFE7DEFF),

    secondary = Color(0xFFFFB4A0),
    onSecondary = Color(0xFF5C1400),
    secondaryContainer = Color(0xFF7F2C12),
    onSecondaryContainer = Color(0xFFFFDAD0),

    tertiary = Color(0xFF7FDDCB),
    onTertiary = Color(0xFF003731),
    tertiaryContainer = Color(0xFF005048),
    onTertiaryContainer = Color(0xFFB8F0E7),

    background = Color(0xFF131219),
    onBackground = Color(0xFFE6E1E9),
    surface = Color(0xFF1D1B23),
    onSurface = Color(0xFFE6E1E9),
    surfaceVariant = Color(0xFF49454F),
    onSurfaceVariant = Color(0xFFCBC4CF),
    outline = Color(0xFF958F99),
    outlineVariant = Color(0xFF49454F),

    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
)

@Composable
fun LifeDaysTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColors else LightColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
            @Suppress("DEPRECATION")
            window.statusBarColor = Color.Transparent.toArgb()
            @Suppress("DEPRECATION")
            window.navigationBarColor = Color.Transparent.toArgb()
        }
    }

    MaterialTheme(colorScheme = colors, content = content)
}
