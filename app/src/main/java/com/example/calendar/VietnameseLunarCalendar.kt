package com.example.calendar

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

/**
 * Vietnamese Lunar-Solar Calendar Engine based on Ho Ngoc Duc's astronomical algorithm
 * (Jean Meeus astronomical formulas) fixed to Vietnam Standard Time (Asia/Ho_Chi_Minh, UTC+7).
 */
object VietnameseLunarCalendar {

    val VIETNAM_ZONE: ZoneId = ZoneId.of("Asia/Ho_Chi_Minh")
    private const val TIMEZONE_OFFSET_HOURS = 7.0

    val THIEN_CAN = listOf(
        "Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý"
    )

    val DIA_CHI = listOf(
        "Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi"
    )

    private val CON_GIAP = listOf(
        "Chuột", "Trâu", "Hổ", "Mèo", "Rồng", "Rắn", "Ngựa", "Dê", "Khỉ", "Gà", "Chó", "Lợn"
    )

    private val HOUR_RANGES = listOf(
        Triple("23:00 - 01:00", 23, 1),
        Triple("01:00 - 03:00", 1, 3),
        Triple("03:00 - 05:00", 3, 5),
        Triple("05:00 - 07:00", 5, 7),
        Triple("07:00 - 09:00", 7, 9),
        Triple("09:00 - 11:00", 9, 11),
        Triple("11:00 - 13:00", 11, 13),
        Triple("13:00 - 15:00", 13, 15),
        Triple("15:00 - 17:00", 15, 17),
        Triple("17:00 - 19:00", 17, 19),
        Triple("19:00 - 21:00", 19, 21),
        Triple("21:00 - 23:00", 21, 23)
    )

    // 24 Solar Terms ordered every 15 degrees starting at 0 deg (Xuân Phân)
    private val SOLAR_TERMS_24 = listOf(
        "Xuân Phân", "Thanh Minh", "Cốc Vũ", "Lập Hạ", "Tiểu Mãn", "Mang Chủng",
        "Hạ Chí", "Tiểu Thử", "Đại Thử", "Lập Thu", "Xử Thử", "Bạch Lộ",
        "Thu Phân", "Hàn Lộ", "Sương Giáng", "Lập Đông", "Tiểu Tuyết", "Đại Tuyết",
        "Đông Chí", "Tiểu Hàn", "Đại Hàn", "Lập Xuân", "Vũ Thủy", "Kinh Trập"
    )

    private val NAP_AM_30 = listOf(
        "Hải Trung Kim", "Lư Trung Hỏa", "Đại Lâm Mộc", "Lộ Bàng Thổ", "Kiếm Phong Kim",
        "Sơn Đầu Hỏa", "Giản Hạ Thủy", "Thành Đầu Thổ", "Bạch Lạp Kim", "Dương Liễu Mộc",
        "Tuyền Trung Thủy", "Ốc Thượng Thổ", "Tích Lịch Hỏa", "Tùng Bách Mộc", "Trường Lưu Thủy",
        "Sa Trung Kim", "Sơn Hạ Hỏa", "Bình Địa Mộc", "Bích Thượng Thổ", "Kim Bạch Kim",
        "Phú Đăng Hỏa", "Thiên Hà Thủy", "Đại Trạch Thổ", "Thoa Xuyến Kim", "Tang Đố Mộc",
        "Đại Khê Thủy", "Sa Trung Thổ", "Thiên Thượng Hỏa", "Thạch Lựu Mộc", "Đại Hải Thủy"
    )

