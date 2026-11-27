package com.picclip.app.tile

import android.service.quicksettings.TileService
import android.widget.Toast
import com.picclip.app.R
import com.picclip.app.clipboard.ClipboardEngine
import com.picclip.app.data.ClipDatabase
import com.picclip.app.data.ClipEntry
import com.picclip.app.settings.SettingsStore
import com.picclip.app.watch.ScreenshotHeuristics
import com.picclip.app.watch.ScreenshotRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Quick Settings tile: copies the newest screenshot on tap. */
class CopyLatestTileService : TileService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onClick() {
        super.onClick()
        val settings = SettingsStore(this)
        val engine = ClipboardEngine(this, ClipDatabase.get(this).clipDao(), settings)
        scope.launch {
            val shot = ScreenshotRepository(contentResolver)
                .findLatestScreenshot(ScreenshotHeuristics.DEFAULT_WINDOW_MS)
            val messageRes = when {
                shot == null -> R.string.home_no_screenshot
                engine.copyImage(shot.file) is ClipboardEngine.CopyResult.Success -> {
                    engine.recordCopied(
                        ClipEntry(
                            type = ClipEntry.TYPE_IMAGE,
                            content = shot.file.absolutePath,
                            createdAt = System.currentTimeMillis()
                        )
                    )
                    R.string.home_copied_toast
                }
                else -> R.string.home_no_screenshot
            }
            withContext(Dispatchers.Main) {
                Toast.makeText(this@CopyLatestTileService, messageRes, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
