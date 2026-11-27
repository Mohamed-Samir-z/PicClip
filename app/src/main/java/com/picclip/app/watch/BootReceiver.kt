package com.picclip.app.watch

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.picclip.app.settings.SettingsStore

/**
 * Restarts the screenshot watcher after reboot when the user left it on.
 * specialUse foreground services are allowed to start from BOOT_COMPLETED
 * on Android 15+ (unlike dataSync).
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        if (SettingsStore(context).detectionEnabled) {
            runCatching { ScreenshotWatcherService.start(context) }
        }
    }
}
