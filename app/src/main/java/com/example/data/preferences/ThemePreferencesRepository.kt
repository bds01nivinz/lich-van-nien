package com.example.data.preferences

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemePresets
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

private val Context.themeDataStore: DataStore<Preferences> by preferencesDataStore(name = "theme_prefs")

class ThemePreferencesRepository(private val context: Context) {

    private object Keys {
        val PRESET_ID = stringPreferencesKey("preset_id")
        val BG_SOURCE = stringPreferencesKey("bg_source")
        val BUILTIN_WALLPAPER_ID = stringPreferencesKey("builtin_wallpaper_id")
        val CUSTOM_IMAGE_PATH = stringPreferencesKey("custom_image_path")
        val BG_DIM_ALPHA = floatPreferencesKey("bg_dim_alpha")
        val CARD_OPACITY = floatPreferencesKey("card_opacity")
        val ACCENT_COLOR = longPreferencesKey("accent_color")
        val TEXT_COLOR = longPreferencesKey("text_color")
        val SECONDARY_TEXT_COLOR = longPreferencesKey("secondary_text_color")
        val CARD_COLOR = longPreferencesKey("card_color")
        val SURFACE_BG_COLOR = longPreferencesKey("surface_bg_color")
        val IS_DARK_PALETTE = booleanPreferencesKey("is_dark_palette")
        val CARD_FRAME_STYLE = stringPreferencesKey("card_frame_style")
        val CLOCK_FONT = stringPreferencesKey("clock_font")
        val HEADING_FONT = stringPreferencesKey("heading_font")
        val BODY_FONT = stringPreferencesKey("body_font")
        val CUSTOM_FONT_PATH = stringPreferencesKey("custom_font_path")
        val CUSTOM_FONT_NAME = stringPreferencesKey("custom_font_name")
        val FONT_SIZE_SCALE = floatPreferencesKey("font_size_scale")
        val FONT_WEIGHT_LEVEL = intPreferencesKey("font_weight_level")
        val LETTER_SPACING_SP = floatPreferencesKey("letter_spacing_sp")
        val SAMPLE_DATA_SEEDED = booleanPreferencesKey("sample_data_seeded")
        val LEGACY_SAMPLE_CLEANED = booleanPreferencesKey("legacy_sample_cleaned")
        val LOCKSCREEN_ENABLED = booleanPreferencesKey("lockscreen_enabled")
        val CLOCK_STYLE = stringPreferencesKey("clock_style")
        val SOLAR_NUMBER_STYLE = stringPreferencesKey("solar_number_style")
        val SOLAR_TEXT_STYLE = stringPreferencesKey("solar_text_style")
        val LUNAR_NUMBER_STYLE = stringPreferencesKey("lunar_number_style")
        val LUNAR_TEXT_STYLE = stringPreferencesKey("lunar_text_style")
        val SHOW_PINNED_CARD = booleanPreferencesKey("show_pinned_card")
        val SHOW_OWNER_INFO = booleanPreferencesKey("show_owner_info")
        val OWNER_DISPLAY_NAME = stringPreferencesKey("owner_display_name")
        val OWNER_SUBTITLE = stringPreferencesKey("owner_subtitle")
        val SHOW_LOCKSCREEN_QR = booleanPreferencesKey("show_lockscreen_qr")
        val QR_SOURCE_MODE = stringPreferencesKey("qr_source_mode")
        val QR_BANK_BIN = stringPreferencesKey("qr_bank_bin")
        val QR_BANK_ACCOUNT = stringPreferencesKey("qr_bank_account")
        val QR_ACCOUNT_OWNER = stringPreferencesKey("qr_account_owner")
        val CUSTOM_QR_IMAGE_PATH = stringPreferencesKey("custom_qr_image_path")
    }