    // 12 Truc (Kien, Tru, Man, Binh, Dinh, Chap, Pha, Nguy, Thanh, Thu, Khai, Be)
    private val TRUC_LIST = listOf(
        TrucInfo(
            name = "Kiến",
            isGood = true,
            summary = "Khởi đầu thuận lợi, vượng cho việc xuất hành và khai mở.",
            shouldDo = "Xuất hành, nhậm chức, cầu tài, giao dịch",
            shouldAvoid = "Động thổ, đào giếng, lợp nhà"
        ),
        TrucInfo(
            name = "Trừ",
            isGood = true,
            summary = "Giải trừ xui rủi, thích hợp dọn dẹp, chữa bệnh, thanh lọc.",
            shouldDo = "Tế tự, cầu phúc, chữa bệnh, dọn dẹp",
            shouldAvoid = "Ký kết lớn, cho vay, xuất tiền"
        ),
        TrucInfo(
            name = "Mãn",
            isGood = true,
            summary = "Đầy đủ viên mãn, tốt cho cầu tài, khai trương, hỷ sự.",
            shouldDo = "Khai trương, cầu tài, sửa kho, giao dịch",
            shouldAvoid = "Kiện tụng, nhậm chức"
        ),
        TrucInfo(
            name = "Bình",
            isGood = true,
            summary = "Bình hòa ổn định, thuận tiện tu sửa, giao thiệp thường nhật.",
            shouldDo = "Tu sửa, lát đường, làm việc thiện",
            shouldAvoid = "Động thổ lớn, kiện tụng"
        ),
        TrucInfo(
            name = "Định",
            isGood = true,
            summary = "Ổn định bền vững, cát lợi cho ký kết, an cư, cưới hỏi.",
            shouldDo = "Cưới hỏi, ký hợp đồng, nhập học, giao dịch",
            shouldAvoid = "Kiện tụng, xuất hành đi xa gấp"
        ),
        TrucInfo(
            name = "Chấp",
            isGood = true,
            summary = "Giữ gìn bền chặt, phù hợp xây dựng nền móng và thu hoạch.",
            shouldDo = "Xây cất, lập giao ước, gieo trồng",
            shouldAvoid = "Chuyển chỗ ở, khai trương mới"
        ),
        TrucInfo(
            name = "Phá",
            isGood = false,
            summary = "Ngày xung phá, chỉ hợp việc tháo dỡ cũ kỹ hoặc chữa trị.",
            shouldDo = "Phá dỡ công trình cũ, chữa bệnh",
            shouldAvoid = "Cưới hỏi, khai trương, ký kết, xuất hành"
        ),
        TrucInfo(
            name = "Nguy",
            isGood = false,
            summary = "Tiềm ẩn bất ổn, nên cẩn trọng trong đi lại và quyết định lớn.",
            shouldDo = "Cúng bái, cầu an, hoàn thiện việc nhỏ",
            shouldAvoid = "Leo cao, đi sông nước, đầu tư mạo hiểm"
        ),
        TrucInfo(
            name = "Thành",
            isGood = true,
            summary = "Đại cát thành tựu, trăm sự hanh thông, vượng tài lộc.",
            shouldDo = "Khai trương, cưới hỏi, nhập trạch, ký kết",
            shouldAvoid = "Tranh chấp, kiện tụng"
        ),
        TrucInfo(
            name = "Thu",
            isGood = true,
            summary = "Thu hoạch gặt hái, tốt cho thu tiền, cất trữ, hoàn thành việc.",
            shouldDo = "Thu nợ, nhập kho, tổng kết công việc",
            shouldAvoid = "Khởi sự việc lớn mới, an táng"
        ),
        TrucInfo(
            name = "Khai",
            isGood = true,
            summary = "Mở mang thông suốt, rất tốt để khởi công, học hành, gặp gỡ.",
            shouldDo = "Khai trương, xuất hành, cầu tài, học tập",
            shouldAvoid = "An táng, động thổ nơi kiêng kỵ"
        ),
        TrucInfo(
            name = "Bế",
            isGood = false,
            summary = "Khí bế tắc, thích hợp nghỉ ngơi, thu vén nội bộ, tránh mở mới.",
            shouldDo = "Đắp đê, sửa tường, cất giữ, tĩnh dưỡng",
            shouldAvoid = "Khai trương, cưới hỏi, xuất hành xa"
        )
    )

    // 12 Thanh Long Hoang Dao cycle per day
    private val HOANG_DAO_STARS = listOf(
        "Thanh Long" to true,
        "Minh Đường" to true,
        "Thiên Hình" to false,
        "Chu Tước" to false,
        "Kim Quỹ" to true,
        "Bảo Quang" to true,
        "Bạch Hổ" to false,
        "Ngọc Đường" to true,
        "Thiên Lao" to false,
        "Nguyên Vũ" to false,
        "Tư Mệnh" to true,
        "Câu Trần" to false
    )

