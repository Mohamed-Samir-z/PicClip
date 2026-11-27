package com.picclip.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.picclip.app.clipboard.ClipboardEngine
import com.picclip.app.data.ClipDatabase
import com.picclip.app.settings.SettingsStore
import com.picclip.app.ui.PicClipRoot
import com.picclip.app.ui.PicClipTheme
import com.picclip.app.watch.ScreenshotWatcherService
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val settings by lazy { SettingsStore(this) }
    private val engine by lazy {
        ClipboardEngine(this, ClipDatabase.get(this).clipDao(), settings)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PicClipTheme(themeMode = settings.themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PicClipHost()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Foreground-only by design: this is the one moment reading the
        // system clipboard is allowed, so capture anything new into history.
        lifecycleScope.launch {
            runCatching { engine.captureForegroundClipboard() }
        }
    }

    @Composable
    private fun PicClipHost() {
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        var themeTick by remember { mutableStateOf(0) }

        val permissionLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { grants ->
            val mediaGranted = grants[Manifest.permission.READ_MEDIA_IMAGES] == true ||
                grants[Manifest.permission.READ_EXTERNAL_STORAGE] == true
            if (mediaGranted && settings.detectionEnabled) {
                runCatching { ScreenshotWatcherService.start(context) }
            }
            themeTick++
        }

        var onboardingDone by remember { mutableStateOf(settings.onboardingDone) }
        if (!onboardingDone) {
            com.picclip.app.ui.OnboardingScreen(
                onRequestPermissions = { permissionLauncher.launch(neededPermissions()) },
                onFinish = {
                    settings.onboardingDone = true
                    onboardingDone = true
                }
            )
            return@Surface
        }

        PicClipRoot(
            settings = settings,
            engine = engine,
            mediaPermissionGranted = hasMediaPermission(),
            partialMediaAccess = hasPartialAccessOnly(),
            notificationPermissionGranted = hasNotificationPermission(),
            onRequestPermissions = {
                permissionLauncher.launch(neededPermissions())
            },
            onToggleDetection = { enabled ->
                settings.detectionEnabled = enabled
                if (enabled) {
                    if (hasMediaPermission()) {
                        runCatching { ScreenshotWatcherService.start(context) }
                    }
                } else {
                    ScreenshotWatcherService.stop(context)
                }
            },
            onCopyLatest = { onDone ->
                scope.launch {
                    val shot = com.picclip.app.watch.ScreenshotRepository(context.contentResolver)
                        .findLatestScreenshot(com.picclip.app.watch.ScreenshotHeuristics.DEFAULT_WINDOW_MS)
                    val message = when {
                        shot == null -> getString(R.string.home_no_screenshot)
                        engine.copyImage(shot.file) is ClipboardEngine.CopyResult.Success -> {
                            engine.recordCopied(
                                com.picclip.app.data.ClipEntry(
                                    type = com.picclip.app.data.ClipEntry.TYPE_IMAGE,
                                    content = shot.file.absolutePath,
                                    createdAt = System.currentTimeMillis()
                                )
                            )
                            getString(R.string.home_copied_toast)
                        }
                        else -> getString(R.string.home_no_screenshot)
                    }
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    onDone()
                }
            },
            refreshKey = themeTick
        )
    }

    private fun hasMediaPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= 33) {
            ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) ==
                PackageManager.PERMISSION_GRANTED
        }
    }

    private fun hasPartialAccessOnly(): Boolean {
        if (Build.VERSION.SDK_INT < 34) return false
        val selected = ContextCompat.checkSelfPermission(
            this, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
        ) == PackageManager.PERMISSION_GRANTED
        return selected && !hasMediaPermission()
    }

    private fun hasNotificationPermission(): Boolean {
        return Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    }

    private fun neededPermissions(): Array<String> {
        val permissions = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= 33) {
            permissions += Manifest.permission.READ_MEDIA_IMAGES
            if (Build.VERSION.SDK_INT >= 34) {
                permissions += Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
            }
            permissions += Manifest.permission.POST_NOTIFICATIONS
        } else {
            permissions += Manifest.permission.READ_EXTERNAL_STORAGE
        }
        return permissions.toTypedArray()
    }
}
