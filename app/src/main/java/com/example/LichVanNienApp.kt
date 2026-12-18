package com.example

import android.app.Application
import android.os.Build
import com.example.alarm.ReminderReceiver
import com.example.data.local.AppDatabase
import com.example.data.preferences.ThemePreferencesRepository
import com.example.data.repository.TaskRepository
import com.example.lockscreen.LockScreenService
import com.example.lockscreen.OverlayAnchorManager
import com.example.lockscreen.StandbyWatchdogJobService

class LichVanNienApp : Application() {

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val themePreferencesRepository: ThemePreferencesRepository by lazy {
        ThemePreferencesRepository(this)
    }
    val taskRepository: TaskRepository by lazy {
        TaskRepository(
            context = this,
            taskDao = database.taskDao(),
            prefsRepository = themePreferencesRepository
        )
    }

    override fun onCreate() {
        super.onCreate()
        val isStandbyProcess = isStandbyProcess()
        if (!isStandbyProcess) {
            ReminderReceiver.ensureChannels(this)
            // Main process is starting fresh, so no LockScreenActivity instance can be visible yet
            ThemePreferencesRepository.setLockscreenActivityVisibleSync(this, false)
        }
        if (ThemePreferencesRepository.isLockscreenFlagActive(this)) {
            StandbyWatchdogJobService.schedule(this)
            if (isStandbyProcess && !LockScreenService.isRunning) {
                OverlayAnchorManager.startWithAnchorRetry(this) {
                    LockScreenService.start(this)
                }
            }
        }
    }

    private fun isStandbyProcess(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            return getProcessName().endsWith(":standby")
        }
        return false
    }
}
