package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.calendar.CalendarDayInfo
import com.example.calendar.VietnameseLunarCalendar
import com.example.data.local.TaskEntity
import com.example.ui.components.TaskItemCard
import com.example.ui.components.ThemedCard
import com.example.ui.theme.FontDefinitions
import com.example.ui.theme.LocalThemeConfig
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun MonthCalendarScreen(
    displayedMonth: YearMonth,
    selectedDate: LocalDate,
    today: LocalDate,
    selectedDayInfo: CalendarDayInfo,
    allTasks: List<TaskEntity>,
    onChangeMonth: (Long) -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onJumpToToday: () -> Unit,
    onAddTaskForDate: (LocalDate) -> Unit,
    onEditTask: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    contentPadding: PaddingValues = PaddingValues(bottom = 16.dp)
) {
    val firstDayOfMonth = remember(displayedMonth) { displayedMonth.atDay(1) }
    val leadingBlanks = remember(firstDayOfMonth) { firstDayOfMonth.dayOfWeek.value - 1 } // Mon = 0 .. Sun = 6
    val daysInMonth = remember(displayedMonth) { displayedMonth.lengthOfMonth() }
    val cells = remember(displayedMonth) {
        val totalSlots = ((leadingBlanks + daysInMonth + 6) / 7) * 7
        (0 until totalSlots).map { slot ->
            val dayNum = slot - leadingBlanks + 1
            if (dayNum in 1..daysInMonth) displayedMonth.atDay(dayNum) else null
        }
    }

    val tasksByDay = remember(allTasks) {
        allTasks.groupBy { it.dateEpochDay }
    }
    val selectedDayTasks = tasksByDay[selectedDate.toEpochDay()].orEmpty()
    val themeCfg = LocalThemeConfig.current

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
            item(key = "month_grid_card") {
                ThemedCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onChangeMonth(-1) },
                            modifier = Modifier.testTag("prev_month_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = stringResource(R.string.cd_prev_month)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Tháng ${displayedMonth.monthValue} / ${displayedMonth.year}",
                                style = MaterialTheme.typography.titleLarge
                            )
                            TextButton(onClick = onJumpToToday) {
                                Icon(
                                    imageVector = Icons.Default.Today,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Hôm nay", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        IconButton(
                            onClick = { onChangeMonth(1) },
                            modifier = Modifier.testTag("next_month_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = stringResource(R.string.cd_next_month)
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    val weekdays = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
                    Row(modifier = Modifier.fillMaxWidth()) {
                        weekdays.forEachIndexed { idx, label ->
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (idx == 6) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        cells.chunked(7).forEach { weekRow ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                weekRow.forEach { date ->
                                    if (date == null) {
                                        Spacer(modifier = Modifier.weight(1f).height(54.dp))
                                    } else {
                                        val isSelected = date == selectedDate
                                        val isTodayCell = date == today
                                        val lunar = remember(date) {
                                            VietnameseLunarCalendar.convertSolar2Lunar(date)
                                        }
                                        val dayTasks = tasksByDay[date.toEpochDay()].orEmpty()
                                        val hasPending = dayTasks.any { !it.isCompleted }

                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { onSelectDate(date) },
                                            shape = RoundedCornerShape(10.dp),
                                            color = when {
                                                isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                                isTodayCell -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.09f)
                                                else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.25f)
                                            },
                                            border = when {
                                                isSelected -> BorderStroke(1.3.dp, MaterialTheme.colorScheme.primary)
                                                isTodayCell -> BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                                                else -> null
                                            }
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(vertical = 6.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(
                                                    text = date.dayOfMonth.toString(),
                                                    style = FontDefinitions.resolveTextStyle(
                                                        baseStyle = MaterialTheme.typography.bodyLarge.copy(
                                                            fontWeight = if (isSelected || isTodayCell) FontWeight.Bold else FontWeight.Medium
                                                        ),
                                                        elementStyle = themeCfg.solarNumberStyle.copy(
                                                            sizeScale = themeCfg.solarNumberStyle.sizeScale.coerceIn(0.85f, 1.25f)
                                                        ),
                                                        customFontPath = themeCfg.customFontPath,
                                                        maxScale = 1.25f
                                                    ),
                                                    color = FontDefinitions.resolveColor(
                                                        themeCfg.solarNumberStyle,
                                                        MaterialTheme.colorScheme.onSurface
                                                    )
                                                )
                                                Text(
                                                    text = if (lunar.day == 1) "${lunar.day}/${lunar.month}" else "${lunar.day}",
                                                    style = FontDefinitions.resolveTextStyle(
                                                        baseStyle = MaterialTheme.typography.labelSmall,
                                                        elementStyle = themeCfg.lunarNumberStyle.copy(
                                                            sizeScale = themeCfg.lunarNumberStyle.sizeScale.coerceIn(0.85f, 1.25f)
                                                        ),
                                                        customFontPath = themeCfg.customFontPath,
                                                        maxScale = 1.25f
                                                    ),
                                                    color = FontDefinitions.resolveColor(
                                                        themeCfg.lunarNumberStyle,
                                                        if (lunar.day == 1 || lunar.day == 15) {
                                                            MaterialTheme.colorScheme.primary
                                                        } else {
                                                            MaterialTheme.colorScheme.onSurfaceVariant
                                                        }
                                                    )
                                                )
                                                Spacer(Modifier.height(2.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (hasPending) {
                                                                MaterialTheme.colorScheme.primary
                                                            } else {
                                                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0f)
                                                            }
                                                        )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Selected Day Summary Card
            item(key = "selected_day_detail") {
                ThemedCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${selectedDayInfo.dayOfWeekLabel}, ${selectedDate.dayOfMonth}/${selectedDate.monthValue}/${selectedDate.year}",
                                style = FontDefinitions.resolveTextStyle(
                                    baseStyle = MaterialTheme.typography.titleLarge,
                                    elementStyle = themeCfg.solarTextStyle,
                                    customFontPath = themeCfg.customFontPath
                                ),
                                color = FontDefinitions.resolveColor(
                                    themeCfg.solarTextStyle,
                                    MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Text(
                                text = "Âm lịch: ${selectedDayInfo.lunarDate.day}/${selectedDayInfo.lunarDate.month}" +
                                    (if (selectedDayInfo.lunarDate.isLeap) " (Nhuận)" else "") +
                                    " năm ${selectedDayInfo.yearCanChi}",
                                style = FontDefinitions.resolveTextStyle(
                                    baseStyle = MaterialTheme.typography.bodyMedium,
                                    elementStyle = themeCfg.lunarTextStyle,
                                    customFontPath = themeCfg.customFontPath
                                ),
                                color = FontDefinitions.resolveColor(
                                    themeCfg.lunarTextStyle,
                                    MaterialTheme.colorScheme.primary
                                )
                            )
                        }

                        FilledTonalButton(onClick = { onAddTaskForDate(selectedDate) }) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Thêm")
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Ngày ${selectedDayInfo.dayCanChi} (${selectedDayInfo.dayNapAm}) • " +
                            "Trực ${selectedDayInfo.truc.name} • Tiết ${selectedDayInfo.solarTerm.name}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Giờ hoàng đạo: " + selectedDayInfo.auspiciousHours.joinToString(", ") {
                            "${it.chiName} (${it.startHour}-${it.endHour}h)"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (selectedDayTasks.isNotEmpty()) {
                items(selectedDayTasks, key = { it.id }) { task ->
                    TaskItemCard(
                        task = task,
                        onToggleComplete = { onToggleTask(task) },
                        onEdit = { onEditTask(task) },
                        onDelete = { onDeleteTask(task) },
                        showDateBadge = false
                    )
                }
            }
        }
    }
}