    // Starting Chi index of Thanh Long for lunar months 1..12
    private val THANH_LONG_START_CHI = mapOf(
        1 to 0, 7 to 0,   // Tháng 1, 7 khởi Tý
        2 to 2, 8 to 2,   // Tháng 2, 8 khởi Dần
        3 to 4, 9 to 4,   // Tháng 3, 9 khởi Thìn
        4 to 6, 10 to 6,  // Tháng 4, 10 khởi Ngọ
        5 to 8, 11 to 8,  // Tháng 5, 11 khởi Thân
        6 to 10, 12 to 10 // Tháng 6, 12 khởi Tuất
    )

    // 28 Lunar Mansions (Nhị Thập Bát Tú)
    private data class MansionMeta(val name: String, val element: String, val isGood: Boolean)

    private val MANSIONS_28 = listOf(
        MansionMeta("Giác (Mộc Giao)", "Mộc", true),
        MansionMeta("Cang (Kim Long)", "Kim", false),
        MansionMeta("Đê (Thổ Lạc)", "Thổ", false),
        MansionMeta("Phòng (Nhật Thố)", "Nhật", true),
        MansionMeta("Tâm (Nguyệt Hồ)", "Nguyệt", false),
        MansionMeta("Vĩ (Hỏa Hổ)", "Hỏa", true),
        MansionMeta("Cơ (Thủy Báo)", "Thủy", true),
        MansionMeta("Đẩu (Mộc Giải)", "Mộc", true),
        MansionMeta("Ngưu (Kim Ngưu)", "Kim", false),
        MansionMeta("Nữ (Thổ Bức)", "Thổ", false),
        MansionMeta("Hư (Nhật Thử)", "Nhật", false),
        MansionMeta("Nguy (Nguyệt Yến)", "Nguyệt", false),
        MansionMeta("Thất (Hỏa Trư)", "Hỏa", true),
        MansionMeta("Bích (Thủy Du)", "Thủy", true),
        MansionMeta("Khuê (Mộc Lang)", "Mộc", false),
        MansionMeta("Lâu (Kim Cẩu)", "Kim", true),
        MansionMeta("Vị (Thổ Trĩ)", "Thổ", true),
        MansionMeta("Mão (Nhật Kê)", "Nhật", false),
        MansionMeta("Tất (Nguyệt Ô)", "Nguyệt", true),
        MansionMeta("Chủy (Hỏa Hầu)", "Hỏa", false),
        MansionMeta("Sâm (Thủy Viên)", "Thủy", true),
        MansionMeta("Tỉnh (Mộc Hãn)", "Mộc", true),
        MansionMeta("Quỷ (Kim Dương)", "Kim", false),
        MansionMeta("Liễu (Thổ Chương)", "Thổ", false),
        MansionMeta("Tinh (Nhật Mã)", "Nhật", false),
        MansionMeta("Trương (Nguyệt Lộc)", "Nguyệt", true),
        MansionMeta("Dực (Hỏa Xà)", "Hỏa", false),
        MansionMeta("Chẩn (Thủy Dẫn)", "Thủy", true)
    )

    fun jdFromDate(dd: Int, mm: Int, yy: Int): Int {
        val a = (14 - mm) / 12
        val y = yy + 4800 - a
        val m = mm + 12 * a - 3
        var jd = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
        if (jd < 2299161) {
            jd = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - 32083
        }
        return jd
    }

    fun jdToDate(jd: Int): Triple<Int, Int, Int> {
        val a: Int
        val b: Int
        val c: Int
        if (jd > 2299160) {
            a = jd + 32044
            b = (4 * a + 3) / 146097
            c = a - (b * 146097) / 4
        } else {
            b = 0
            c = jd + 32082
        }
        val d = (4 * c + 3) / 1461
        val e = c - (1461 * d) / 4
        val m = (5 * e + 2) / 153
        val day = e - (153 * m + 2) / 5 + 1
        val month = m + 3 - 12 * (m / 10)
        val year = b * 100 + d - 4800 + m / 10
        return Triple(day, month, year)
    }