    val themeConfigFlow: Flow<ThemeConfig> = context.themeDataStore.data.map { prefs ->
        val preset = AppThemePreset.fromId(prefs[Keys.PRESET_ID])
        val base = ThemePresets.forPreset(preset)
        ThemeConfig(
            preset = preset,
            backgroundSource = BackgroundSource.fromId(prefs[Keys.BG_SOURCE] ?: base.backgroundSource.id),
            builtinWallpaperId = prefs[Keys.BUILTIN_WALLPAPER_ID] ?: base.builtinWallpaperId,
            customImagePath = prefs[Keys.CUSTOM_IMAGE_PATH],
            backgroundDimAlpha = prefs[Keys.BG_DIM_ALPHA] ?: base.backgroundDimAlpha,
            cardOpacity = prefs[Keys.CARD_OPACITY] ?: base.cardOpacity,
            accentColorArgb = prefs[Keys.ACCENT_COLOR] ?: base.accentColorArgb,
            textColorArgb = prefs[Keys.TEXT_COLOR] ?: base.textColorArgb,
            secondaryTextColorArgb = prefs[Keys.SECONDARY_TEXT_COLOR] ?: base.secondaryTextColorArgb,
            cardColorArgb = prefs[Keys.CARD_COLOR] ?: base.cardColorArgb,
            surfaceBackgroundArgb = prefs[Keys.SURFACE_BG_COLOR] ?: base.surfaceBackgroundArgb,
            isDarkPalette = prefs[Keys.IS_DARK_PALETTE] ?: base.isDarkPalette,
            cardFrameStyle = CardFrameStyle.fromId(prefs[Keys.CARD_FRAME_STYLE] ?: base.cardFrameStyle.id),
            clockFont = AppFontChoice.fromId(prefs[Keys.CLOCK_FONT] ?: base.clockFont.id),
            headingFont = AppFontChoice.fromId(prefs[Keys.HEADING_FONT] ?: base.headingFont.id),
            bodyFont = AppFontChoice.fromId(prefs[Keys.BODY_FONT] ?: base.bodyFont.id),
            customFontPath = prefs[Keys.CUSTOM_FONT_PATH],
            customFontName = prefs[Keys.CUSTOM_FONT_NAME],
            fontSizeScale = prefs[Keys.FONT_SIZE_SCALE] ?: base.fontSizeScale,
            fontWeightLevel = prefs[Keys.FONT_WEIGHT_LEVEL] ?: base.fontWeightLevel,
            letterSpacingSp = prefs[Keys.LETTER_SPACING_SP] ?: base.letterSpacingSp,
            clockStyle = decodeElementStyle(prefs[Keys.CLOCK_STYLE]),
            solarNumberStyle = decodeElementStyle(prefs[Keys.SOLAR_NUMBER_STYLE]),
            solarTextStyle = decodeElementStyle(prefs[Keys.SOLAR_TEXT_STYLE]),
            lunarNumberStyle = decodeElementStyle(prefs[Keys.LUNAR_NUMBER_STYLE]),
            lunarTextStyle = decodeElementStyle(prefs[Keys.LUNAR_TEXT_STYLE]),
            showPinnedCard = prefs[Keys.SHOW_PINNED_CARD] ?: true,
            showOwnerInfo = prefs[Keys.SHOW_OWNER_INFO] ?: false,
            ownerDisplayName = prefs[Keys.OWNER_DISPLAY_NAME].orEmpty(),
            ownerSubtitle = prefs[Keys.OWNER_SUBTITLE].orEmpty(),
            showLockscreenQr = prefs[Keys.SHOW_LOCKSCREEN_QR] ?: false,
            qrSourceMode = QrSourceMode.fromId(prefs[Keys.QR_SOURCE_MODE]),
            qrBankBin = prefs[Keys.QR_BANK_BIN] ?: "970436",
            qrBankAccount = prefs[Keys.QR_BANK_ACCOUNT].orEmpty(),
            qrAccountOwner = prefs[Keys.QR_ACCOUNT_OWNER].orEmpty(),
            customQrImagePath = prefs[Keys.CUSTOM_QR_IMAGE_PATH]
        )
    }

    val lockscreenEnabledFlow: Flow<Boolean> = context.themeDataStore.data.map { prefs ->
        prefs[Keys.LOCKSCREEN_ENABLED] ?: false
    }

