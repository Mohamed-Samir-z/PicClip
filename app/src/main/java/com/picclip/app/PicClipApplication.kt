package com.picclip.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class PicClipApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)

            val watcher = NotificationChannel(
                CHANNEL_WATCHER,
                getString(R.string.watcher_notification_title),
                NotificationManager.IMPORTANCE_MIN
            ).apply { setShowBadge(false) }

            val copied = NotificationChannel(
                CHANNEL_COPIED,
                getString(R.string.copied_notification_title),
                NotificationManager.IMPORTANCE_LOW
            ).apply { setShowBadge(false) }

            manager.createNotificationChannels(listOf(watcher, copied))
        }
    }

    companion object {
        const val CHANNEL_WATCHER = "watcher"
        const val CHANNEL_COPIED = "copied"
        const val NOTIFICATION_ID_WATCHER = 1001
        const val NOTIFICATION_ID_COPIED = 1002
    }
}
