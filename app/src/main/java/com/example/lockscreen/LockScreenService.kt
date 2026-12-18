package com.example.lockscreen

import android.app.ActivityOptions
import android.app.KeyguardManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.calendar.VietnameseLunarCalendar
import com.example.data.preferences.ThemePreferencesRepository
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

class LockScreenService : Service() {

    private var screenReceiver: BroadcastReceiver? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var lastLaunchElapsedMs: Long = 0L

    private val fallbackCheckRunnable = Runnable {
        if (!ThemePreferencesRepository.isLockscreenFlagActive(this)) return@Runnable
        val powerManager = getSystemService(Context.POWER_SERVICE) as? PowerManager
        val isInteractive = powerManager?.isInteractive != false
        if (isInteractive && !ThemePreferencesRepository.isLockscreenActivityVisible(this)) {
            LockScreenOverlayFallback.show(this)
        }
    }

    override fun onCreate() {
        super.onCreate()
        if (!ThemePreferencesRepository.isLockscreenFlagActive(this)) {
            isRunning = false
            stopSelf()
            return
        }
        isRunning = true
        instance = this
        ensureServiceChannel(this)
        startForeground(NOTIFICATION_ID, buildNotification())
        OverlayAnchorManager.ensureAttached(this)
        registerScreenReceiver()
        StandbyWatchdogReceiver.schedulePeriodicWatchdog(this)
        StandbyWatchdogJobService.schedule(this)
        startPinGuard()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_DISMISS_FALLBACK) {
            mainHandler.removeCallbacks(fallbackCheckRunnable)
            LockScreenOverlayFallback.dismiss(this)
            return START_STICKY
        }