    fun getNewMoonDay(k: Int, timeZone: Double = TIMEZONE_OFFSET_HOURS): Int {
        val t = k / 1236.85
        val t2 = t * t
        val t3 = t2 * t
        val dr = PI / 180.0
        var jd1 = 2415020.75933 + 29.53058868 * k + 0.0001178 * t2 - 0.000000155 * t3
        jd1 += 0.00033 * sin((166.56 + 132.87 * t - 0.009173 * t2) * dr)
        val m = 359.2242 + 29.10535608 * k - 0.0000333 * t2 - 0.00000347 * t3
        val mpr = 306.0253 + 385.81691806 * k + 0.0107306 * t2 + 0.00001236 * t3
        val f = 21.2964 + 390.67050646 * k - 0.0016528 * t2 - 0.00000239 * t3
        var c1 = (0.1734 - 0.000393 * t) * sin(m * dr) + 0.0021 * sin(2 * dr * m)
        c1 -= 0.4068 * sin(mpr * dr) + 0.0161 * sin(dr * 2 * mpr)
        c1 -= 0.0004 * sin(dr * 3 * mpr)
        c1 += 0.0104 * sin(dr * 2 * f) - 0.0051 * sin(dr * (m + mpr))
        c1 -= 0.0074 * sin(dr * (m - mpr)) + 0.0004 * sin(dr * (2 * f + m))
        c1 -= 0.0004 * sin(dr * (2 * f - m)) - 0.0006 * sin(dr * (2 * f + mpr))
        c1 += 0.0010 * sin(dr * (2 * f - mpr)) + 0.0005 * sin(dr * (2 * mpr + m))
        val deltaT = if (t < -11) {
            0.001 + 0.000839 * t + 0.0002261 * t2 - 0.00000845 * t3 - 0.000000081 * t * t3
        } else {
            -0.000278 + 0.000265 * t + 0.000262 * t2
        }
        val jdNew = jd1 + c1 - deltaT
        return floor(jdNew + 0.5 + timeZone / 24.0).toInt()
    }

    fun getSunLongitudeDegrees(jdn: Double, timeZone: Double = TIMEZONE_OFFSET_HOURS): Double {
        val t = (jdn - 2451545.5 - timeZone / 24.0) / 36525.0
        val t2 = t * t
        val dr = PI / 180.0
        val m = 357.52910 + 35999.05030 * t - 0.0001559 * t2 - 0.00000048 * t * t2
        val l0 = 280.46645 + 36000.76983 * t + 0.0003032 * t2
        var dl = (1.914600 - 0.004817 * t - 0.000014 * t2) * sin(dr * m)
        dl += (0.019993 - 0.000101 * t) * sin(dr * 2 * m) + 0.000290 * sin(dr * 3 * m)
        var l = (l0 + dl) * dr
        l -= 2 * PI * floor(l / (2 * PI))
        return l * 180.0 / PI
    }

    fun getSunLongitudeSegment(jdn: Int, timeZone: Double = TIMEZONE_OFFSET_HOURS): Int {
        val deg = getSunLongitudeDegrees(jdn.toDouble(), timeZone)
        return floor(deg / 30.0).toInt()
    }

    fun getLunarMonth11(yy: Int, timeZone: Double = TIMEZONE_OFFSET_HOURS): Int {
        val off = jdFromDate(31, 12, yy) - 2415021
        val k = floor(off / 29.530588853).toInt()
        var nm = getNewMoonDay(k, timeZone)
        val sunLong = getSunLongitudeSegment(nm, timeZone)
        if (sunLong >= 9) {
            nm = getNewMoonDay(k - 1, timeZone)
        }
        return nm
    }

    fun getLeapMonthOffset(a11: Int, timeZone: Double = TIMEZONE_OFFSET_HOURS): Int {
        val k = floor((a11 - 2415021.076998695) / 29.530588853 + 0.5).toInt()
        var last: Int
        var i = 1
        var arc = getSunLongitudeSegment(getNewMoonDay(k + i, timeZone), timeZone)
        do {
            last = arc
            i++
            arc = getSunLongitudeSegment(getNewMoonDay(k + i, timeZone), timeZone)
        } while (arc != last && i < 14)
        return i - 1
    }

    fun convertSolar2Lunar(date: LocalDate): LunarDate {
        return convertSolar2Lunar(date.dayOfMonth, date.monthValue, date.year)
    }

