package com.example.calendar

import java.time.LocalDate

data class LunarDate(
    val day: Int,
    val month: Int,
    val year: Int,
    val isLeap: Boolean,
    val monthDaysCount: Int,
    val julianDay: Int
) {
    val isFullMonth: Boolean get() = monthDaysCount >= 30
    val monthTypeLabel: String get() = if (isFullMonth) "Tháng đủ" else "Tháng thiếu"
}

data class AuspiciousHour(
    val chiName: String,
    val timeRangeLabel: String,
    val startHour: Int,
    val endHour: Int,
    val isCurrentHour: Boolean
)

data class TrucInfo(
    val name: String,
    val isGood: Boolean,
    val summary: String,
    val shouldDo: String,
    val shouldAvoid: String
)

data class StarInfo(
    val mansionName: String,
    val mansionElement: String,
    val mansionVerdict: String,
    val goodStars: List<String>,
    val badStars: List<String>
)

data class SolarTermInfo(
    val index: Int,
    val name: String,
    val solarLongitudeDegrees: Double,
    val isTransitionDay: Boolean
)

data class CalendarDayInfo(
    val solarDate: LocalDate,
    val dayOfWeekLabel: String,
    val lunarDate: LunarDate,
    val yearCanChi: String,
    val yearZodiac: String,
    val monthCanChi: String,
    val dayCanChi: String,
    val hourCanChi: String,
    val dayNapAm: String,
    val isHoangDaoDay: Boolean,
    val hoangDaoStarName: String,
    val solarTerm: SolarTermInfo,
    val truc: TrucInfo,
    val starInfo: StarInfo,
    val auspiciousHours: List<AuspiciousHour>,
    val holidays: List<String>
)
