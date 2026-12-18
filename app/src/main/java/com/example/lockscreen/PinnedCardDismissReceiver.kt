package com.example.lockscreen

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.preferences.ThemePreferencesRepository

/**
 * Fired by the notification's deleteIntent when the user swipes the pinned card away.
 * Re-posts the card right away so it can never stay dismissed while standby mode is on.
 * Runs in the :standby process, same as LockScreenService, so it can call the service directly.
 */
class PinnedCardDismissReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val appContext = context.applicationContext
        if (!ThemePreferencesRepository.isLockscreenFlagActive(appContext)) return
        val service = LockScreenService.instance
        if (service != null) {
            service.repostPinnedCard()
        } else {
            // Service is not alive: bring it back (it posts the card in startForeground)
            LockScreenService.start(appContext)
        }
    }
}