    fun convertSolar2Lunar(dd: Int, mm: Int, yy: Int): LunarDate {
        val dayNumber = jdFromDate(dd, mm, yy)
        val k = floor((dayNumber - 2415021.076998695) / 29.530588853).toInt()
        var monthStart = getNewMoonDay(k + 1, TIMEZONE_OFFSET_HOURS)
        val nextMonthStart: Int
        if (monthStart > dayNumber) {
            nextMonthStart = monthStart
            monthStart = getNewMoonDay(k, TIMEZONE_OFFSET_HOURS)
        } else {
            nextMonthStart = getNewMoonDay(k + 2, TIMEZONE_OFFSET_HOURS)
        }
        val monthDaysCount = nextMonthStart - monthStart

        var a11 = getLunarMonth11(yy, TIMEZONE_OFFSET_HOURS)
        var b11 = a11
        var lunarYear: Int
        if (a11 >= monthStart) {
            lunarYear = yy
            a11 = getLunarMonth11(yy - 1, TIMEZONE_OFFSET_HOURS)
        } else {
            lunarYear = yy + 1
            b11 = getLunarMonth11(yy + 1, TIMEZONE_OFFSET_HOURS)
        }
        val lunarDay = dayNumber - monthStart + 1
        val diff = floor((monthStart - a11) / 29.0).toInt()
        var lunarLeap = false
        var lunarMonth = diff + 11
        if (b11 - a11 > 365) {
            val leapMonthDiff = getLeapMonthOffset(a11, TIMEZONE_OFFSET_HOURS)
            if (diff >= leapMonthDiff) {
                lunarMonth = diff + 10
                if (diff == leapMonthDiff) {
                    lunarLeap = true
                }
            }
        }
        if (lunarMonth > 12) {
            lunarMonth -= 12
        }
        if (lunarMonth >= 11 && diff < 4) {
            lunarYear -= 1
        }
        return LunarDate(
            day = lunarDay,
            month = lunarMonth,
            year = lunarYear,
            isLeap = lunarLeap,
            monthDaysCount = monthDaysCount,
            julianDay = dayNumber
        )
    }

    fun convertLunar2Solar(
        lunarDay: Int,
        lunarMonth: Int,
        lunarYear: Int,
        lunarLeap: Boolean
    ): LocalDate {
        val a11: Int
        val b11: Int
        if (lunarMonth < 11) {
            a11 = getLunarMonth11(lunarYear - 1, TIMEZONE_OFFSET_HOURS)
            b11 = getLunarMonth11(lunarYear, TIMEZONE_OFFSET_HOURS)
        } else {
            a11 = getLunarMonth11(lunarYear, TIMEZONE_OFFSET_HOURS)
            b11 = getLunarMonth11(lunarYear + 1, TIMEZONE_OFFSET_HOURS)
        }
        val k = floor(0.5 + (a11 - 2415021.076998695) / 29.530588853).toInt()
        var off = lunarMonth - 11
        if (off < 0) {
            off += 12
        }
        if (b11 - a11 > 365) {
            val leapOff = getLeapMonthOffset(a11, TIMEZONE_OFFSET_HOURS)
            var leapMonth = leapOff - 2
            if (leapMonth < 0) {
                leapMonth += 12
            }
            if (lunarLeap && lunarMonth != leapMonth) {
                return LocalDate.of(lunarYear, 1, 1)
            } else if (lunarLeap || off >= leapOff) {
                off += 1
            }
        }
        val monthStart = getNewMoonDay(k + off, TIMEZONE_OFFSET_HOURS)
        val (d, m, y) = jdToDate(monthStart + lunarDay - 1)
        return LocalDate.of(y, m, d)
    }