    suspend fun isLockscreenEnabled(): Boolean {
        return lockscreenFlagFile(context).exists() ||
            (context.themeDataStore.data.first()[Keys.LOCKSCREEN_ENABLED] ?: false)
    }

    suspend fun setLockscreenEnabled(enabled: Boolean) {
        setLockscreenFlagSync(context, enabled)
        context.themeDataStore.edit { prefs ->
            prefs[Keys.LOCKSCREEN_ENABLED] = enabled
        }
    }

    suspend fun saveThemeConfig(config: ThemeConfig) {
        context.themeDataStore.edit { prefs ->
            prefs[Keys.PRESET_ID] = config.preset.id
            prefs[Keys.BG_SOURCE] = config.backgroundSource.id
            prefs[Keys.BUILTIN_WALLPAPER_ID] = config.builtinWallpaperId
            if (config.customImagePath != null) {
                prefs[Keys.CUSTOM_IMAGE_PATH] = config.customImagePath
            } else {
                prefs.remove(Keys.CUSTOM_IMAGE_PATH)
            }
            prefs[Keys.BG_DIM_ALPHA] = config.backgroundDimAlpha
            prefs[Keys.CARD_OPACITY] = config.cardOpacity
            prefs[Keys.ACCENT_COLOR] = config.accentColorArgb
            prefs[Keys.TEXT_COLOR] = config.textColorArgb
            prefs[Keys.SECONDARY_TEXT_COLOR] = config.secondaryTextColorArgb
            prefs[Keys.CARD_COLOR] = config.cardColorArgb
            prefs[Keys.SURFACE_BG_COLOR] = config.surfaceBackgroundArgb
            prefs[Keys.IS_DARK_PALETTE] = config.isDarkPalette
            prefs[Keys.CARD_FRAME_STYLE] = config.cardFrameStyle.id
            prefs[Keys.CLOCK_FONT] = config.clockFont.id
            prefs[Keys.HEADING_FONT] = config.headingFont.id
            prefs[Keys.BODY_FONT] = config.bodyFont.id
            if (config.customFontPath != null) {
                prefs[Keys.CUSTOM_FONT_PATH] = config.customFontPath
            } else {
                prefs.remove(Keys.CUSTOM_FONT_PATH)
            }
            if (config.customFontName != null) {
                prefs[Keys.CUSTOM_FONT_NAME] = config.customFontName
            } else {
                prefs.remove(Keys.CUSTOM_FONT_NAME)
            }
            prefs[Keys.FONT_SIZE_SCALE] = config.fontSizeScale
            prefs[Keys.FONT_WEIGHT_LEVEL] = config.fontWeightLevel
            prefs[Keys.LETTER_SPACING_SP] = config.letterSpacingSp
            prefs[Keys.CLOCK_STYLE] = encodeElementStyle(config.clockStyle)
            prefs[Keys.SOLAR_NUMBER_STYLE] = encodeElementStyle(config.solarNumberStyle)
            prefs[Keys.SOLAR_TEXT_STYLE] = encodeElementStyle(config.solarTextStyle)
            prefs[Keys.LUNAR_NUMBER_STYLE] = encodeElementStyle(config.lunarNumberStyle)
            prefs[Keys.LUNAR_TEXT_STYLE] = encodeElementStyle(config.lunarTextStyle)
            prefs[Keys.SHOW_PINNED_CARD] = config.showPinnedCard
            prefs[Keys.SHOW_OWNER_INFO] = config.showOwnerInfo
            prefs[Keys.OWNER_DISPLAY_NAME] = config.ownerDisplayName
            prefs[Keys.OWNER_SUBTITLE] = config.ownerSubtitle
            prefs[Keys.SHOW_LOCKSCREEN_QR] = config.showLockscreenQr
            prefs[Keys.QR_SOURCE_MODE] = config.qrSourceMode.id
            prefs[Keys.QR_BANK_BIN] = config.qrBankBin
            prefs[Keys.QR_BANK_ACCOUNT] = config.qrBankAccount
            prefs[Keys.QR_ACCOUNT_OWNER] = config.qrAccountOwner
            if (config.customQrImagePath != null) {
                prefs[Keys.CUSTOM_QR_IMAGE_PATH] = config.customQrImagePath
            } else {
                prefs.remove(Keys.CUSTOM_QR_IMAGE_PATH)
            }
        }
        writeThemeSnapshot(context, config)
    }

