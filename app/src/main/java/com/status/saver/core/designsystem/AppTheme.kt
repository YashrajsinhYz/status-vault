package com.status.saver.core.designsystem

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.status.saver.domain.model.ThemeMode

data class ExtendedColors(
    val border: Color,
    val elevatedSurface: Color,
    val secondaryText: Color,
    val success: Color,
    val favorite: Color
)

private val LightExtendedColors = ExtendedColors(
    border = AppColors.LightBorder,
    elevatedSurface = AppColors.LightElevatedSurface,
    secondaryText = AppColors.LightSecondaryText,
    success = AppColors.Success,
    favorite = AppColors.Favorite
)

private val DarkExtendedColors = ExtendedColors(
    border = AppColors.DarkBorder,
    elevatedSurface = AppColors.DarkElevatedSurface,
    secondaryText = AppColors.DarkSecondaryText,
    success = AppColors.Success,
    favorite = AppColors.Favorite
)

val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = AppColors.LightPrimary,
    onPrimary = AppColors.LightOnPrimary,
    primaryContainer = AppColors.LightPrimaryContainer,
    onPrimaryContainer = AppColors.LightOnPrimaryContainer,
    secondary = AppColors.LightSecondary,
    onSecondary = Color.White,
    background = AppColors.LightBackground,
    onBackground = AppColors.LightText,
    surface = AppColors.LightSurface,
    onSurface = AppColors.LightText,
    surfaceVariant = AppColors.LightElevatedSurface,
    onSurfaceVariant = AppColors.LightSecondaryText,
    outline = AppColors.LightBorder,
    outlineVariant = AppColors.LightBorder,
    error = AppColors.Error,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = AppColors.DarkPrimary,
    onPrimary = AppColors.DarkOnPrimary,
    primaryContainer = AppColors.DarkPrimaryContainer,
    onPrimaryContainer = AppColors.DarkOnPrimaryContainer,
    secondary = AppColors.DarkSecondaryText,
    onSecondary = AppColors.DarkBackground,
    background = AppColors.DarkBackground,
    onBackground = AppColors.DarkText,
    surface = AppColors.DarkSurface,
    onSurface = AppColors.DarkText,
    surfaceVariant = AppColors.DarkElevatedSurface,
    onSurfaceVariant = AppColors.DarkSecondaryText,
    outline = AppColors.DarkBorder,
    outlineVariant = AppColors.DarkBorder,
    error = AppColors.Error,
    onError = Color.White
)

@Composable
fun StatusVaultTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme
    val extendedColors = if (isDark) DarkExtendedColors else LightExtendedColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !isDark
            insetsController.isAppearanceLightNavigationBars = !isDark
        }
    }

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}

object StatusVaultThemeDefaults {
    val extendedColors: ExtendedColors
        @Composable get() = LocalExtendedColors.current
}
