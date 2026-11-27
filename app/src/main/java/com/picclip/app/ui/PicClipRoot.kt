package com.picclip.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.picclip.app.R
import com.picclip.app.clipboard.ClipboardEngine
import com.picclip.app.data.ClipDatabase
import com.picclip.app.data.ClipEntry
import com.picclip.app.settings.SettingsStore
import com.picclip.app.util.Thumbnails
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.DateFormat
import java.util.Date

private enum class Screen { Home, History, Settings, Help, About }

@Composable
fun PicClipRoot(
    settings: SettingsStore,
    engine: ClipboardEngine,
    mediaPermissionGranted: Boolean,
    partialMediaAccess: Boolean,
    notificationPermissionGranted: Boolean,
    onRequestPermissions: () -> Unit,
    onToggleDetection: (Boolean) -> Unit,
    onCopyLatest: (onDone: () -> Unit) -> Unit,
    refreshKey: Int
) {
    var screen by remember { mutableStateOf(Screen.Home) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = screen == Screen.Home,
                    onClick = { screen = Screen.Home },
                    icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                    label = { Text(stringResource(R.string.tab_home)) }
                )
                NavigationBarItem(
                    selected = screen == Screen.History,
                    onClick = { screen = Screen.History },
                    icon = { Icon(Icons.Filled.List, contentDescription = null) },
                    label = { Text(stringResource(R.string.tab_history)) }
                )
                NavigationBarItem(
                    selected = screen == Screen.Settings,
                    onClick = { screen = Screen.Settings },
                    icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                    label = { Text(stringResource(R.string.tab_settings)) }
                )
                NavigationBarItem(
                    selected = screen == Screen.Help,
                    onClick = { screen = Screen.Help },
                    icon = { Icon(Icons.Filled.Info, contentDescription = null) },
                    label = { Text(stringResource(R.string.tab_help)) }
                )
                NavigationBarItem(
                    selected = screen == Screen.About,
                    onClick = { screen = Screen.About },
                    icon = { Icon(Icons.Filled.Person, contentDescription = null) },
                    label = { Text(stringResource(R.string.tab_about)) }
                )
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding)) {
            when (screen) {
                Screen.Home -> HomeScreen(
                    settings = settings,
                    mediaPermissionGranted = mediaPermissionGranted,
                    partialMediaAccess = partialMediaAccess,
                    notificationPermissionGranted = notificationPermissionGranted,
                    onRequestPermissions = onRequestPermissions,
                    onToggleDetection = onToggleDetection,
                    onCopyLatest = onCopyLatest
                )
                Screen.History -> HistoryScreen(settings = settings, engine = engine)
                Screen.Settings -> SettingsScreen(settings = settings)
                Screen.Help -> HelpScreen()
                Screen.About -> AboutScreen()
            }
        }
    }
}

@Composable
private fun HomeScreen(
    settings: SettingsStore,
    mediaPermissionGranted: Boolean,
    partialMediaAccess: Boolean,
    notificationPermissionGranted: Boolean,
    onRequestPermissions: () -> Unit,
    onToggleDetection: (Boolean) -> Unit,
    onCopyLatest: (onDone: () -> Unit) -> Unit
) {
    var detection by remember { mutableStateOf(settings.detectionEnabled) }
    var autoCopy by remember { mutableStateOf(settings.autoCopyEnabled) }
    var copying by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(stringResource(R.string.home_title), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.home_subtitle), style = MaterialTheme.typography.bodyMedium)

        Card {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(
                        if (detection) R.string.home_watcher_on else R.string.home_watcher_off
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (detection) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        stringResource(R.string.home_toggle_label),
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = detection,
                        onCheckedChange = {
                            detection = it
                            onToggleDetection(it)
                        }
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        stringResource(R.string.home_auto_copy_label),
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = autoCopy,
                        onCheckedChange = {
                            autoCopy = it
                            settings.autoCopyEnabled = it
                        }
                    )
                }
            }
        }

        if (!mediaPermissionGranted) {
            Card {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(
                            if (partialMediaAccess) R.string.home_partial_access_warning
                            else R.string.home_permission_needed
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(onClick = onRequestPermissions) {
                        Text(stringResource(R.string.home_grant_permission))
                    }
                }
            }
        } else if (!notificationPermissionGranted) {
            Card {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        stringResource(R.string.home_notification_permission),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(onClick = onRequestPermissions) {
                        Text(stringResource(R.string.home_grant_notifications))
                    }
                }
            }
        }

        Button(
            onClick = {
                copying = true
                onCopyLatest { copying = false }
            },
            enabled = mediaPermissionGranted && !copying,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.home_copy_latest))
        }

        val lastDetection = settings.lastDetectionAt
        Text(
            text = if (lastDetection > 0) {
                stringResource(
                    R.string.home_last_detection,
                    DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                        .format(Date(lastDetection))
                )
            } else {
                stringResource(R.string.home_never_detected)
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            stringResource(R.string.home_battery_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun HistoryScreen(settings: SettingsStore, engine: ClipboardEngine) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dao = remember { ClipDatabase.get(context).clipDao() }
    val allEntries by dao.observeEntries(settings.historyLimit)
        .collectAsState(initial = emptyList())
    var query by remember { mutableStateOf("") }
    val entries = remember(allEntries, query) {
        if (query.isBlank()) allEntries
        else allEntries.filter { it.content.contains(query.trim(), ignoreCase = true) }
    }
    var confirmClear by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                stringResource(R.string.tab_history),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f)
            )
            if (entries.isNotEmpty()) {
                TextButton(onClick = { confirmClear = true }) {
                    Text(stringResource(R.string.history_clear_all))
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        if (allEntries.isNotEmpty()) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text(stringResource(R.string.history_search_hint)) }
            )
            Spacer(Modifier.height(8.dp))
        }

        if (entries.isEmpty()) {
            Text(
                stringResource(R.string.history_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(entries, key = { it.id }) { entry ->
                    HistoryRow(
                        entry = entry,
                        onRecopy = {
                            scope.launch {
                                when (entry.type) {
                                    ClipEntry.TYPE_IMAGE -> engine.copyImage(File(entry.content))
                                    ClipEntry.TYPE_LINK -> engine.copyLink(entry.content)
                                    else -> engine.copyText(entry.content)
                                }
                            }
                        },
                        onPin = {
                            scope.launch { dao.setPinned(entry.id, !entry.pinned) }
                        },
                        onDelete = {
                            scope.launch { dao.deleteById(entry.id) }
                        }
                    )
                }
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            confirmButton = {
                TextButton(onClick = {
                    confirmClear = false
                    scope.launch { dao.clearAll() }
                }) { Text(stringResource(R.string.history_clear_all)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("✕") }
            },
            text = { Text(stringResource(R.string.settings_clear_data_confirm)) }
        )
    }
}

@Composable
private fun HistoryRow(
    entry: ClipEntry,
    onRecopy: () -> Unit,
    onPin: () -> Unit,
    onDelete: () -> Unit
) {
    val timeText = remember(entry.createdAt) {
        DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(entry.createdAt))
    }
    Card {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (entry.type == ClipEntry.TYPE_IMAGE) {
                    val bitmap by produceState<android.graphics.Bitmap?>(initialValue = null, entry.content) {
                        value = withContext(Dispatchers.IO) { Thumbnails.decode(entry.content) }
                    }
                    val bmp = bitmap
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = null,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                    }
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        text = when (entry.type) {
                            ClipEntry.TYPE_IMAGE -> stringResource(R.string.history_type_image)
                            ClipEntry.TYPE_LINK -> stringResource(R.string.history_type_link)
                            else -> stringResource(R.string.history_type_text)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (entry.type == ClipEntry.TYPE_IMAGE) {
                            File(entry.content).name
                        } else {
                            entry.content.take(120)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2
                    )
                    Text(
                        text = timeText + if (entry.pinned) "  📌" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onRecopy) { Text(stringResource(R.string.history_recopy)) }
                TextButton(onClick = onPin) {
                    Text(stringResource(if (entry.pinned) R.string.history_unpin else R.string.history_pin))
                }
                TextButton(onClick = onDelete) { Text(stringResource(R.string.history_delete)) }
            }
        }
    }
}