    suspend fun isLegacySampleCleaned(): Boolean {
        return context.themeDataStore.data.first()[Keys.LEGACY_SAMPLE_CLEANED] == true
    }

    suspend fun markLegacySampleCleaned() {
        context.themeDataStore.edit { prefs ->
            prefs[Keys.LEGACY_SAMPLE_CLEANED] = true
        }
    }

    suspend fun copyGalleryWallpaperToInternal(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "wallpapers").apply { mkdirs() }
            val outFile = File(dir, "custom_wallpaper_${System.currentTimeMillis()}.jpg")
            dir.listFiles()?.forEach { existing ->
                if (existing.name != outFile.name) existing.delete()
            }
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@runCatching null
            outFile.absolutePath
        }.getOrNull()
    }

    suspend fun copyQrImageToInternal(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "qr").apply { mkdirs() }
            val outFile = File(dir, "custom_qr_${System.currentTimeMillis()}.png")
            dir.listFiles()?.forEach { existing ->
                if (existing.name != outFile.name) existing.delete()
            }
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@runCatching null
            outFile.absolutePath
        }.getOrNull()
    }

    suspend fun importCustomFontFile(uri: Uri): Pair<String, String>? = withContext(Dispatchers.IO) {
        runCatching {
            val displayName = resolveFileName(uri) ?: "CustomFont.ttf"
            val dir = File(context.filesDir, "fonts").apply { mkdirs() }
            val ext = if (displayName.lowercase().endsWith(".otf")) "otf" else "ttf"
            val outFile = File(dir, "custom_font_${System.currentTimeMillis()}.$ext")
            dir.listFiles()?.forEach { existing ->
                if (existing.name != outFile.name) existing.delete()
            }
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@runCatching null

            // Validate the font file can actually be parsed by Android Typeface
            val parsed = Typeface.createFromFile(outFile)
            if (parsed == null) {
                outFile.delete()
                return@runCatching null
            }
            outFile.absolutePath to displayName.substringBeforeLast('.')
        }.getOrNull()
    }

    private fun resolveFileName(uri: Uri): String? {
        if (uri.scheme == "content") {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) return cursor.getString(idx)
                    }
                }
        }
        return uri.lastPathSegment
    }

    data class ThemeSnapshot(
        val accentArgb: Long,
        val textArgb: Long,
        val secondaryTextArgb: Long,
        val cardArgb: Long,
        val backgroundArgb: Long,
        val clockColorArgb: Long? = null,
        val solarTextColorArgb: Long? = null,
        val lunarTextColorArgb: Long? = null,
        val backgroundSourceId: String = BackgroundSource.THEME_DEFAULT.id,
        val builtinWallpaperId: String = "lacquer",
        val customImagePath: String? = null,
        val backgroundDimAlpha: Float = 0.25f,
        val cardOpacity: Float = 0.80f,
        val isDarkPalette: Boolean = true,
        val showPinnedCard: Boolean = true,
        val showOwnerInfo: Boolean = false,
        val ownerDisplayName: String = "",
        val ownerSubtitle: String = "",
        val showLockscreenQr: Boolean = false,
        val qrSourceModeId: String = QrSourceMode.BANK_VIETQR.id,
        val qrBankBin: String = "970436",
        val qrBankAccount: String = "",
        val qrAccountOwner: String = "",
        val customQrImagePath: String? = null
    )

    companion object {
        private fun encodeElementStyle(style: ElementTextStyle): String {
            return listOf(
                style.colorArgb?.toString().orEmpty(),
                style.sizeScale.toString(),
                style.weightLevel?.toString().orEmpty(),
                if (style.isItalic) "1" else "0",
                style.fontChoice?.id.orEmpty()
            ).joinToString("|")
        }

        private fun decodeElementStyle(raw: String?): ElementTextStyle {
            if (raw.isNullOrBlank()) return ElementTextStyle()
            val parts = raw.split("|")
            return ElementTextStyle(
                colorArgb = parts.getOrNull(0)?.toLongOrNull(),
                sizeScale = parts.getOrNull(1)?.toFloatOrNull()?.coerceIn(0.70f, 1.65f) ?: 1.0f,
                weightLevel = parts.getOrNull(2)?.toIntOrNull(),
                isItalic = parts.getOrNull(3) == "1",
                fontChoice = parts.getOrNull(4)?.takeIf { it.isNotBlank() }?.let { AppFontChoice.fromId(it) }
            )
        }

        private fun lockscreenFlagFile(context: Context): File =
            File(context.filesDir, "lockscreen_standby_active.flag")

        private fun lockscreenActivityVisibleFile(context: Context): File =
            File(context.filesDir, "lockscreen_activity_visible.flag")

        private fun themeSnapshotFile(context: Context): File =
            File(context.filesDir, "lockscreen_theme_snapshot.txt")

        fun isLockscreenFlagActive(context: Context): Boolean =
            lockscreenFlagFile(context).exists()

        fun setLockscreenFlagSync(context: Context, active: Boolean) {
            val file = lockscreenFlagFile(context)
            if (active) {
                runCatching { file.writeText("1") }
            } else {
                runCatching { if (file.exists()) file.delete() }
            }
        }

        fun setLockscreenActivityVisibleSync(context: Context, visible: Boolean) {
            val file = lockscreenActivityVisibleFile(context)
            if (visible) {
                val payload = "${android.os.Process.myPid()}|${System.currentTimeMillis()}"
                runCatching { file.writeText(payload) }
            } else {
                runCatching { if (file.exists()) file.delete() }
            }
        }

        fun isLockscreenActivityVisible(context: Context): Boolean {
            val file = lockscreenActivityVisibleFile(context)
            if (!file.exists()) return false
            val raw = runCatching { file.readText().trim() }.getOrNull().orEmpty()
            val pid = raw.substringBefore("|").toIntOrNull()
            if (pid == null) {
                // Legacy timestamp-only file: verify at least one non-standby process of this app is alive
                val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? android.app.ActivityManager
                val mainAlive = am?.runningAppProcesses?.any {
                    it.processName == context.packageName
                } ?: true
                if (!mainAlive) {
                    runCatching { file.delete() }
                }
                return mainAlive
            }
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? android.app.ActivityManager
            val runningPids = am?.runningAppProcesses
            if (runningPids != null && runningPids.none { it.pid == pid }) {
                // Owning process was killed (e.g., user swiped app from Recent Apps)
                runCatching { file.delete() }
                return false
            }
            return true
        }

        fun writeThemeSnapshot(context: Context, config: ThemeConfig) {
            runCatching {
                val lines = listOf(
                    config.accentColorArgb.toString(),
                    config.textColorArgb.toString(),
                    config.secondaryTextColorArgb.toString(),
                    config.cardColorArgb.toString(),
                    config.surfaceBackgroundArgb.toString(),
                    (config.clockStyle.colorArgb ?: -1L).toString(),
                    (config.solarNumberStyle.colorArgb ?: config.solarTextStyle.colorArgb ?: -1L).toString(),
                    (config.lunarNumberStyle.colorArgb ?: config.lunarTextStyle.colorArgb ?: -1L).toString(),
                    config.backgroundSource.id,
                    config.builtinWallpaperId,
                    config.customImagePath.orEmpty(),
                    config.backgroundDimAlpha.toString(),
                    config.cardOpacity.toString(),
                    if (config.isDarkPalette) "1" else "0",
                    if (config.showPinnedCard) "1" else "0",
                    if (config.showOwnerInfo) "1" else "0",
                    config.ownerDisplayName.replace("\n", " "),
                    config.ownerSubtitle.replace("\n", " "),
                    if (config.showLockscreenQr) "1" else "0",
                    config.qrSourceMode.id,
                    config.qrBankBin,
                    config.qrBankAccount.replace("\n", " "),
                    config.qrAccountOwner.replace("\n", " "),
                    config.customQrImagePath.orEmpty()
                )
                themeSnapshotFile(context).writeText(lines.joinToString("\n"))
            }
        }

        fun readThemeSnapshot(context: Context): ThemeSnapshot {
            val fallback = ThemePresets.forPreset(AppThemePreset.IMPERIAL_LACQUER)
            val defaultSnapshot = ThemeSnapshot(
                accentArgb = fallback.accentColorArgb,
                textArgb = fallback.textColorArgb,
                secondaryTextArgb = fallback.secondaryTextColorArgb,
                cardArgb = fallback.cardColorArgb,
                backgroundArgb = fallback.surfaceBackgroundArgb,
                backgroundSourceId = fallback.backgroundSource.id,
                builtinWallpaperId = fallback.builtinWallpaperId,
                customImagePath = null,
                backgroundDimAlpha = fallback.backgroundDimAlpha,
                cardOpacity = fallback.cardOpacity,
                isDarkPalette = fallback.isDarkPalette
            )
            return runCatching {
                val file = themeSnapshotFile(context)
                if (!file.exists()) return defaultSnapshot
                val text = file.readText()
                val parts = if (text.contains("\n")) {
                    text.split("\n")
                } else {
                    text.trim().split(",")
                }
                if (parts.size < 5) return defaultSnapshot
                ThemeSnapshot(
                    accentArgb = parts[0].toLong(),
                    textArgb = parts[1].toLong(),
                    secondaryTextArgb = parts[2].toLong(),
                    cardArgb = parts[3].toLong(),
                    backgroundArgb = parts[4].toLong(),
                    clockColorArgb = parts.getOrNull(5)?.toLongOrNull()?.takeIf { it != -1L },
                    solarTextColorArgb = parts.getOrNull(6)?.toLongOrNull()?.takeIf { it != -1L },
                    lunarTextColorArgb = parts.getOrNull(7)?.toLongOrNull()?.takeIf { it != -1L },
                    backgroundSourceId = parts.getOrNull(8)?.takeIf { it.isNotBlank() }
                        ?: fallback.backgroundSource.id,
                    builtinWallpaperId = parts.getOrNull(9)?.takeIf { it.isNotBlank() }
                        ?: fallback.builtinWallpaperId,
                    customImagePath = parts.getOrNull(10)?.takeIf { it.isNotBlank() },
                    backgroundDimAlpha = parts.getOrNull(11)?.toFloatOrNull()?.coerceIn(0f, 0.85f)
                        ?: fallback.backgroundDimAlpha,
                    cardOpacity = parts.getOrNull(12)?.toFloatOrNull()?.coerceIn(0.25f, 1.0f)
                        ?: fallback.cardOpacity,
                    isDarkPalette = parts.getOrNull(13)?.let { it == "1" } ?: fallback.isDarkPalette,
                    showPinnedCard = parts.getOrNull(14)?.let { it == "1" } ?: true,
                    showOwnerInfo = parts.getOrNull(15)?.let { it == "1" } ?: false,
                    ownerDisplayName = parts.getOrNull(16).orEmpty(),
                    ownerSubtitle = parts.getOrNull(17).orEmpty(),
                    showLockscreenQr = parts.getOrNull(18)?.let { it == "1" } ?: false,
                    qrSourceModeId = parts.getOrNull(19)?.takeIf { it.isNotBlank() }
                        ?: QrSourceMode.BANK_VIETQR.id,
                    qrBankBin = parts.getOrNull(20)?.takeIf { it.isNotBlank() } ?: "970436",
                    qrBankAccount = parts.getOrNull(21).orEmpty(),
                    qrAccountOwner = parts.getOrNull(22).orEmpty(),
                    customQrImagePath = parts.getOrNull(23)?.takeIf { it.isNotBlank() }
                )
            }.getOrDefault(defaultSnapshot)
        }
    }
}
