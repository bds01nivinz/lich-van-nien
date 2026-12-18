package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.calendar.CalendarDayInfo
import com.example.calendar.VietnameseLunarCalendar
import com.example.data.local.TaskEntity
import com.example.ui.components.TaskItemCard
import com.example.ui.components.ThemedCard
import com.example.ui.theme.FontDefinitions
import com.example.ui.theme.LocalThemeConfig
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    currentDateTime: ZonedDateTime,
    selectedDate: LocalDate,
    dayInfo: CalendarDayInfo,
    weekTasks: List<TaskEntity>,
    onSelectDate: (LocalDate) -> Unit,
    onJumpToToday: () -> Unit,
    onAddTaskForDate: (LocalDate) -> Unit,
    onEditTask: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onOpenThemeCustomizer: () -> Unit,
    lockscreenEnabled: Boolean = false,
    onToggleLockscreen: (Boolean) -> Unit = {},
    showPinnedCard: Boolean = true,
    onTogglePinnedCard: ((Boolean) -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(bottom = 16.dp)
) {
    val today = currentDateTime.toLocalDate()
    val isViewingToday = selectedDate == today
    val weekStart = remember(selectedDate) {
        selectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    }
    val weekDays = remember(weekStart) { (0L..6L).map { weekStart.plusDays(it) } }

    var showOnlySelectedDayTasks by remember { mutableStateOf(false) }
    var expandStarsSection by remember { mutableStateOf(true) }

    val displayedTasks = remember(weekTasks, selectedDate, showOnlySelectedDayTasks) {
        if (showOnlySelectedDayTasks) {
            weekTasks.filter { it.dateEpochDay == selectedDate.toEpochDay() }
        } else {
            weekTasks
        }
    }

    val clockFormatter = remember { DateTimeFormatter.ofPattern("HH:mm:ss") }
    val timePeriodLabel = remember(currentDateTime.hour) {
        when (currentDateTime.hour) {
            in 5..10 -> "Buổi sáng"
            in 11..12 -> "Buổi trưa"
            in 13..17 -> "Buổi chiều"
            in 18..21 -> "Buổi tối"
            else -> "Đêm khuya"
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = contentPadding.calculateTopPadding() + 12.dp,
                bottom = contentPadding.calculateBottomPadding() + 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Real-time Clock + Quick Actions Header
            item(key = "clock_header") {
                ThemedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("realtime_clock_card"),
                    highlightBorder = true
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "$timePeriodLabel • Giờ Việt Nam (UTC+7)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            val themeCfg = LocalThemeConfig.current
                            Text(
                                text = currentDateTime.format(clockFormatter),
                                style = FontDefinitions.resolveTextStyle(
                                    baseStyle = MaterialTheme.typography.displayLarge.copy(
                                        fontFeatureSettings = "tnum"
                                    ),
                                    elementStyle = themeCfg.clockStyle,
                                    customFontPath = themeCfg.customFontPath
                                ),
                                color = FontDefinitions.resolveColor(
                                    themeCfg.clockStyle,
                                    MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.testTag("realtime_clock_text")
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(onClick = onOpenThemeCustomizer)
                                    .testTag("quick_theme_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Giao diện",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            if (!isViewingToday) {
                                TextButton(
                                    onClick = onJumpToToday,
                                    modifier = Modifier.testTag("jump_today_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Today,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("Về hôm nay")
                                }
                            }
                        }
                    }
                }
            }

            // 2. Solar & Vietnamese Lunar Hero Card
            item(key = "hero_dates") {
                ThemedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hero_date_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (dayInfo.isHoangDaoDay) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                            } else {
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
                            }
                        ) {
                            Text(
                                text = if (dayInfo.isHoangDaoDay) {
                                    "Ngày Hoàng Đạo • ${dayInfo.hoangDaoStarName}"
                                } else {
                                    "Ngày Hắc Đạo • ${dayInfo.hoangDaoStarName}"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (dayInfo.isHoangDaoDay) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }

                        Text(
                            text = if (isViewingToday) "Hôm nay" else "Đang xem",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    val themeCfg = LocalThemeConfig.current
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Solar column
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "DƯƠNG LỊCH",
                                style = FontDefinitions.resolveTextStyle(
                                    baseStyle = MaterialTheme.typography.labelSmall,
                                    elementStyle = themeCfg.solarTextStyle,
                                    customFontPath = themeCfg.customFontPath,
                                    maxScale = 1.35f
                                ),
                                color = FontDefinitions.resolveColor(
                                    themeCfg.solarTextStyle,
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                            Text(
                                text = dayInfo.solarDate.dayOfMonth.toString().padStart(2, '0'),
                                style = FontDefinitions.resolveTextStyle(
                                    baseStyle = MaterialTheme.typography.displayLarge.copy(
                                        fontFeatureSettings = "tnum"
                                    ),
                                    elementStyle = themeCfg.solarNumberStyle,
                                    customFontPath = themeCfg.customFontPath
                                ),
                                color = FontDefinitions.resolveColor(
                                    themeCfg.solarNumberStyle,
                                    MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Text(
                                text = dayInfo.dayOfWeekLabel,
                                style = FontDefinitions.resolveTextStyle(
                                    baseStyle = MaterialTheme.typography.titleMedium,
                                    elementStyle = themeCfg.solarTextStyle,
                                    customFontPath = themeCfg.customFontPath
                                ),
                                color = FontDefinitions.resolveColor(
                                    themeCfg.solarTextStyle,
                                    MaterialTheme.colorScheme.primary
                                )
                            )
                            Text(
                                text = "Tháng ${dayInfo.solarDate.monthValue}, ${dayInfo.solarDate.year}",
                                style = FontDefinitions.resolveTextStyle(
                                    baseStyle = MaterialTheme.typography.bodyMedium,
                                    elementStyle = themeCfg.solarTextStyle,
                                    customFontPath = themeCfg.customFontPath
                                ),
                                color = FontDefinitions.resolveColor(
                                    themeCfg.solarTextStyle,
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(104.dp)
                                .background(MaterialTheme.colorScheme.outline)
                        )

                        // Lunar column
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "ÂM LỊCH VIỆT NAM",
                                style = FontDefinitions.resolveTextStyle(
                                    baseStyle = MaterialTheme.typography.labelSmall,
                                    elementStyle = themeCfg.lunarTextStyle,
                                    customFontPath = themeCfg.customFontPath,
                                    maxScale = 1.35f
                                ),
                                color = FontDefinitions.resolveColor(
                                    themeCfg.lunarTextStyle,
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                            Text(
                                text = dayInfo.lunarDate.day.toString().padStart(2, '0'),
                                style = FontDefinitions.resolveTextStyle(
                                    baseStyle = MaterialTheme.typography.displayLarge.copy(
                                        fontFeatureSettings = "tnum"
                                    ),
                                    elementStyle = themeCfg.lunarNumberStyle,
                                    customFontPath = themeCfg.customFontPath
                                ),
                                color = FontDefinitions.resolveColor(
                                    themeCfg.lunarNumberStyle,
                                    MaterialTheme.colorScheme.primary
                                )
                            )
                            Text(
                                text = VietnameseLunarCalendar.lunarMonthVietnamese(
                                    dayInfo.lunarDate.month,
                                    dayInfo.lunarDate.isLeap
                                ),
                                style = FontDefinitions.resolveTextStyle(
                                    baseStyle = MaterialTheme.typography.titleMedium,
                                    elementStyle = themeCfg.lunarTextStyle,
                                    customFontPath = themeCfg.customFontPath
                                ),
                                color = FontDefinitions.resolveColor(
                                    themeCfg.lunarTextStyle,
                                    MaterialTheme.colorScheme.onSurface
                                ),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Năm ${dayInfo.yearCanChi} • ${dayInfo.lunarDate.monthTypeLabel}",
                                style = FontDefinitions.resolveTextStyle(
                                    baseStyle = MaterialTheme.typography.labelMedium,
                                    elementStyle = themeCfg.lunarTextStyle,
                                    customFontPath = themeCfg.customFontPath
                                ),
                                color = FontDefinitions.resolveColor(
                                    themeCfg.lunarTextStyle,
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    if (dayInfo.holidays.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            dayInfo.holidays.forEach { holiday ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                    border = BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                    )
                                ) {
                                    Text(
                                        text = holiday,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Can Chi, Tiết Khí & Trực Ngày
            item(key = "canchi_tietkhi_truc") {
                ThemedCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Can Chi • Tiết Khí • Trực Ngày",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        InfoPillBox(
                            label = "Ngày",
                            value = dayInfo.dayCanChi,
                            subValue = dayInfo.dayNapAm,
                            modifier = Modifier.weight(1f)
                        )
                        InfoPillBox(
                            label = "Tháng",
                            value = dayInfo.monthCanChi,
                            subValue = "Năm ${dayInfo.yearCanChi}",
                            modifier = Modifier.weight(1f)
                        )
                        InfoPillBox(
                            label = "Giờ hiện tại",
                            value = dayInfo.hourCanChi,
                            subValue = "Con giáp: ${dayInfo.yearZodiac}",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Tiết khí
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WbSunny,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Tiết khí",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = dayInfo.solarTerm.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (dayInfo.solarTerm.isTransitionDay) {
                                    "Ngày chuyển tiết khí"
                                } else {
                                    "Kinh độ Mặt Trời ${dayInfo.solarTerm.solarLongitudeDegrees.toInt()}°"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Trực ngày
                        Column(modifier = Modifier.weight(1.25f)) {
                            Text(
                                text = "Trực ${dayInfo.truc.name} (${if (dayInfo.truc.isGood) "Tốt" else "Thận trọng"})",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (dayInfo.truc.isGood) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.error
                                }
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = dayInfo.truc.summary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "• Nên làm: ${dayInfo.truc.shouldDo}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "• Nên tránh: ${dayInfo.truc.shouldAvoid}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 4. Giờ Hoàng Đạo
            item(key = "gio_hoang_dao") {
                ThemedCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Giờ Hoàng Đạo trong ngày",
                            style = MaterialTheme.typography.titleLarge
                        )
                        val activeGoodHour = dayInfo.auspiciousHours.firstOrNull { it.isCurrentHour }
                        if (activeGoodHour != null && isViewingToday) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "Đang giờ ${activeGoodHour.chiName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    val rows = dayInfo.auspiciousHours.chunked(2)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        rows.forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { hourItem ->
                                    val highlight = hourItem.isCurrentHour && isViewingToday
                                    Surface(
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (highlight) {
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                        } else {
                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
                                        },
                                        border = if (highlight) {
                                            BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
                                        } else {
                                            null
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Giờ ${hourItem.chiName}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (highlight) {
                                                    MaterialTheme.colorScheme.primary
                                                } else {
                                                    MaterialTheme.colorScheme.onSurface
                                                }
                                            )
                                            Text(
                                                text = hourItem.timeRangeLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. Sao Tốt / Sao Xấu & Nhị Thập Bát Tú
            item(key = "sao_tot_xau") {
                ThemedCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { expandStarsSection = !expandStarsSection }
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Sao Tốt / Sao Xấu",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "Nhị thập bát tú: ${dayInfo.starInfo.mansionVerdict}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = if (expandStarsSection) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Mở rộng chi tiết sao",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    AnimatedVisibility(visible = expandStarsSection) {
                        Column(
                            modifier = Modifier.padding(top = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Sao Tốt (Cát Tinh)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                dayInfo.starInfo.goodStars.forEach { star ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = star,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WarningAmber,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Sao Xấu (Hung Tinh)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                dayInfo.starInfo.badStars.forEach { star ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = star,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 6. Weekly Schedule Strip + Tasks & Notes Header
            item(key = "weekly_schedule_header") {
                ThemedCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Công việc & Ghi chú trong tuần",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "${weekDays.first().dayOfMonth}/${weekDays.first().monthValue} – " +
                                    "${weekDays.last().dayOfMonth}/${weekDays.last().monthValue}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        FilledTonalButton(
                            onClick = { onAddTaskForDate(selectedDate) },
                            modifier = Modifier.testTag("home_add_task_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Thêm")
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // 7-day interactive week strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val shortLabels = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
                        weekDays.forEachIndexed { idx, date ->
                            val isSelected = date == selectedDate
                            val isTodayCell = date == today
                            val lunar = remember(date) { VietnameseLunarCalendar.convertSolar2Lunar(date) }
                            val hasPendingTask = weekTasks.any {
                                it.dateEpochDay == date.toEpochDay() && !it.isCompleted
                            }

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectDate(date) }
                                    .testTag("week_day_${date}"),
                                shape = RoundedCornerShape(12.dp),
                                color = when {
                                    isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)
                                    isTodayCell -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                                    else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.35f)
                                },
                                border = if (isSelected) {
                                    BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
                                } else {
                                    null
                                }
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = shortLabels[idx],
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = date.dayOfMonth.toString(),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = if (isSelected || isTodayCell) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (lunar.day == 1) "${lunar.day}/${lunar.month}" else "${lunar.day}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (lunar.day == 1 || lunar.day == 15) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                    Spacer(Modifier.height(3.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (hasPendingTask) {
                                                    MaterialTheme.colorScheme.primary
                                                } else {
                                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.0f)
                                                }
                                            )
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !showOnlySelectedDayTasks,
                            onClick = { showOnlySelectedDayTasks = false },
                            label = { Text("Cả tuần (${weekTasks.size})") }
                        )
                        FilterChip(
                            selected = showOnlySelectedDayTasks,
                            onClick = { showOnlySelectedDayTasks = true },
                            label = {
                                val count = weekTasks.count { it.dateEpochDay == selectedDate.toEpochDay() }
                                Text("Ngày ${selectedDate.dayOfMonth}/${selectedDate.monthValue} ($count)")
                            }
                        )
                    }
                }
            }

            if (displayedTasks.isEmpty()) {
                item(key = "empty_week_tasks") {
                    ThemedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Chưa có công việc nào trong khoảng thời gian này",
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Nhấn \"Thêm\" để đặt lịch nhắc việc với chuông báo.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(displayedTasks, key = { it.id }) { task ->
                    TaskItemCard(
                        task = task,
                        onToggleComplete = { onToggleTask(task) },
                        onEdit = { onEditTask(task) },
                        onDelete = { onDeleteTask(task) }
                    )
                }
            }

            item(key = "home_lockscreen_standby") {
                com.example.ui.components.LockScreenStandbyCard(
                    lockscreenEnabled = lockscreenEnabled,
                    onToggleLockscreen = onToggleLockscreen,
                    showPinnedCard = showPinnedCard,
                    onTogglePinnedCard = onTogglePinnedCard
                )
            }
        }
    }
}

@Composable
private fun InfoPillBox(
    label: String,
    value: String,
    subValue: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subValue,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}
