package com.example.lockscreen

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager

object OverlayAnchorManager {

    private var anchorView: View? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    fun ensureAttached(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(context)) {
            return false
        }
        val appContext = context.applicationContext
        if (Looper.myLooper() != Looper.getMainLooper()) {
            mainHandler.post { ensureAttachedOnMain(appContext) }
            return anchorView != null
        }
        return ensureAttachedOnMain(appContext)
    }

    fun attachAndRun(context: Context, action: () -> Unit) {
        val appContext = context.applicationContext
        val runBlock = {
            ensureAttachedOnMain(appContext)
            action()
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            runBlock()
        } else {
            mainHandler.post(runBlock)
        }
    }

    fun startWithAnchorRetry(
        context: Context,
        onComplete: () -> Unit = {},
        startAction: () -> Unit
    ) {
        val appContext = context.applicationContext
        val attempt = object {
            fun run(retryDelayMs: Long?) {
                ensureAttachedOnMain(appContext)
                val result = runCatching { startAction() }
                if (result.isSuccess || retryDelayMs == null) {
                    onComplete()
                } else {
                    mainHandler.postDelayed({
                        ensureAttachedOnMain(appContext)
                        runCatching { startAction() }
                        onComplete()
                    }, retryDelayMs)
                }
            }
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            attempt.run(retryDelayMs = 160L)
        } else {
            mainHandler.post { attempt.run(retryDelayMs = 160L) }
        }
    }

    fun detach(context: Context) {
        val appContext = context.applicationContext
        val remove = {
            val existing = anchorView
            anchorView = null
            if (existing != null) {
                val wm = appContext.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
                runCatching { wm?.removeViewImmediate(existing) }
            }
        }
        if (Looper.myLooper() != Looper.getMainLooper()) {
            mainHandler.post(remove)
        } else {
            remove()
        }
    }

    private fun ensureAttachedOnMain(appContext: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(appContext)) {
            return false
        }
        val current = anchorView
        if (current != null && current.isAttachedToWindow) {
            return true
        }
        if (current != null) {
            val wm = appContext.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
            runCatching { wm?.removeViewImmediate(current) }
            anchorView = null
        }

        val wm = appContext.getSystemService(Context.WINDOW_SERVICE) as? WindowManager ?: return false
        val view = View(appContext).apply {
            setBackgroundColor(0x01000000)
            alpha = 1.0f
            isClickable = false
            isFocusable = false
        }
        val windowType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }
        val params = WindowManager.LayoutParams(
            1,
            1,
            windowType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 0
        }
        return runCatching {
            wm.addView(view, params)
            anchorView = view
            true
        }.getOrDefault(false)
    }
}