        if (intent?.action == ACTION_STOP_LOCKSCREEN ||
            !ThemePreferencesRepository.isLockscreenFlagActive(this)
        ) {
            ThemePreferencesRepository.setLockscreenFlagSync(this, false)
            mainHandler.removeCallbacks(fallbackCheckRunnable)
            mainHandler.removeCallbacks(pinGuardRunnable)
            LockScreenOverlayFallback.dismiss(this)
            OverlayAnchorManager.detach(this)
            StandbyWatchdogReceiver.cancelPeriodicWatchdog(this)
            StandbyWatchdogJobService.cancel(this)
            unregisterScreenReceiver()
            isRunning = false
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        isRunning = true
        instance = this
        startPinGuard()
        ensureServiceChannel(this)
        val notification = buildNotification()
        startForeground(NOTIFICATION_ID, notification)
        if (intent?.action == ACTION_REFRESH_CARD) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            runCatching { nm?.notify(NOTIFICATION_ID, notification) }
        }
        OverlayAnchorManager.ensureAttached(this)
        registerScreenReceiver()
        StandbyWatchdogReceiver.schedulePeriodicWatchdog(this)
        StandbyWatchdogJobService.schedule(this)
        return START_STICKY
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        if (ThemePreferencesRepository.isLockscreenFlagActive(this)) {
            ensureServiceChannel(this)
            startForeground(NOTIFICATION_ID, buildNotification())
            OverlayAnchorManager.ensureAttached(applicationContext)
            registerScreenReceiver()
            StandbyWatchdogJobService.schedule(applicationContext)
            StandbyWatchdogJobService.scheduleImmediateRevive(applicationContext)
            StandbyWatchdogReceiver.scheduleImmediateRevive(applicationContext, delayMs = 300L)
            StandbyWatchdogReceiver.schedulePeriodicWatchdog(applicationContext)
            // OEM ROMs clear notifications when the app is swiped from recents: re-post several times
            repostBurst()
        }
    }

    /** Re-post the pinned card immediately (used after the user swipes it away). */
    fun repostPinnedCard() {
        if (!ThemePreferencesRepository.isLockscreenFlagActive(this)) return
        ensureServiceChannel(this)
        runCatching { startForeground(NOTIFICATION_ID, buildNotification()) }
            .onFailure { refreshNotificationCard() }
    }

    private fun repostBurst() {
        listOf(0L, 400L, 1200L, 3000L, 6000L).forEach { delayMs ->
            mainHandler.postDelayed({ repostPinnedCard() }, delayMs)
        }
    }

    /** Every 20s make sure the card is still in the shade; if not, post it again. */
    private val pinGuardRunnable = object : Runnable {
        override fun run() {
            if (!ThemePreferencesRepository.isLockscreenFlagActive(this@LockScreenService)) return
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            val stillShown = runCatching {
                nm?.activeNotifications?.any { it.id == NOTIFICATION_ID }
            }.getOrNull()
            if (stillShown == false) repostPinnedCard()
            mainHandler.postDelayed(this, 20_000L)
        }
    }

    private fun startPinGuard() {
        mainHandler.removeCallbacks(pinGuardRunnable)
        mainHandler.postDelayed(pinGuardRunnable, 20_000L)
    }

    override fun onDestroy() {
        mainHandler.removeCallbacks(pinGuardRunnable)
        if (instance === this) instance = null
        mainHandler.removeCallbacks(fallbackCheckRunnable)
        unregisterScreenReceiver()
        LockScreenOverlayFallback.dismiss(this)
        isRunning = false
        if (ThemePreferencesRepository.isLockscreenFlagActive(this)) {
            StandbyWatchdogJobService.scheduleImmediateRevive(applicationContext)
            StandbyWatchdogReceiver.scheduleImmediateRevive(applicationContext, delayMs = 350L)
        } else {
            OverlayAnchorManager.detach(this)
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun registerScreenReceiver() {
        if (screenReceiver != null) return
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (!ThemePreferencesRepository.isLockscreenFlagActive(context)) return
                OverlayAnchorManager.ensureAttached(context)
                when (intent.action) {
                    Intent.ACTION_SCREEN_OFF -> {
                        mainHandler.removeCallbacks(fallbackCheckRunnable)
                        LockScreenOverlayFallback.dismiss(context)
                        refreshNotificationCard()
                        launchLockScreenActivity(fromScreenOn = false)
                    }
                    Intent.ACTION_SCREEN_ON -> {
                        refreshNotificationCard()
                        val keyguard = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
                        val isLocked = keyguard?.isKeyguardLocked == true
                        val activityVisible = ThemePreferencesRepository.isLockscreenActivityVisible(context)
                        if (isLocked || !activityVisible) {
                            launchLockScreenActivity(fromScreenOn = true)
                            mainHandler.removeCallbacks(fallbackCheckRunnable)
                            mainHandler.postDelayed(fallbackCheckRunnable, 650L)
                        }
                    }
                    Intent.ACTION_TIME_TICK,
                    Intent.ACTION_USER_PRESENT -> {
                        refreshNotificationCard()
                    }
                }
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_USER_PRESENT)
            priority = IntentFilter.SYSTEM_HIGH_PRIORITY
        }
        ContextCompat.registerReceiver(this, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
        screenReceiver = receiver
    }

    private fun unregisterScreenReceiver() {
        screenReceiver?.let {
            runCatching { unregisterReceiver(it) }
        }
        screenReceiver = null
    }

    private fun refreshNotificationCard() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        runCatching { nm.notify(NOTIFICATION_ID, buildNotification()) }
    }

    private fun launchLockScreenActivity(fromScreenOn: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            return
        }
        val activityVisible = ThemePreferencesRepository.isLockscreenActivityVisible(this)
        if (activityVisible) {
            return
        }
        val nowElapsed = SystemClock.elapsedRealtime()
        if (!fromScreenOn && nowElapsed - lastLaunchElapsedMs < 250L) {
            return
        }
        lastLaunchElapsedMs = nowElapsed
        OverlayAnchorManager.ensureAttached(this)

        val lockIntent = Intent(this, LockScreenActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or
                    Intent.FLAG_ACTIVITY_NO_ANIMATION or
                    Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
            )
        }
        val launchedViaPendingIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            runCatching {
                val options = ActivityOptions.makeBasic().apply {
                    setPendingIntentBackgroundActivityStartMode(
                        ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED
                    )
                }.toBundle()
                val pi = PendingIntent.getActivity(
                    this,
                    2001,
                    lockIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                    options
                )
                pi.send(this, 0, null, null, null, null, options)
            }.isSuccess
        } else {
            false
        }
        if (!launchedViaPendingIntent) {
            runCatching { startActivity(lockIntent) }
        }
    }

    private fun buildNotification(): Notification {
        val snapshot = ThemePreferencesRepository.readThemeSnapshot(this)
        val now = ZonedDateTime.now(VietnameseLunarCalendar.VIETNAM_ZONE)
        val today = now.toLocalDate()
        val dayInfo = VietnameseLunarCalendar.getDayInfo(today, now.hour)

        val timeStr = now.format(DateTimeFormatter.ofPattern("HH:mm"))
        val titleText = "$timeStr • ${dayInfo.dayOfWeekLabel}, ${today.dayOfMonth}/${today.monthValue}/${today.year}"
        val lunarText = "Âm lịch: ${dayInfo.lunarDate.day}/${dayInfo.lunarDate.month} • Ngày ${dayInfo.dayCanChi}"
        val activeGood = dayInfo.auspiciousHours.firstOrNull { it.isCurrentHour }
        val hourSummary = if (activeGood != null) {
            "Giờ ${activeGood.chiName} (${activeGood.timeRangeLabel})"
        } else {
            val kind = if (dayInfo.isHoangDaoDay) "Hoàng Đạo" else "Hắc Đạo"
            "Tiết ${dayInfo.solarTerm.name} • $kind"
        }
        val extraText = if (snapshot.showOwnerInfo && snapshot.ownerDisplayName.isNotBlank()) {
            val sub = snapshot.ownerSubtitle.takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
            "${snapshot.ownerDisplayName}$sub"
        } else {
            hourSummary
        }

        val channelId = if (snapshot.showPinnedCard) CARD_CHANNEL_ID else CHANNEL_ID
        val openMainIntent = PendingIntent.getActivity(
            this,
            1001,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val openLockIntent = PendingIntent.getActivity(
            this,
            1003,
            Intent(this, LockScreenActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = PendingIntent.getService(
            this,
            1002,
            Intent(this, LockScreenService::class.java).apply {
                action = ACTION_STOP_LOCKSCREEN
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val refreshOnSwipeIntent = PendingIntent.getBroadcast(
            this,
            1004,
            Intent(this, PinnedCardDismissReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(titleText)
            .setContentText("$lunarText\n$extraText")
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setOngoing(true)
            .setAutoCancel(false)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setPriority(
                if (snapshot.showPinnedCard) NotificationCompat.PRIORITY_DEFAULT
                else NotificationCompat.PRIORITY_LOW
            )
            .setContentIntent(openMainIntent)
            .setDeleteIntent(refreshOnSwipeIntent)
            .addAction(0, "Mở lịch", openLockIntent)

        if (snapshot.showPinnedCard) {
            val remoteViews = RemoteViews(packageName, R.layout.notification_lockscreen_card).apply {
                setImageViewBitmap(
                    R.id.notif_badge_image,
                    createCalendarBadgeBitmap(
                        solarDay = today.dayOfMonth,
                        lunarDay = dayInfo.lunarDate.day,
                        lunarMonth = dayInfo.lunarDate.month,
                        snapshot = snapshot
                    )
                )
                setTextViewText(R.id.notif_title_text, titleText)
                setTextViewText(R.id.notif_lunar_text, lunarText)
                setTextViewText(R.id.notif_extra_text, extraText)
            }
            builder
                .setStyle(NotificationCompat.DecoratedCustomViewStyle())
                .setCustomContentView(remoteViews)
                .setCustomBigContentView(remoteViews)
        } else {
            builder.setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("$lunarText\n$extraText")
            )
        }

        return builder.build()
    }

    private fun createCalendarBadgeBitmap(
        solarDay: Int,
        lunarDay: Int,
        lunarMonth: Int,
        snapshot: ThemePreferencesRepository.ThemeSnapshot
    ): Bitmap {
        val size = 128
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = snapshot.cardArgb.toInt()
            style = Paint.Style.FILL
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = snapshot.accentArgb.toInt()
            style = Paint.Style.STROKE
            strokeWidth = 5f
        }
        val rect = RectF(4f, 4f, size - 4f, size - 4f)
        canvas.drawRoundRect(rect, 24f, 24f, bgPaint)
        canvas.drawRoundRect(rect, 24f, 24f, borderPaint)

        val solarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = (snapshot.solarTextColorArgb ?: snapshot.textArgb).toInt()
            textSize = 52f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val lunarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = (snapshot.lunarTextColorArgb ?: snapshot.accentArgb).toInt()
            textSize = 23f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(solarDay.toString(), size / 2f, 68f, solarPaint)
        canvas.drawText("$lunarDay/$lunarMonth ÂL", size / 2f, 104f, lunarPaint)
        return bmp
    }

    companion object {
        const val CHANNEL_ID = "lich_van_nien_lockscreen_service"
        const val CARD_CHANNEL_ID = "lich_van_nien_lockscreen_card_v2"
        const val NOTIFICATION_ID = 9012
        const val ACTION_STOP_LOCKSCREEN = "com.example.action.STOP_LOCKSCREEN"
        const val ACTION_DISMISS_FALLBACK = "com.example.action.DISMISS_FALLBACK"
        const val ACTION_REFRESH_CARD = "com.example.action.REFRESH_CARD"

        @Volatile
        var isRunning: Boolean = false
            private set

        @Volatile
        var instance: LockScreenService? = null
            private set

        fun start(context: Context) {
            ThemePreferencesRepository.setLockscreenFlagSync(context, true)
            val intent = Intent(context, LockScreenService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ContextCompat.startForegroundService(context, intent)
            } else {
                context.startService(intent)
            }
        }

        fun refreshCard(context: Context) {
            if (!ThemePreferencesRepository.isLockscreenFlagActive(context)) return
            val intent = Intent(context, LockScreenService::class.java).apply {
                action = ACTION_REFRESH_CARD
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                runCatching { ContextCompat.startForegroundService(context, intent) }
            } else {
                runCatching { context.startService(intent) }
            }
        }

        fun dismissFallback(context: Context) {
            if (!ThemePreferencesRepository.isLockscreenFlagActive(context)) return
            val intent = Intent(context, LockScreenService::class.java).apply {
                action = ACTION_DISMISS_FALLBACK
            }
            runCatching { context.startService(intent) }
        }

        fun stop(context: Context) {
            ThemePreferencesRepository.setLockscreenFlagSync(context, false)
            LockScreenOverlayFallback.dismiss(context)
            OverlayAnchorManager.detach(context)
            StandbyWatchdogReceiver.cancelPeriodicWatchdog(context)
            StandbyWatchdogJobService.cancel(context)
            runCatching {
                context.stopService(Intent(context, LockScreenService::class.java))
            }
        }

        fun ensureServiceChannel(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val quietChannel = NotificationChannel(
                CHANNEL_ID,
                "Dịch vụ nền màn hình khóa",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Giữ dịch vụ hiển thị Lịch Vạn Niên khi tắt/mở nguồn"
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            val cardChannel = NotificationChannel(
                CARD_CHANNEL_ID,
                "Thẻ lịch cố định màn hình khóa",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Hiển thị thẻ lịch nhỏ cố định trên màn hình khóa (không âm thanh)"
                setSound(null, null)
                enableVibration(false)
                enableLights(false)
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            manager.createNotificationChannel(quietChannel)
            manager.createNotificationChannel(cardChannel)
        }
    }
}
