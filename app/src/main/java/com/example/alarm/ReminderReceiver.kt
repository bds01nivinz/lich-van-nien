package com.example.alarm

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_MARK_DONE -> {
                val taskId = intent.getLongExtra(ReminderAlarmScheduler.EXTRA_TASK_ID, -1L)
                if (taskId > 0L) {
                    val pendingResult = goAsync()
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            AppDatabase.getInstance(context).taskDao().setTaskCompleted(
                                id = taskId,
                                isCompleted = true,
                                completedAtMillis = System.currentTimeMillis()
                            )
                            NotificationManagerCompat.from(context).cancel(taskId.toInt())
                        } finally {
                            pendingResult.finish()
                        }
                    }
                }
            }

            else -> {
                val taskId = intent.getLongExtra(ReminderAlarmScheduler.EXTRA_TASK_ID, 0L)
                val title = intent.getStringExtra(ReminderAlarmScheduler.EXTRA_TITLE)
                    ?: context.getString(R.string.app_name)
                val note = intent.getStringExtra(ReminderAlarmScheduler.EXTRA_NOTE).orEmpty()
                val timeLabel = intent.getStringExtra(ReminderAlarmScheduler.EXTRA_TIME_LABEL).orEmpty()
                val remindBefore = intent.getIntExtra(ReminderAlarmScheduler.EXTRA_REMIND_BEFORE, 0)
                val ringEnabled = intent.getBooleanExtra(ReminderAlarmScheduler.EXTRA_RING_ENABLED, true)

                ensureChannels(context)
                showNotification(
                    context = context,
                    taskId = taskId,
                    title = title,
                    note = note,
                    timeLabel = timeLabel,
                    remindBefore = remindBefore,
                    ringEnabled = ringEnabled
                )
            }
        }
    }

    private fun showNotification(
        context: Context,
        taskId: Long,
        title: String,
        note: String,
        timeLabel: String,
        remindBefore: Int,
        ringEnabled: Boolean
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val prefix = when {
            remindBefore > 0 && timeLabel.isNotBlank() -> "Còn $remindBefore phút tới lịch lúc $timeLabel"
            timeLabel.isNotBlank() -> "Đến giờ thực hiện ($timeLabel)"
            else -> "Nhắc việc Lịch Vạn Niên"
        }
        val bodyText = if (note.isNotBlank()) "$prefix • $note" else prefix

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            context,
            taskId.toInt(),
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val doneIntent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_MARK_DONE
            putExtra(ReminderAlarmScheduler.EXTRA_TASK_ID, taskId)
        }
        val donePendingIntent = PendingIntent.getBroadcast(
            context,
            (taskId + 100_000L).toInt(),
            doneIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = if (ringEnabled) CHANNEL_RING_ID else CHANNEL_SILENT_ID

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(bodyText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bodyText))
            .setPriority(if (ringEnabled) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(openPendingIntent)
            .addAction(0, "Hoàn thành", donePendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(taskId.toInt(), notification)
    }

    companion object {
        const val ACTION_SHOW_REMINDER = "com.example.action.SHOW_REMINDER"
        const val ACTION_MARK_DONE = "com.example.action.MARK_DONE"
        const val CHANNEL_RING_ID = "lich_van_nien_reminders_ring"
        const val CHANNEL_SILENT_ID = "lich_van_nien_reminders_silent"

        fun ensureChannels(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return

            val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val audioAttrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val ringChannel = NotificationChannel(
                CHANNEL_RING_ID,
                context.getString(R.string.channel_reminders_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.channel_reminders_desc)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 350, 180, 350)
                setSound(alarmSound, audioAttrs)
            }

            val silentChannel = NotificationChannel(
                CHANNEL_SILENT_ID,
                "Nhắc việc yên lặng",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Thông báo nhắc việc không phát chuông"
                enableVibration(false)
                setSound(null, null)
            }

            manager.createNotificationChannel(ringChannel)
            manager.createNotificationChannel(silentChannel)
        }
    }
}