    fun getDayInfo(
        date: LocalDate,
        currentHour24: Int = ZonedDateTime.now(VIETNAM_ZONE).hour
    ): CalendarDayInfo {
        val lunar = convertSolar2Lunar(date)
        val jd = lunar.julianDay

        val yearCanIdx = ((lunar.year + 6) % 10 + 10) % 10
        val yearChiIdx = ((lunar.year + 8) % 12 + 12) % 12
        val yearCanChi = "${THIEN_CAN[yearCanIdx]} ${DIA_CHI[yearChiIdx]}"
        val yearZodiac = CON_GIAP[yearChiIdx]

        val monthCanIdx = ((lunar.year * 12 + lunar.month + 3) % 10 + 10) % 10
        val monthChiIdx = ((lunar.month + 1) % 12 + 12) % 12
        val monthCanChi = "${THIEN_CAN[monthCanIdx]} ${DIA_CHI[monthChiIdx]}"

        val dayCanIdx = ((jd + 9) % 10 + 10) % 10
        val dayChiIdx = ((jd + 1) % 12 + 12) % 12
        val dayCanChi = "${THIEN_CAN[dayCanIdx]} ${DIA_CHI[dayChiIdx]}"

        val sexagenaryIdx = ((jd + 49) % 60 + 60) % 60
        val dayNapAm = NAP_AM_30[sexagenaryIdx / 2]

        val hourChiIdx = ((currentHour24 + 1) / 2) % 12
        val tyCanIdx = (dayCanIdx % 5) * 2
        val hourCanIdx = (tyCanIdx + hourChiIdx) % 10
        val hourCanChi = "${THIEN_CAN[hourCanIdx]} ${DIA_CHI[hourChiIdx]}"

        val solarTerm = computeSolarTerm(jd)
        val truc = computeTruc(jd, dayChiIdx)
        val (hoangDaoStarName, isHoangDaoDay) = computeHoangDaoDay(lunar.month, dayChiIdx)
        val auspiciousHours = computeAuspiciousHours(dayChiIdx, hourChiIdx)
        val starInfo = computeStarInfo(jd, lunar, dayCanIdx, dayChiIdx)
        val holidays = computeHolidays(date, lunar)

        return CalendarDayInfo(
            solarDate = date,
            dayOfWeekLabel = dayOfWeekVietnamese(date.dayOfWeek),
            lunarDate = lunar,
            yearCanChi = yearCanChi,
            yearZodiac = yearZodiac,
            monthCanChi = monthCanChi,
            dayCanChi = dayCanChi,
            hourCanChi = hourCanChi,
            dayNapAm = dayNapAm,
            isHoangDaoDay = isHoangDaoDay,
            hoangDaoStarName = hoangDaoStarName,
            solarTerm = solarTerm,
            truc = truc,
            starInfo = starInfo,
            auspiciousHours = auspiciousHours,
            holidays = holidays
        )
    }

    private fun computeSolarTerm(jd: Int): SolarTermInfo {
        val degToday = getSunLongitudeDegrees(jd + 0.5, TIMEZONE_OFFSET_HOURS)
        val degPrev = getSunLongitudeDegrees(jd - 0.5, TIMEZONE_OFFSET_HOURS)
        val idxToday = floor(degToday / 15.0).toInt().coerceIn(0, 23)
        val idxPrev = floor(degPrev / 15.0).toInt().coerceIn(0, 23)
        return SolarTermInfo(
            index = idxToday,
            name = SOLAR_TERMS_24[idxToday],
            solarLongitudeDegrees = degToday,
            isTransitionDay = idxToday != idxPrev
        )
    }

    private fun computeTruc(jd: Int, dayChiIdx: Int): TrucInfo {
        // Solar month branch determined by 12 Jie (Tiết) terms (every 30 deg from 315 deg Lập Xuân = Dần(2))
        val degMidday = getSunLongitudeDegrees(jd + 0.5, TIMEZONE_OFFSET_HOURS)
        val jieIndex = floor(((degMidday - 315.0 + 360.0) % 360.0) / 30.0).toInt()
        val solarMonthChiIdx = (jieIndex + 2) % 12
        val trucIndex = (dayChiIdx - solarMonthChiIdx + 12) % 12
        return TRUC_LIST[trucIndex]
    }

    private fun computeHoangDaoDay(lunarMonth: Int, dayChiIdx: Int): Pair<String, Boolean> {
        val startChi = THANH_LONG_START_CHI[lunarMonth] ?: 0
        val offset = (dayChiIdx - startChi + 12) % 12
        return HOANG_DAO_STARS[offset]
    }

