package com.example.lockscreen

import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.example.data.preferences.ThemePreferencesRepository

/**
 * Shared screen-event monitor running inside the `:standby` process.
 * Kept active by [LockScreenService] and also armed during standby recovery
 * so screen-off/on lockscreen presentation works immediately even if the OS
 * momentarily defers foreground service promotion after task removal or update.
 */
object StandbyScreenMonitor {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var screenReceiver: BroadcastReceiver? = null
    private var lastLaunchElapsedMs: Long = 0L

    private var appContextRef: Context? = null

    private val fallbackCheckRunnable = Runnable {
        val ctx = appContextRef ?: return@Runnable
        if (!ThemePreferencesRepository.isLockscreenFlagActive(ctx)) {
            unregister(ctx)
            OverlayAnchorManager.detach(ctx)
            return@Runnable
        }
        val powerManager = ctx.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val isInteractive = powerManager?.isInteractive != false
        if (isInteractive && !ThemePreferencesRepository.isLockscreenActivityVisible(ctx)) {
            LockScreenOverlayFallback.show(ctx)
        }
    }

    fun register(context: Context) {
        val appContext = context.applicationContext
        appContextRef = appContext
        if (!ThemePreferencesRepository.isLockscreenFlagActive(appContext)) return
        if (screenReceiver != null) return

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                if (!ThemePreferencesRepository.isLockscreenFlagActive(appContext)) {
                    unregister(appContext)
                    OverlayAnchorManager.detach(appContext)
                    LockScreenOverlayFallback.dismiss(appContext)
                    return
                }
                OverlayAnchorManager.ensureAttached(appContext)
                if (!LockScreenService.isRunning) {
                    runCatching { LockScreenService.start(appContext) }
                }
                when (intent.action) {
                    Intent.ACTION_SCREEN_OFF -> {
                        mainHandler.removeCallbacks(fallbackCheckRunnable)
                        LockScreenOverlayFallback.dismiss(appContext)
                        launchLockScreenActivity(appContext, fromScreenOn = false)
                    }
                    Intent.ACTION_SCREEN_ON -> {
                        val keyguard = appContext.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
                        val isLocked = keyguard?.isKeyguardLocked == true
                        val activityVisible = ThemePreferencesRepository.isLockscreenActivityVisible(appContext)
                        if (isLocked || !activityVisible) {
                            launchLockScreenActivity(appContext, fromScreenOn = true)
                            mainHandler.removeCallbacks(fallbackCheckRunnable)
                            mainHandler.postDelayed(fallbackCheckRunnable, 380L)
                        }
                    }
                }
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            priority = IntentFilter.SYSTEM_HIGH_PRIORITY
        }
        runCatching {
            ContextCompat.registerReceiver(appContext, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
            screenReceiver = receiver
        }
    }

    fun unregister(context: Context) {
        mainHandler.removeCallbacks(fallbackCheckRunnable)
        val receiver = screenReceiver ?: return
        screenReceiver = null
        runCatching { context.applicationContext.unregisterReceiver(receiver) }
    }

    fun cancelPendingFallback() {
        mainHandler.removeCallbacks(fallbackCheckRunnable)
    }

    fun launchLockScreenActivity(context: Context, fromScreenOn: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(context)) {
            return
        }
        if (ThemePreferencesRepository.isLockscreenActivityVisible(context)) {
            return
        }
        val nowElapsed = SystemClock.elapsedRealtime()
        if (!fromScreenOn && nowElapsed - lastLaunchElapsedMs < 250L) {
            return
        }
        lastLaunchElapsedMs = nowElapsed

        val lockIntent = Intent(context, LockScreenActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or
                    Intent.FLAG_ACTIVITY_NO_ANIMATION or
                    Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
            )
        }
        runCatching { context.startActivity(lockIntent) }
    }
}
