package com.picclip.app.settings

import android.content.Context
import android.content.SharedPreferences

class SettingsStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var detectionEnabled: Boolean
        get() = prefs.getBoolean(KEY_DETECTION, false)
        set(value) = prefs.edit().putBoolean(KEY_DETECTION, value).apply()

    var autoCopyEnabled: Boolean
        get() = prefs.getBoolean(KEY_AUTO_COPY, true)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_COPY, value).apply()

    var historyLimit: Int
        get() = prefs.getInt(KEY_HISTORY_LIMIT, DEFAULT_HISTORY_LIMIT)
        set(value) = prefs.edit().putInt(KEY_HISTORY_LIMIT, value).apply()

    var retentionDays: Int
        get() = prefs.getInt(KEY_RETENTION_DAYS, RETENTION_FOREVER)
        set(value) = prefs.edit().putInt(KEY_RETENTION_DAYS, value).apply()

    var themeMode: String
        get() = prefs.getString(KEY_THEME, THEME_SYSTEM) ?: THEME_SYSTEM
        set(value) = prefs.edit().putString(KEY_THEME, value).apply()

    var onboardingDone: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDING, value).apply()

    /** Epoch ms of the last screenshot the watcher detected and copied; 0 = never. */
    var lastDetectionAt: Long
        get() = prefs.getLong(KEY_LAST_DETECTION, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_DETECTION, value).apply()

    /** Signature of the last clip we saw or set, to dedupe history inserts. */
    var lastClipSignature: String?
        get() = prefs.getString(KEY_LAST_CLIP_SIG, null)
        set(value) = prefs.edit().putString(KEY_LAST_CLIP_SIG, value).apply()

    fun clearAll() {
        prefs.edit().clear().apply()
    }

    companion object {
        const val RETENTION_FOREVER = -1
        const val THEME_SYSTEM = "system"
        const val THEME_LIGHT = "light"
        const val THEME_DARK = "dark"
        private const val PREFS_NAME = "picclip_settings"
        private const val DEFAULT_HISTORY_LIMIT = 100
        private const val KEY_DETECTION = "detection_enabled"
        private const val KEY_AUTO_COPY = "auto_copy_enabled"
        private const val KEY_HISTORY_LIMIT = "history_limit"
        private const val KEY_RETENTION_DAYS = "retention_days"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_LAST_CLIP_SIG = "last_clip_signature"
        private const val KEY_ONBOARDING = "onboarding_done"
        private const val KEY_LAST_DETECTION = "last_detection_at"
    }
}
