package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.data.preferences.ThemeConfig

val LocalThemeConfig = compositionLocalOf { ThemeConfig() }

@Composable
fun LichVanNienTheme(
    themeConfig: ThemeConfig = ThemePresets.forPreset(com.example.data.preferences.AppThemePreset.IMPERIAL_LACQUER),
    content: @Composable () -> Unit
) {
    val accent = Color(themeConfig.accentColorArgb)
    val textPrimary = Color(themeConfig.textColorArgb)
    val textSecondary = Color(themeConfig.secondaryTextColorArgb)
    val cardColor = Color(themeConfig.cardColorArgb)
    val surfaceBg = Color(themeConfig.surfaceBackgroundArgb)
    val isDark = cardColor.luminance() < 0.45f
    val onAccent = if (accent.luminance() > 0.5f) Color(0xFF1A1410) else Color.White

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = accent.copy(alpha = 0.20f),
            onPrimaryContainer = textPrimary,
            secondary = textSecondary,
            onSecondary = cardColor,
            background = surfaceBg,
            onBackground = textPrimary,
            surface = cardColor,
            onSurface = textPrimary,
            surfaceVariant = cardColor.copy(alpha = 0.85f),
            onSurfaceVariant = textSecondary,
            outline = accent.copy(alpha = 0.35f),
            error = Color(0xFFFF7A7A),
            onError = Color(0xFF2B0000)
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = accent.copy(alpha = 0.14f),
            onPrimaryContainer = textPrimary,
            secondary = textSecondary,
            onSecondary = cardColor,
            background = surfaceBg,
            onBackground = textPrimary,
            surface = cardColor,
            onSurface = textPrimary,
            surfaceVariant = cardColor.copy(alpha = 0.90f),
            onSurfaceVariant = textSecondary,
            outline = accent.copy(alpha = 0.28f),
            error = Color(0xFFC62828),
            onError = Color.White
        )
    }

    val typography = FontDefinitions.buildTypography(themeConfig)

    CompositionLocalProvider(LocalThemeConfig provides themeConfig) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
