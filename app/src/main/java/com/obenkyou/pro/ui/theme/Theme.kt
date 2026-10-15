package com.obenkyou.pro.ui.theme

import android.app.Activity
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.obenkyou.pro.data.AppPreferences

/**
 * Konversi [ObenkyouThemePalette] ke Material 3 [ColorScheme].
 */
fun ObenkyouThemePalette.toColorScheme(): ColorScheme {
    return if (isDark) {
        darkColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = surfaceVariant,
            onPrimaryContainer = textPrimary,
            secondary = accent,
            onSecondary = onPrimary,
            secondaryContainer = surfaceVariant,
            onSecondaryContainer = textPrimary,
            tertiary = kunyomiColor,
            onTertiary = onPrimary,
            background = background,
            onBackground = textPrimary,
            surface = surface,
            onSurface = textPrimary,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = textSecondary,
            outline = outline,
            error = masteryHard,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = surfaceVariant,
            onPrimaryContainer = textPrimary,
            secondary = accent,
            onSecondary = Color.White,
            secondaryContainer = surfaceVariant,
            onSecondaryContainer = textPrimary,
            tertiary = kunyomiColor,
            onTertiary = Color.White,
            background = background,
            onBackground = textPrimary,
            surface = surface,
            onSurface = textPrimary,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = textSecondary,
            outline = outline,
            error = masteryHard,
            onError = Color.White
        )
    }
}

@Composable
fun ObenkyouTheme(
    themePalette: ObenkyouThemePalette? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val palette = themePalette ?: run {
        val themeId = AppPreferences.getThemeId(context)
        ThemeRegistry.getThemeById(themeId)
    }

    val colorScheme = palette.toColorScheme()
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity
            activity?.window?.let { window ->
                window.statusBarColor = palette.background.toArgb()
                window.navigationBarColor = palette.background.toArgb()
                val insetsController = WindowCompat.getInsetsController(window, view)
                // Jika tema gelap, ikon status bar putih (false), jika terang, ikon status bar gelap (true)
                insetsController.isAppearanceLightStatusBars = !palette.isDark
                insetsController.isAppearanceLightNavigationBars = !palette.isDark
            }
        }
    }

    CompositionLocalProvider(LocalObenkyouPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

val LocalThemeUpdater = staticCompositionLocalOf<(String) -> Unit> { {} }