    private fun computeAuspiciousHours(dayChiIdx: Int, currentHourChiIdx: Int): List<AuspiciousHour> {
        val goodIndices = when (dayChiIdx) {
            0, 6 -> listOf(0, 1, 3, 6, 8, 9)       // Tý, Ngọ
            1, 7 -> listOf(2, 3, 5, 8, 10, 11)     // Sửu, Mùi
            2, 8 -> listOf(0, 1, 4, 5, 7, 10)      // Dần, Thân
            3, 9 -> listOf(0, 2, 3, 6, 7, 9)       // Mão, Dậu
            4, 10 -> listOf(2, 4, 5, 8, 9, 11)     // Thìn, Tuất
            else -> listOf(1, 4, 6, 7, 10, 11)     // Tỵ, Hợi
        }
        return goodIndices.map { chiIdx ->
            val (rangeLabel, startH, endH) = HOUR_RANGES[chiIdx]
            AuspiciousHour(
                chiName = DIA_CHI[chiIdx],
                timeRangeLabel = rangeLabel,
                startHour = startH,
                endHour = endH,
                isCurrentHour = chiIdx == currentHourChiIdx
            )
        }
    }

    private fun computeStarInfo(
        jd: Int,
        lunar: LunarDate,
        dayCanIdx: Int,
        dayChiIdx: Int
    ): StarInfo {
        // Anchor: 2025-01-01 (JD 2460677) is Sao Trương (index 25) -> verified cycle mod 28
        val mansionIdx = (((jd - 2460677 + 25) % 28) + 28) % 28
        val mansion = MANSIONS_28[mansionIdx]

        val goodStars = mutableListOf<String>()
        val badStars = mutableListOf<String>()

        // Thiên Đức & Nguyệt Đức
        val thienDucCan = listOf(3, 8, 8, 7, 0, 1, 9, 6, 2, 1, 5, 4) // Can/Chi representative per month
        if (dayCanIdx == thienDucCan[(lunar.month - 1) % 12]) goodStars.add("Thiên Đức")
        val nguyetDucCan = listOf(2, 0, 8, 6, 2, 0, 8, 6, 2, 0, 8, 6)
        if (dayCanIdx == nguyetDucCan[(lunar.month - 1) % 12]) goodStars.add("Nguyệt Đức")

        // Thiên Hỷ
        val thienHyChi = (lunar.month + 7) % 12
        if (dayChiIdx == thienHyChi) goodStars.add("Thiên Hỷ")

        // Sinh Khí
        val sinhKhiChi = (lunar.month + 11) % 12
        if (dayChiIdx == sinhKhiChi) goodStars.add("Sinh Khí")

        // Thiên Ân (according to day Can-Chi group)
        if (dayCanIdx in listOf(0, 1, 3, 5, 7)) goodStars.add("Thiên Ân")

        // Tam Hợp / Lục Hợp with Lunar Month Chi
        val monthChi = (lunar.month + 1) % 12
        if ((dayChiIdx - monthChi + 12) % 4 == 0 && dayChiIdx != monthChi) goodStars.add("Tam Hợp")
        if ((dayChiIdx + monthChi) % 12 == 1) goodStars.add("Lục Hợp")

        // Tướng Nhật / Dịch Mã
        val dichMaChi = when (monthChi % 4) {
            2 -> 8  // Dần Ngọ Tuất -> Thân
            0 -> 2  // Thân Tý Thìn -> Dần
            3 -> 5  // Hợi Mão Mùi -> Tỵ
            else -> 11 // Tỵ Dậu Sửu -> Hợi
        }
        if (dayChiIdx == dichMaChi) goodStars.add("Dịch Mã")

        if (goodStars.isEmpty()) {
            goodStars.add(if (mansion.isGood) "Phúc Sinh" else "Mẫn Đức")
        }

        // Bad Stars (Ngọc Hạp Thông Thư)
        if (lunar.day in listOf(5, 14, 23)) badStars.add("Nguyệt Kỵ")
        if (lunar.day in listOf(3, 7, 13, 18, 22, 27)) badStars.add("Tam Nương")

        val thuTuChi = listOf(10, 4, 11, 5, 0, 6, 1, 7, 2, 8, 3, 9)
        if (dayChiIdx == thuTuChi[(lunar.month - 1) % 12]) badStars.add("Thụ Tử")

        val satChuChi = listOf(5, 0, 7, 3, 8, 10, 1, 11, 6, 9, 2, 4)
        if (dayChiIdx == satChuChi[(lunar.month - 1) % 12]) badStars.add("Sát Chủ")

        val thienCuongChi = listOf(5, 0, 7, 3, 8, 10, 1, 11, 6, 9, 2, 4)
        if (dayChiIdx == thienCuongChi[(lunar.month - 1) % 12]) badStars.add("Thiên Cương")

        // Nguyệt Phá (xung tháng)
        if ((dayChiIdx - monthChi + 12) % 12 == 6) badStars.add("Nguyệt Phá")

        // Hoang Vu
        val hoangVuGroup = when (lunar.month) {
            1, 2, 3 -> listOf(5, 9, 1)
            4, 5, 6 -> listOf(2, 6, 10)
            7, 8, 9 -> listOf(11, 3, 7)
            else -> listOf(8, 0, 4)
        }
        if (dayChiIdx in hoangVuGroup) badStars.add("Hoang Vu")

        if (badStars.isEmpty()) {
            badStars.add(if (mansion.isGood) "Tiểu Hao" else "Thiên Tặc")
        }

        return StarInfo(
            mansionName = mansion.name,
            mansionElement = mansion.element,
            mansionVerdict = if (mansion.isGood) "Tốt (${mansion.name})" else "Thận trọng (${mansion.name})",
            goodStars = goodStars.distinct(),
            badStars = badStars.distinct()
        )
    }

