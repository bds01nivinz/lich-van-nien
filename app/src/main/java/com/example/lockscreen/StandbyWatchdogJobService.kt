package com.example.lockscreen

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import com.example.data.preferences.ThemePreferencesRepository

class StandbyWatchdogJobService : JobService() {

    override fun onStartJob(params: JobParameters?): Boolean {
        if (!ThemePreferencesRepository.isLockscreenFlagActive(this)) {
            cancel(this)
            return false
        }
        if (LockScreenService.isRunning) {
            OverlayAnchorManager.ensureAttached(this)
            return false
        }

        OverlayAnchorManager.startWithAnchorRetry(
            context = this,
            onComplete = {
                StandbyWatchdogReceiver.schedulePeriodicWatchdog(applicationContext)
                if (params != null) {
                    runCatching { jobFinished(params, false) }
                }
            }
        ) {
            LockScreenService.start(applicationContext)
        }
        return true
    }

    override fun onStopJob(params: JobParameters?): Boolean = false

    companion object {
        private const val JOB_ID_PERIODIC = 9201
        private const val JOB_ID_IMMEDIATE = 9202
        private const val PERIOD_MS = 15 * 60 * 1000L

        fun schedule(context: Context) {
            if (!ThemePreferencesRepository.isLockscreenFlagActive(context)) return
            val scheduler = context.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler
                ?: return
            if (scheduler.getPendingJob(JOB_ID_PERIODIC) != null) return

            val component = ComponentName(context, StandbyWatchdogJobService::class.java)
            val jobInfo = JobInfo.Builder(JOB_ID_PERIODIC, component)
                .setPeriodic(PERIOD_MS)
                .setPersisted(true)
                .build()
            runCatching { scheduler.schedule(jobInfo) }
        }

        fun scheduleImmediateRevive(context: Context) {
            if (!ThemePreferencesRepository.isLockscreenFlagActive(context)) return
            val scheduler = context.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler
                ?: return
            val component = ComponentName(context, StandbyWatchdogJobService::class.java)
            val jobInfo = JobInfo.Builder(JOB_ID_IMMEDIATE, component)
                .setMinimumLatency(250L)
                .setOverrideDeadline(900L)
                .setPersisted(true)
                .build()
            runCatching { scheduler.schedule(jobInfo) }
        }

        fun cancel(context: Context) {
            val scheduler = context.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler
                ?: return
            runCatching { scheduler.cancel(JOB_ID_PERIODIC) }
            runCatching { scheduler.cancel(JOB_ID_IMMEDIATE) }
        }
    }
}