@Composable
private fun SettingsScreen(settings: SettingsStore) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var retention by remember { mutableStateOf(settings.retentionDays) }
    var theme by remember { mutableStateOf(settings.themeMode) }
    var confirmWipe by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineSmall)

        Card {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    stringResource(R.string.settings_retention),
                    style = MaterialTheme.typography.titleSmall
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        SettingsStore.RETENTION_FOREVER to R.string.settings_retention_forever,
                        7 to R.string.settings_retention_7d,
                        30 to R.string.settings_retention_30d
                    ).forEach { (days, label) ->
                        OutlinedButton(
                            onClick = {
                                retention = days
                                settings.retentionDays = days
                            }
                        ) {
                            Text(
                                stringResource(label),
                                color = if (retention == days) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                HorizontalDivider()

                Text(stringResource(R.string.settings_theme), style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        SettingsStore.THEME_SYSTEM to R.string.settings_theme_system,
                        SettingsStore.THEME_LIGHT to R.string.settings_theme_light,
                        SettingsStore.THEME_DARK to R.string.settings_theme_dark
                    ).forEach { (mode, label) ->
                        OutlinedButton(
                            onClick = {
                                theme = mode
                                settings.themeMode = mode
                            }
                        ) {
                            Text(
                                stringResource(label),
                                color = if (theme == mode) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        Card {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(R.string.settings_battery_explainer),
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedButton(
                    onClick = {
                        runCatching {
                            context.startActivity(
                                android.content.Intent(
                                    android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS
                                )
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.settings_battery_button))
                }
            }
        }

        OutlinedButton(
            onClick = { confirmWipe = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.settings_clear_data))
        }

        Text(
            stringResource(R.string.settings_privacy_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (confirmWipe) {
        AlertDialog(
            onDismissRequest = { confirmWipe = false },
            confirmButton = {
                TextButton(onClick = {
                    confirmWipe = false
                    scope.launch {
                        ClipDatabase.get(context).clipDao().clearAll()
                        settings.clearAll()
                    }
                }) { Text(stringResource(R.string.settings_clear_data)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmWipe = false }) { Text("✕") }
            },
            text = { Text(stringResource(R.string.settings_clear_data_confirm)) }
        )
    }
}

@Composable
private fun HelpScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(stringResource(R.string.help_title), style = MaterialTheme.typography.headlineSmall)
        Card {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.help_how_it_works_title), style = MaterialTheme.typography.titleSmall)
                Text(stringResource(R.string.help_how_it_works_body), style = MaterialTheme.typography.bodyMedium)
            }
        }
        Card {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.help_battery_title), style = MaterialTheme.typography.titleSmall)
                Text(stringResource(R.string.help_battery_body), style = MaterialTheme.typography.bodyMedium)
            }
        }
        Card {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.help_limits_title), style = MaterialTheme.typography.titleSmall)
                Text(stringResource(R.string.help_limits_body), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
