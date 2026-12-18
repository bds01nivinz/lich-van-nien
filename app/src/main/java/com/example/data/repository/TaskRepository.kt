package com.example.data.repository

import android.content.Context
import com.example.alarm.ReminderAlarmScheduler
import com.example.calendar.VietnameseLunarCalendar
import com.example.data.local.TaskDao
import com.example.data.local.TaskEntity
import com.example.data.preferences.ThemePreferencesRepository
import kotlinx.coroutines.flow.Flow
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

class TaskRepository(
    private val context: Context,
    private val taskDao: TaskDao,
    private val prefsRepository: ThemePreferencesRepository
) {
    fun observeWeekTasks(anchorDate: LocalDate): Flow<List<TaskEntity>> {
        val weekStart = anchorDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val weekEnd = weekStart.plusDays(6)
        return taskDao.observeTasksInRange(weekStart.toEpochDay(), weekEnd.toEpochDay())
    }

    fun observePendingTasks(): Flow<List<TaskEntity>> = taskDao.observePendingTasks()

    fun observeCompletedHistory(): Flow<List<TaskEntity>> = taskDao.observeCompletedTasks()

    fun observeAllTasks(): Flow<List<TaskEntity>> = taskDao.observeAllTasks()

    suspend fun saveTask(task: TaskEntity): Long {
        val savedId = if (task.id == 0L) {
            taskDao.insertTask(task)
        } else {
            taskDao.updateTask(task)
            task.id
        }
        val persisted = task.copy(id = savedId)
        ReminderAlarmScheduler.schedule(context, persisted)
        return savedId
    }

    suspend fun deleteTask(taskId: Long) {
        ReminderAlarmScheduler.cancel(context, taskId)
        taskDao.deleteTaskById(taskId)
    }

    suspend fun toggleTaskCompleted(task: TaskEntity) {
        val nextCompleted = !task.isCompleted
        val completedAt = if (nextCompleted) System.currentTimeMillis() else null
        taskDao.setTaskCompleted(task.id, nextCompleted, completedAt)
        if (nextCompleted) {
            ReminderAlarmScheduler.cancel(context, task.id)
        } else {
            ReminderAlarmScheduler.schedule(
                context,
                task.copy(isCompleted = false, completedAtMillis = null)
            )
        }
    }

    suspend fun removeLegacySampleTasksIfNeeded() {
        if (prefsRepository.isLegacySampleCleaned()) return
        val legacySampleTitles = setOf(
            "Chuẩn bị lễ vật cúng rằm & hoa tươi",
            "Họp tổng kết kế hoạch tuần",
            "Gọi điện hỏi thăm ông bà cuối tuần",
            "Khám sức khỏe định kỳ buổi sáng",
            "Hoàn thành báo cáo tháng cũ"
        )
        val existing = taskDao.getAllTasksOnce()
        existing.filter { it.title in legacySampleTitles }.forEach { sample ->
            ReminderAlarmScheduler.cancel(context, sample.id)
            taskDao.deleteTaskById(sample.id)
        }
        prefsRepository.markLegacySampleCleaned()
    }
}
