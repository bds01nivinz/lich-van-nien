package com.example.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.calendar.VietnameseLunarCalendar
import com.example.data.local.TaskEntity
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime

object ReminderAlarmScheduler {

    const val EXTRA_TASK_ID = "extra_task_id"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_NOTE = "extra_note"
    const val EXTRA_TIME_LABEL = "extra_time_label"
    const val EXTRA_REMIND_BEFORE = "extra_remind_before"
    const val EXTRA_RING_ENABLED = "extra_ring_enabled"

    fun computeTriggerTimeMillis(task: TaskEntity): Long {
        val date = LocalDate.ofEpochDay(task.dateEpochDay)
        val time = LocalTime.of(task.hour.coerceIn(0, 23), task.minute.coerceIn(0, 59))
        val targetZdt = ZonedDateTime.of(date, time, VietnameseLunarCalendar.VIETNAM_ZONE)
        return targetZdt.minusMinutes(task.remindBeforeMinutes.toLong()).toInstant().toEpochMilli()
    }

    fun schedule(context: Context, task: TaskEntity) {
        if (task.id <= 0L || task.isCompleted) {
            cancel(context, task.id)
            return
        }
        val triggerAtMillis = computeTriggerTimeMillis(task)
        if (triggerAtMillis <= System.currentTimeMillis()) {
            cancel(context, task.id)
            return
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildPendingIntent(context, task)

        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    fun cancel(context: Context, taskId: Long) {
        if (taskId <= 0L) return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            taskId.toInt(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    private fun buildPendingIntent(context: Context, task: TaskEntity): PendingIntent {
        val timeLabel = String.format("%02d:%02d", task.hour, task.minute)
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_SHOW_REMINDER
            putExtra(EXTRA_TASK_ID, task.id)
            putExtra(EXTRA_TITLE, task.title)
            putExtra(EXTRA_NOTE, task.note)
            putExtra(EXTRA_TIME_LABEL, timeLabel)
            putExtra(EXTRA_REMIND_BEFORE, task.remindBeforeMinutes)
            putExtra(EXTRA_RING_ENABLED, task.ringEnabled)
        }
        return PendingIntent.getBroadcast(
            context,
            task.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
