package com.example.data.preferences

enum class AppThemePreset(
    val id: String,
    val displayName: String,
    val subtitle: String
) {
    IMPERIAL_LACQUER(
        id = "imperial_lacquer",
        displayName = "Sơn Mài Hoàng Kim",
        subtitle = "Đỏ son truyền thống & nhũ vàng sang trọng"
    ),
    DAWN_LOTUS(
        id = "dawn_lotus",
        displayName = "Sen Hạ Thanh Khiết",
        subtitle = "Sáng dịu nhẹ, màu nước hoa sen sớm mai"
    ),
    JADE_PAVILION(
        id = "jade_pavilion",
        displayName = "Ngọc Bích Cổ Điển",
        subtitle = "Lục bảo trầm tĩnh dưới ánh trăng trúc"
    ),
    INK_WASH_NIGHT(
        id = "ink_wash_night",
        displayName = "Thủy Mặc Trầm Mặc",
        subtitle = "Tối tương phản cao, non nước thủy mặc"
    ),
    DO_PAPER_MINIMAL(
        id = "do_paper_minimal",
        displayName = "Giấy Dó Tối Giản",
        subtitle = "Nền kem giấy dó ấm áp, thanh lịch hiện đại"
    );

    companion object {
        fun fromId(id: String?): AppThemePreset =
            entries.firstOrNull { it.id == id } ?: IMPERIAL_LACQUER
    }
}

enum class AppFontChoice(
    val id: String,
    val displayName: String,
    val styleHint: String
) {
    BOOKERLAM(
        id = "bookerlam",
        displayName = "Bookerlam",
        styleHint = "Serif cổ điển, trang nhã"
    ),
    BOOKERLY(
        id = "bookerly",
        displayName = "Bookerly",
        styleHint = "Serif đọc sách rõ nét"
    ),
    BOOKERLAM_SANS(
        id = "bookerlam_sans",
        displayName = "Bookerlam Sans",
        styleHint = "Sans-serif Việt hiện đại"
    ),
    SYSTEM_SANS(
        id = "system_sans",
        displayName = "Hệ thống (Sans)",
        styleHint = "Font không chân mặc định của máy"
    ),
    SYSTEM_SERIF(
        id = "system_serif",
        displayName = "Hệ thống (Serif)",
        styleHint = "Font có chân mặc định của máy"
    ),
    SYSTEM_MONO(
        id = "system_mono",
        displayName = "Hệ thống (Mono)",
        styleHint = "Font đơn cách đều của máy"
    ),
    CUSTOM_FILE(
        id = "custom_file",
        displayName = "Font đã nạp",
        styleHint = "Tệp .ttf / .otf từ thiết bị"
    );

    companion object {
        fun fromId(id: String?): AppFontChoice =
            entries.firstOrNull { it.id == id } ?: BOOKERLAM_SANS
    }
}

enum class BackgroundSource(val id: String) {
    THEME_DEFAULT("theme_default"),
    BUILTIN_WALLPAPER("builtin_wallpaper"),
    CUSTOM_GALLERY("custom_gallery");

    companion object {
        fun fromId(id: String?): BackgroundSource =
            entries.firstOrNull { it.id == id } ?: THEME_DEFAULT
    }
}

enum class CardFrameStyle(
    val id: String,
    val displayName: String
) {
    GLASS_ROUNDED("glass_rounded", "Kính mờ bo tròn"),
    SOFT_OUTLINED("soft_outlined", "Viền mảnh thanh lịch"),
    ELEVATED_SOLID("elevated_solid", "Thẻ nổi sắc nét"),
    MINIMAL_BORDERLESS("minimal_borderless", "Tối giản không viền");

    companion object {
        fun fromId(id: String?): CardFrameStyle =
            entries.firstOrNull { it.id == id } ?: GLASS_ROUNDED
    }
}

enum class CustomStyleTarget(
    val id: String,
    val label: String
) {
    CLOCK("clock", "Đồng hồ"),
    SOLAR_NUMBER("solar_number", "Số Dương lịch"),
    SOLAR_TEXT("solar_text", "Chữ Dương lịch"),
    LUNAR_NUMBER("lunar_number", "Số Âm lịch"),
    LUNAR_TEXT("lunar_text", "Chữ Âm lịch")
}

data class ElementTextStyle(
    val colorArgb: Long? = null,
    val sizeScale: Float = 1.0f,
    val weightLevel: Int? = null, // null = mặc định; 0=Mảnh, 1=Thường, 2=Vừa, 3=Đậm, 4=Rất đậm
    val isItalic: Boolean = false,
    val fontChoice: AppFontChoice? = null
)

enum class QrSourceMode(val id: String, val label: String) {
    BANK_VIETQR("bank_vietqr", "Tạo QR ngân hàng"),
    UPLOADED_IMAGE("uploaded_image", "Ảnh QR từ máy");

    companion object {
        fun fromId(id: String?): QrSourceMode =
            entries.firstOrNull { it.id == id } ?: BANK_VIETQR
    }
}

data class BuiltinWallpaper(
    val id: String,
    val name: String,
    val drawableResName: String?
)

data class ThemeConfig(
    val preset: AppThemePreset = AppThemePreset.IMPERIAL_LACQUER,
    val backgroundSource: BackgroundSource = BackgroundSource.THEME_DEFAULT,
    val builtinWallpaperId: String = "lacquer",
    val customImagePath: String? = null,
    val backgroundDimAlpha: Float = 0.28f,
    val cardOpacity: Float = 0.84f,
    val accentColorArgb: Long = 0xFFF4C95DL,
    val textColorArgb: Long = 0xFFFFF6E9L,
    val secondaryTextColorArgb: Long = 0xFFE6CEB5L,
    val cardColorArgb: Long = 0xFF2B090DL,
    val surfaceBackgroundArgb: Long = 0xFF3A0B10L,
    val isDarkPalette: Boolean = true,
    val cardFrameStyle: CardFrameStyle = CardFrameStyle.SOFT_OUTLINED,
    val clockFont: AppFontChoice = AppFontChoice.BOOKERLAM,
    val headingFont: AppFontChoice = AppFontChoice.BOOKERLY,
    val bodyFont: AppFontChoice = AppFontChoice.BOOKERLAM_SANS,
    val customFontPath: String? = null,
    val customFontName: String? = null,
    val fontSizeScale: Float = 1.0f,
    val fontWeightLevel: Int = 1, // 0 = Nhẹ, 1 = Vừa, 2 = Đậm
    val letterSpacingSp: Float = 0.0f,
    val clockStyle: ElementTextStyle = ElementTextStyle(),
    val solarNumberStyle: ElementTextStyle = ElementTextStyle(),
    val solarTextStyle: ElementTextStyle = ElementTextStyle(),
    val lunarNumberStyle: ElementTextStyle = ElementTextStyle(),
    val lunarTextStyle: ElementTextStyle = ElementTextStyle(),
    val showPinnedCard: Boolean = true,
    val showOwnerInfo: Boolean = false,
    val ownerDisplayName: String = "",
    val ownerSubtitle: String = "",
    val showLockscreenQr: Boolean = false,
    val qrSourceMode: QrSourceMode = QrSourceMode.BANK_VIETQR,
    val qrBankBin: String = "970436",
    val qrBankAccount: String = "",
    val qrAccountOwner: String = "",
    val customQrImagePath: String? = null
)
