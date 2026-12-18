package com.example.ui.theme

import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.preferences.AppFontChoice
import com.example.data.preferences.AppThemePreset
import com.example.data.preferences.BackgroundSource
import com.example.data.preferences.CardFrameStyle
import com.example.data.preferences.ThemeConfig

data class WallpaperOption(
    val id: String,
    val label: String,
    @DrawableRes val drawableRes: Int?
)

data class ColorSwatchOption(
    val label: String,
    val argb: Long
)

object ThemePresets {

    val builtinWallpapers = listOf(
        WallpaperOption("lacquer", "Sơn mài", R.drawable.img_bg_lacquer_1797558817256),
        WallpaperOption("lotus", "Hồ sen", R.drawable.img_bg_lotus_1797558818220),
        WallpaperOption("jade", "Trúc nguyệt", R.drawable.img_bg_jade_1797558816747),
        WallpaperOption("ink", "Thủy mặc", R.drawable.img_bg_ink_1797558817018),
        WallpaperOption("none", "Màu trơn", null)
    )

    val accentSwatches = listOf(
        ColorSwatchOption("Vàng kim", 0xFFF4C95DL),
        ColorSwatchOption("Đỏ son", 0xFFD94343L),
        ColorSwatchOption("Hồng sen", 0xFFC24D68L),
        ColorSwatchOption("Ngọc bích", 0xFF34D399L),
        ColorSwatchOption("Thổ chu", 0xFFB84A2CL),
        ColorSwatchOption("Xanh lam", 0xFF60A5FAL),
        ColorSwatchOption("Tím huế", 0xFFA78BFAL)
    )

    val textSwatches = listOf(
        ColorSwatchOption("Trắng ngà", 0xFFFFF6E9L),
        ColorSwatchOption("Trắng tinh", 0xFFFFFFFFL),
        ColorSwatchOption("Ngọc nhạt", 0xFFECFDF5L),
        ColorSwatchOption("Mực tàu", 0xFF1F1A17L),
        ColorSwatchOption("Xanh thẫm", 0xFF162A24L),
        ColorSwatchOption("Than chì", 0xFF1E293BL)
    )

    val cardSwatches = listOf(
        ColorSwatchOption("Sơn mài", 0xFF28080CL),
        ColorSwatchOption("Than đêm", 0xFF161C26L),
        ColorSwatchOption("Ngọc thẫm", 0xFF0D2D27L),
        ColorSwatchOption("Trắng sữa", 0xFFFFFFFFL),
        ColorSwatchOption("Giấy dó", 0xFFFFFBF2L),
        ColorSwatchOption("Hồng phấn", 0xFFFFF4F6L)
    )

    val elementColorSwatches = listOf(
        ColorSwatchOption("Xanh dương", 0xFF3B82F6L),
        ColorSwatchOption("Xanh thiên thanh", 0xFF38BDF8L),
        ColorSwatchOption("Xanh ngọc", 0xFF10B981L),
        ColorSwatchOption("Xanh lá", 0xFF22C55EL),
        ColorSwatchOption("Đỏ son", 0xFFEF4444L),
        ColorSwatchOption("Đỏ thẫm", 0xFFB91C1CL),
        ColorSwatchOption("Vàng kim", 0xFFF4C95DL),
        ColorSwatchOption("Cam san hô", 0xFFF97316L),
        ColorSwatchOption("Hồng sen", 0xFFEC4899L),
        ColorSwatchOption("Tím huế", 0xFFA855F7L),
        ColorSwatchOption("Trắng tinh", 0xFFFFFFFFL),
        ColorSwatchOption("Trắng ngà", 0xFFFFF6E9L),
        ColorSwatchOption("Đen mực", 0xFF1A1410L),
        ColorSwatchOption("Xám than", 0xFF475569L)
    )

    fun drawableForWallpaperId(id: String): Int? =
        builtinWallpapers.firstOrNull { it.id == id }?.drawableRes

