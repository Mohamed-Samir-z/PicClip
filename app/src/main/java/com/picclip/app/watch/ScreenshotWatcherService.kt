package com.picclip.app.watch

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.database.ContentObserver
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.provider.MediaStore
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.picclip.app.MainActivity
import com.picclip.app.PicClipApplication
import com.picclip.app.R
import com.picclip.app.clipboard.ClipboardEngine
import com.picclip.app.data.ClipDatabase
import com.picclip.app.data.ClipEntry
import com.picclip.app.settings.SettingsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Foreground service (type specialUse) that observes MediaStore for new
 * screenshots while the user's toggle is on, and auto-copies them to the
 * clipboard. specialUse is used because dataSync services are capped at
 * 6h/day on Android 15+, and this type may restart after boot.
 */
class ScreenshotWatcherService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var observerThread: HandlerThread? = null
    private var mediaObserver: ContentObserver? = null
    private var lastHandledMediaId: Long = -1

    private val settings by lazy { SettingsStore(this) }
    private val engine by lazy {
        ClipboardEngine(this, ClipDatabase.get(this).clipDao(), settings)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        startAsForeground()
        registerMediaObserver()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    override fun onDestroy() {
        mediaObserver?.let { contentResolver.unregisterContentObserver(it) }
        mediaObserver = null
        observerThread?.quitSafely()
        observerThread = null
        scope.cancel()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    private fun startAsForeground() {
        val openIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification: Notification = NotificationCompat.Builder(this, PicClipApplication.CHANNEL_WATCHER)
            .setSmallIcon(R.drawable.ic_tile)
            .setContentTitle(getString(R.string.watcher_notification_title))
            .setContentText(getString(R.string.watcher_notification_text))
            .setOngoing(true)
            .setContentIntent(openIntent)
            .build()

        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }
        ServiceCompat.startForeground(this, PicClipApplication.NOTIFICATION_ID_WATCHER, notification, type)
    }

    private fun registerMediaObserver() {
        val thread = HandlerThread("picclip-screenshot-observer")
        thread.start()
        observerThread = thread
        val handler = Handler(thread.looper)

        mediaObserver = object : ContentObserver(handler) {
            override fun onChange(selfChange: Boolean, uri: Uri?) {
                // Debounce: one screenshot often produces several change events.
                handler.removeCallbacksAndMessages(null)
                handler.postDelayed({ handlePossibleNewScreenshot() }, 600)
            }
        }
        contentResolver.registerContentObserver(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            true,
            mediaObserver!!
        )
    }

    private fun handlePossibleNewScreenshot() {
        val shot = ScreenshotRepository(contentResolver)
            .findLatestScreenshot(ScreenshotHeuristics.DEFAULT_WINDOW_MS) ?: return
        if (shot.mediaId == lastHandledMediaId) return
        lastHandledMediaId = shot.mediaId

        if (!settings.autoCopyEnabled) return

        when (engine.copyImage(shot.file)) {
            is ClipboardEngine.CopyResult.Success -> {
                settings.lastDetectionAt = System.currentTimeMillis()
                scope.launch {
                    engine.recordCopied(
                        ClipEntry(
                            type = ClipEntry.TYPE_IMAGE,
                            content = shot.file.absolutePath,
                            createdAt = System.currentTimeMillis()
                        )
                    )
                }
                postCopiedNotification()
            }
            is ClipboardEngine.CopyResult.Failure -> {
                // Stay silent on failure; the next change event retries.
            }
        }
    }

    private fun postCopiedNotification() {
        val manager = getSystemService(android.app.NotificationManager::class.java) ?: return
        val openIntent = PendingIntent.getActivity(
            this, 1,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(this, PicClipApplication.CHANNEL_COPIED)
            .setSmallIcon(R.drawable.ic_tile)
            .setContentTitle(getString(R.string.copied_notification_title))
            .setContentText(getString(R.string.copied_notification_text))
            .setAutoCancel(true)
            .setContentIntent(openIntent)
            .build()
        manager.notify(PicClipApplication.NOTIFICATION_ID_COPIED, notification)
    }

    companion object {
        const val ACTION_STOP = "com.picclip.app.action.STOP_WATCHER"

        fun start(context: Context) {
            val intent = Intent(context, ScreenshotWatcherService::class.java)
            context.startForegroundService(intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, ScreenshotWatcherService::class.java)
                .setAction(ACTION_STOP)
            context.startService(intent)
        }
    }
}