    private fun computeHolidays(solar: LocalDate, lunar: LunarDate): List<String> {
        val list = mutableListOf<String>()
        when (solar.monthValue to solar.dayOfMonth) {
            1 to 1 -> list.add("Tết Dương Lịch")
            2 to 14 -> list.add("Lễ Tình Nhân")
            2 to 27 -> list.add("Ngày Thầy Thuốc Việt Nam")
            3 to 8 -> list.add("Quốc Tế Phụ Nữ")
            4 to 30 -> list.add("Giải Phóng Miền Nam")
            5 to 1 -> list.add("Quốc Tế Lao Động")
            6 to 1 -> list.add("Quốc Tế Thiếu Nhi")
            9 to 2 -> list.add("Quốc Khánh Việt Nam")
            10 to 20 -> list.add("Ngày Phụ Nữ Việt Nam")
            11 to 20 -> list.add("Ngày Nhà Giáo Việt Nam")
            12 to 24 -> list.add("Đêm Giáng Sinh")
            12 to 25 -> list.add("Lễ Giáng Sinh")
        }
        if (!lunar.isLeap) {
            when (lunar.month to lunar.day) {
                1 to 1 -> list.add("Mùng 1 Tết Nguyên Đán")
                1 to 2 -> list.add("Mùng 2 Tết Nguyên Đán")
                1 to 3 -> list.add("Mùng 3 Tết Nguyên Đán")
                1 to 15 -> list.add("Tết Nguyên Tiêu (Rằm tháng Giêng)")
                3 to 3 -> list.add("Tết Hàn Thực")
                3 to 10 -> list.add("Giỗ Tổ Hùng Vương")
                4 to 15 -> list.add("Lễ Phật Đản")
                5 to 5 -> list.add("Tết Đoan Ngọ")
                7 to 15 -> list.add("Lễ Vu Lan")
                8 to 15 -> list.add("Tết Trung Thu")
                10 to 10 -> list.add("Tết Cơm Mới")
                12 to 23 -> list.add("Ông Công Ông Táo")
                12 to lunar.monthDaysCount -> list.add("Giao Thừa")
            }
        }
        return list
    }

    fun dayOfWeekVietnamese(dow: DayOfWeek): String = when (dow) {
        DayOfWeek.MONDAY -> "Thứ Hai"
        DayOfWeek.TUESDAY -> "Thứ Ba"
        DayOfWeek.WEDNESDAY -> "Thứ Tư"
        DayOfWeek.THURSDAY -> "Thứ Năm"
        DayOfWeek.FRIDAY -> "Thứ Sáu"
        DayOfWeek.SATURDAY -> "Thứ Bảy"
        DayOfWeek.SUNDAY -> "Chủ Nhật"
    }

    fun lunarMonthVietnamese(month: Int, isLeap: Boolean): String {
        val base = when (month) {
            1 -> "Tháng Giêng"
            11 -> "Tháng Một"
            12 -> "Tháng Chạp"
            else -> "Tháng $month"
        }
        return if (isLeap) "$base (Nhuận)" else base
    }
}
