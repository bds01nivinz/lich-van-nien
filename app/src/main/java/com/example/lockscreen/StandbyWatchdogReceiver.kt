package com.example.lockscreen

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.preferences.ThemePreferencesRepository

class StandbyWatchdogReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val appContext = context.applicationContext
        if (ThemePreferencesRepository.isLockscreenFlagActive(appContext)) {
            schedulePeriodicWatchdog(appContext)
            StandbyWatchdogJobService.schedule(appContext)
            if (!LockScreenService.isRunning) {
                val pendingResult = goAsync()
                OverlayAnchorManager.startWithAnchorRetry(
                    context = appContext,
                    onComplete = { runCatching { pendingResult.finish() } }
                ) {
                    LockScreenService.start(appContext)
                }
            }
        } else {
            cancelPeriodicWatchdog(appContext)
            StandbyWatchdogJobService.cancel(appContext)
        }
    }

    companion object {
        private const val REQUEST_CODE_IMMEDIATE = 9101
        private const val REQUEST_CODE_PERIODIC = 9102
        private const val WATCHDOG_INTERVAL_MS = 15 * 60 * 1000L

        fun scheduleImmediateRevive(context: Context, delayMs: Long = 350L) {
            if (!ThemePreferencesRepository.isLockscreenFlagActive(context)) return
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val pi = buildPendingIntent(context, REQUEST_CODE_IMMEDIATE)
            val triggerAt = System.currentTimeMillis() + delayMs
            val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                alarmManager.canScheduleExactAlarms()
            } else {
                true
            }
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            }
        }

        fun schedulePeriodicWatchdog(context: Context) {
            if (!ThemePreferencesRepository.isLockscreenFlagActive(context)) return
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val pi = buildPendingIntent(context, REQUEST_CODE_PERIODIC)
            val triggerAt = System.currentTimeMillis() + WATCHDOG_INTERVAL_MS
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }

        fun cancelPeriodicWatchdog(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            listOf(REQUEST_CODE_IMMEDIATE, REQUEST_CODE_PERIODIC).forEach { code ->
                val intent = Intent(context, StandbyWatchdogReceiver::class.java)
                val pi = PendingIntent.getBroadcast(
                    context,
                    code,
                    intent,
                    PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
                )
                if (pi != null) {
                    alarmManager.cancel(pi)
                    pi.cancel()
                }
            }
        }

        private fun buildPendingIntent(context: Context, requestCode: Int): PendingIntent {
            val intent = Intent(context, StandbyWatchdogReceiver::class.java)
            return PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }
}
