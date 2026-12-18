package com.example

import com.example.calendar.VietnameseLunarCalendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class VietnameseLunarCalendarTest {

    @Test
    fun `tet 2025 at ty conversion is exact`() {
        val solar = LocalDate.of(2025, 1, 29)
        val lunar = VietnameseLunarCalendar.convertSolar2Lunar(solar)
        assertEquals(1, lunar.day)
        assertEquals(1, lunar.month)
        assertEquals(2025, lunar.year)
        assertFalse(lunar.isLeap)

        val info = VietnameseLunarCalendar.getDayInfo(solar, 9)
        assertEquals("Ất Tỵ", info.yearCanChi)
        assertTrue(info.holidays.any { it.contains("Tết Nguyên Đán") })
    }

    @Test
    fun `tet 2026 binh ngo conversion is exact`() {
        val solar = LocalDate.of(2026, 2, 17)
        val lunar = VietnameseLunarCalendar.convertSolar2Lunar(solar)
        assertEquals(1, lunar.day)
        assertEquals(1, lunar.month)
        assertEquals(2026, lunar.year)
        assertFalse(lunar.isLeap)

        val info = VietnameseLunarCalendar.getDayInfo(solar, 8)
        assertEquals("Bính Ngọ", info.yearCanChi)
    }

    @Test
    fun `2025 leap month 6 detection is exact`() {
        // 25/07/2025 is 01/06 Nhuan, 2025 (At Ty) in Vietnamese calendar
        val leapStart = LocalDate.of(2025, 7, 25)
        val lunar = VietnameseLunarCalendar.convertSolar2Lunar(leapStart)
        assertEquals(1, lunar.day)
        assertEquals(6, lunar.month)
        assertEquals(2025, lunar.year)
        assertTrue(lunar.isLeap)
    }

    @Test
    fun `december 17 2026 conversion and solar term`() {
        val date = LocalDate.of(2026, 12, 17)
        val info = VietnameseLunarCalendar.getDayInfo(date, 17)
        assertEquals(9, info.lunarDate.day)
        assertEquals(11, info.lunarDate.month)
        assertEquals(2026, info.lunarDate.year)
        assertEquals("Bính Ngọ", info.yearCanChi)
        assertEquals("Đại Tuyết", info.solarTerm.name)
        assertEquals(6, info.auspiciousHours.size)
        assertTrue(info.starInfo.goodStars.isNotEmpty())
        assertTrue(info.starInfo.badStars.isNotEmpty())
    }

    @Test
    fun `solar lunar roundtrip holds across 1000 days`() {
        val start = LocalDate.of(2024, 1, 1)
        for (offset in 0L until 1000L) {
            val solar = start.plusDays(offset)
            val lunar = VietnameseLunarCalendar.convertSolar2Lunar(solar)
            val back = VietnameseLunarCalendar.convertLunar2Solar(
                lunarDay = lunar.day,
                lunarMonth = lunar.month,
                lunarYear = lunar.year,
                lunarLeap = lunar.isLeap
            )
            assertEquals("Mismatch at $solar ($lunar)", solar, back)
        }
    }
}