    fun forPreset(preset: AppThemePreset): ThemeConfig = when (preset) {
        AppThemePreset.IMPERIAL_LACQUER -> ThemeConfig(
            preset = AppThemePreset.IMPERIAL_LACQUER,
            backgroundSource = BackgroundSource.THEME_DEFAULT,
            builtinWallpaperId = "lacquer",
            customImagePath = null,
            backgroundDimAlpha = 0.25f,
            cardOpacity = 0.80f,
            accentColorArgb = 0xFFF4C95DL,
            textColorArgb = 0xFFFFF6E9L,
            secondaryTextColorArgb = 0xFFE8D1B8L,
            cardColorArgb = 0xFF28080CL,
            surfaceBackgroundArgb = 0xFF3E0A10L,
            isDarkPalette = true,
            cardFrameStyle = CardFrameStyle.SOFT_OUTLINED,
            clockFont = AppFontChoice.BOOKERLAM,
            headingFont = AppFontChoice.BOOKERLY,
            bodyFont = AppFontChoice.BOOKERLAM_SANS,
            fontSizeScale = 1.0f,
            fontWeightLevel = 1,
            letterSpacingSp = 0.0f
        )

        AppThemePreset.DAWN_LOTUS -> ThemeConfig(
            preset = AppThemePreset.DAWN_LOTUS,
            backgroundSource = BackgroundSource.THEME_DEFAULT,
            builtinWallpaperId = "lotus",
            customImagePath = null,
            backgroundDimAlpha = 0.12f,
            cardOpacity = 0.86f,
            accentColorArgb = 0xFFC24D68L,
            textColorArgb = 0xFF1A2822L,
            secondaryTextColorArgb = 0xFF4B5F55L,
            cardColorArgb = 0xFFFFFFFFL,
            surfaceBackgroundArgb = 0xFFF4F1EAL,
            isDarkPalette = false,
            cardFrameStyle = CardFrameStyle.GLASS_ROUNDED,
            clockFont = AppFontChoice.BOOKERLY,
            headingFont = AppFontChoice.BOOKERLAM,
            bodyFont = AppFontChoice.BOOKERLAM_SANS,
            fontSizeScale = 1.0f,
            fontWeightLevel = 1,
            letterSpacingSp = 0.0f
        )

        AppThemePreset.JADE_PAVILION -> ThemeConfig(
            preset = AppThemePreset.JADE_PAVILION,
            backgroundSource = BackgroundSource.THEME_DEFAULT,
            builtinWallpaperId = "jade",
            customImagePath = null,
            backgroundDimAlpha = 0.28f,
            cardOpacity = 0.78f,
            accentColorArgb = 0xFF6EE7B7L,
            textColorArgb = 0xFFECFDF5L,
            secondaryTextColorArgb = 0xFFA6D5C4L,
            cardColorArgb = 0xFF0C2A24L,
            surfaceBackgroundArgb = 0xFF08201BL,
            isDarkPalette = true,
            cardFrameStyle = CardFrameStyle.SOFT_OUTLINED,
            clockFont = AppFontChoice.BOOKERLAM,
            headingFont = AppFontChoice.BOOKERLAM_SANS,
            bodyFont = AppFontChoice.BOOKERLY,
            fontSizeScale = 1.0f,
            fontWeightLevel = 1,
            letterSpacingSp = 0.05f
        )

        AppThemePreset.INK_WASH_NIGHT -> ThemeConfig(
            preset = AppThemePreset.INK_WASH_NIGHT,
            backgroundSource = BackgroundSource.THEME_DEFAULT,
            builtinWallpaperId = "ink",
            customImagePath = null,
            backgroundDimAlpha = 0.30f,
            cardOpacity = 0.82f,
            accentColorArgb = 0xFFE2B76BL,
            textColorArgb = 0xFFF1F5F9L,
            secondaryTextColorArgb = 0xFFAEB9C9L,
            cardColorArgb = 0xFF161C26L,
            surfaceBackgroundArgb = 0xFF10151DL,
            isDarkPalette = true,
            cardFrameStyle = CardFrameStyle.ELEVATED_SOLID,
            clockFont = AppFontChoice.BOOKERLY,
            headingFont = AppFontChoice.BOOKERLY,
            bodyFont = AppFontChoice.BOOKERLAM_SANS,
            fontSizeScale = 1.0f,
            fontWeightLevel = 1,
            letterSpacingSp = 0.0f
        )

        AppThemePreset.DO_PAPER_MINIMAL -> ThemeConfig(
            preset = AppThemePreset.DO_PAPER_MINIMAL,
            backgroundSource = BackgroundSource.BUILTIN_WALLPAPER,
            builtinWallpaperId = "none",
            customImagePath = null,
            backgroundDimAlpha = 0.0f,
            cardOpacity = 0.94f,
            accentColorArgb = 0xFFB84A2CL,
            textColorArgb = 0xFF281E16L,
            secondaryTextColorArgb = 0xFF6B5A4CL,
            cardColorArgb = 0xFFFFFBF2L,
            surfaceBackgroundArgb = 0xFFF3EBD9L,
            isDarkPalette = false,
            cardFrameStyle = CardFrameStyle.SOFT_OUTLINED,
            clockFont = AppFontChoice.BOOKERLAM,
            headingFont = AppFontChoice.BOOKERLAM,
            bodyFont = AppFontChoice.BOOKERLAM_SANS,
            fontSizeScale = 1.0f,
            fontWeightLevel = 1,
            letterSpacingSp = 0.1f
        )
    }
}
