package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import com.example.alarm.ReminderAlarmScheduler
import com.example.calendar.VietnameseLunarCalendar
import com.example.data.local.TaskEntity
import com.example.data.preferences.AppThemePreset
import com.example.ui.theme.ThemePresets
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.performScrollToNode
import com.example.data.preferences.AppFontChoice
import com.example.data.preferences.ElementTextStyle
import com.example.data.preferences.QrSourceMode
import com.example.data.preferences.ThemePreferencesRepository
import com.example.util.VietQrGenerator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `app name and theme presets are configured`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Lịch Vạn Niên", context.getString(R.string.app_name))
        assertEquals(5, AppThemePreset.entries.size)
        val presets = AppThemePreset.entries.map { ThemePresets.forPreset(it) }
        assertEquals(5, presets.map { it.accentColorArgb }.distinct().size)
    }

    @Test
    fun `reminder trigger time subtracts remindBeforeMinutes in Vietnam timezone`() {
        val date = LocalDate.of(2026, 12, 20)
        val task = TaskEntity(
            id = 42L,
            title = "Test reminder",
            dateEpochDay = date.toEpochDay(),
            hour = 10,
            minute = 30,
            remindBeforeMinutes = 15
        )
        val expected = ZonedDateTime.of(
            date,
            LocalTime.of(10, 15),
            VietnameseLunarCalendar.VIETNAM_ZONE
        ).toInstant().toEpochMilli()
        assertEquals(expected, ReminderAlarmScheduler.computeTriggerTimeMillis(task))
    }

    @Test
    fun `home screen renders real time clock and hero lunar card`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("realtime_clock_text").assertIsDisplayed()
        composeRule.onNodeWithTag("hero_date_card").assertIsDisplayed()
        assertTrue(true)
    }

    @Test
    fun `lockscreen standby flag starts and stops cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        com.example.lockscreen.LockScreenService.start(context)
        assertTrue(ThemePreferencesRepository.isLockscreenFlagActive(context))
        ThemePreferencesRepository.setLockscreenActivityVisibleSync(context, true)
        assertTrue(ThemePreferencesRepository.isLockscreenActivityVisible(context))
        ThemePreferencesRepository.setLockscreenActivityVisibleSync(context, false)
        assertTrue(!ThemePreferencesRepository.isLockscreenActivityVisible(context))
        val preset = ThemePresets.forPreset(AppThemePreset.JADE_PAVILION)
        ThemePreferencesRepository.writeThemeSnapshot(context, preset)
        val snapshot = ThemePreferencesRepository.readThemeSnapshot(context)
        assertEquals(preset.accentColorArgb, snapshot.accentArgb)
        com.example.lockscreen.LockScreenService.stop(context)
        assertTrue(!ThemePreferencesRepository.isLockscreenFlagActive(context))
    }

    @Test
    fun `per element date styles persist via repository and theme snapshot`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = ThemePreferencesRepository(context)
        val customConfig = ThemePresets.forPreset(AppThemePreset.DAWN_LOTUS).copy(
            solarNumberStyle = ElementTextStyle(
                colorArgb = 0xFF1565C0L,
                sizeScale = 1.25f,
                weightLevel = 3,
                isItalic = false,
                fontChoice = AppFontChoice.BOOKERLAM
            ),
            lunarNumberStyle = ElementTextStyle(
                colorArgb = 0xFFC62828L,
                sizeScale = 1.15f,
                weightLevel = 4,
                isItalic = true,
                fontChoice = AppFontChoice.BOOKERLY
            ),
            clockStyle = ElementTextStyle(
                colorArgb = 0xFF2E7D32L,
                sizeScale = 1.10f,
                weightLevel = 2,
                isItalic = false
            )
        )
        repo.saveThemeConfig(customConfig)

        val loaded = repo.themeConfigFlow.first()
        assertEquals(0xFF1565C0L, loaded.solarNumberStyle.colorArgb)
        assertEquals(1.25f, loaded.solarNumberStyle.sizeScale, 0.01f)
        assertEquals(3, loaded.solarNumberStyle.weightLevel)
        assertEquals(AppFontChoice.BOOKERLAM, loaded.solarNumberStyle.fontChoice)

        assertEquals(0xFFC62828L, loaded.lunarNumberStyle.colorArgb)
        assertEquals(1.15f, loaded.lunarNumberStyle.sizeScale, 0.01f)
        assertEquals(4, loaded.lunarNumberStyle.weightLevel)
        assertTrue(loaded.lunarNumberStyle.isItalic)
        assertEquals(AppFontChoice.BOOKERLY, loaded.lunarNumberStyle.fontChoice)

        val snapshot = ThemePreferencesRepository.readThemeSnapshot(context)
        assertEquals(0xFF2E7D32L, snapshot.clockColorArgb)
        assertEquals(0xFF1565C0L, snapshot.solarTextColorArgb)
        assertEquals(0xFFC62828L, snapshot.lunarTextColorArgb)

        val galleryConfig = customConfig.copy(
            backgroundSource = com.example.data.preferences.BackgroundSource.CUSTOM_GALLERY,
            customImagePath = "/tmp/test,wallpaper.jpg",
            backgroundDimAlpha = 0.42f,
            cardOpacity = 0.77f
        )
        ThemePreferencesRepository.writeThemeSnapshot(context, galleryConfig)
        val gallerySnap = ThemePreferencesRepository.readThemeSnapshot(context)
        assertEquals(com.example.data.preferences.BackgroundSource.CUSTOM_GALLERY.id, gallerySnap.backgroundSourceId)
        assertEquals("/tmp/test,wallpaper.jpg", gallerySnap.customImagePath)
        assertEquals(0.42f, gallerySnap.backgroundDimAlpha, 0.01f)
        assertEquals(0.77f, gallerySnap.cardOpacity, 0.01f)
    }

    @Test
    fun `stale lockscreen visibility flag from dead pid is cleared automatically`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val flagFile = java.io.File(context.filesDir, "lockscreen_activity_visible.flag")
        flagFile.writeText("99999999|12345")
        assertTrue(!ThemePreferencesRepository.isLockscreenActivityVisible(context))
        assertTrue(!flagFile.exists())
    }

    @Test
    fun `tapping preview element on theme customizer opens inspector controls`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("quick_theme_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("preview_target_lunar_number").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("element_style_inspector").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Đang chỉnh: Số Âm lịch").assertIsDisplayed()
        composeRule.onNodeWithTag("reset_selected_element_style").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `vietqr payload follows EMVCo NAPAS format and generates QR bitmap`() {
        val payload = VietQrGenerator.buildVietQrPayload("970436", "0123456789")
        assertTrue(payload.startsWith("000201010211"))
        assertTrue(payload.contains("A000000727"))
        assertTrue(payload.contains("QRIBFTTA"))
        assertTrue(payload.contains("970436"))
        assertTrue(payload.contains("0123456789"))
        assertTrue(payload.contains("5303704"))
        assertTrue(payload.contains("5802VN"))
        val crcSuffix = payload.takeLast(8)
        assertTrue(crcSuffix.startsWith("6304"))
        assertTrue(crcSuffix.substring(4).all { it in '0'..'9' || it in 'A'..'F' })

        val bitmap = VietQrGenerator.generateQrBitmap(payload, sizePx = 240)
        assertNotNull(bitmap)
        assertEquals(240, bitmap?.width)
        assertEquals(240, bitmap?.height)
    }

    @Test
    fun `owner info, pinned card, and QR config persist across repository and snapshot`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = ThemePreferencesRepository(context)
        val config = ThemePresets.forPreset(AppThemePreset.INK_WASH_NIGHT).copy(
            showPinnedCard = false,
            showOwnerInfo = true,
            ownerDisplayName = "Nguyễn Minh Anh",
            ownerSubtitle = "0909 123 456",
            showLockscreenQr = true,
            qrSourceMode = QrSourceMode.BANK_VIETQR,
            qrBankBin = "970422",
            qrBankAccount = "88889999",
            qrAccountOwner = "NGUYEN MINH ANH"
        )
        repo.saveThemeConfig(config)

        val loaded = repo.themeConfigFlow.first()
        assertFalse(loaded.showPinnedCard)
        assertTrue(loaded.showOwnerInfo)
        assertEquals("Nguyễn Minh Anh", loaded.ownerDisplayName)
        assertEquals("0909 123 456", loaded.ownerSubtitle)
        assertTrue(loaded.showLockscreenQr)
        assertEquals(QrSourceMode.BANK_VIETQR, loaded.qrSourceMode)
        assertEquals("970422", loaded.qrBankBin)
        assertEquals("88889999", loaded.qrBankAccount)
        assertEquals("NGUYEN MINH ANH", loaded.qrAccountOwner)

        val snap = ThemePreferencesRepository.readThemeSnapshot(context)
        assertFalse(snap.showPinnedCard)
        assertTrue(snap.showOwnerInfo)
        assertEquals("Nguyễn Minh Anh", snap.ownerDisplayName)
        assertEquals("0909 123 456", snap.ownerSubtitle)
        assertTrue(snap.showLockscreenQr)
        assertEquals("970422", snap.qrBankBin)
        assertEquals("88889999", snap.qrBankAccount)
        assertEquals("NGUYEN MINH ANH", snap.qrAccountOwner)

        repo.saveThemeConfig(ThemePresets.forPreset(AppThemePreset.IMPERIAL_LACQUER))
    }

    @Test
    fun `owner info and QR controls expand in theme customizer`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("quick_theme_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("theme_customizer_list")
            .performScrollToKey("owner_info_and_qr")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("owner_info_switch").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("owner_name_input").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("lockscreen_qr_switch").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("qr_bank_account_input").performScrollTo().assertIsDisplayed()
    }
}
