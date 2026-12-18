package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.AppDatabase
import com.example.data.preferences.ThemePreferencesRepository
import com.example.lockscreen.LockScreenService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_LOCKED_BOOT_COMPLETED &&
            action != Intent.ACTION_MY_PACKAGE_REPLACED &&
            action != Intent.ACTION_TIME_CHANGED &&
            action != Intent.ACTION_TIMEZONE_CHANGED
        ) {
            return
        }

        if (ThemePreferencesRepository.isLockscreenFlagActive(context)) {
            runCatching { com.example.lockscreen.StandbyWatchdogJobService.schedule(context) }
            runCatching { LockScreenService.start(context) }
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                ReminderReceiver.ensureChannels(context)
                val pendingTasks = AppDatabase.getInstance(context).taskDao().getAllPendingTasksOnce()
                pendingTasks.forEach { task ->
                    ReminderAlarmScheduler.schedule(context, task)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
