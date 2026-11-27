package com.picclip.app.watch

/**
 * Pure, unit-testable rules for deciding whether a media row looks like a
 * screenshot. Kept separate from Android APIs so CI can test them.
 */
object ScreenshotHeuristics {

    private val screenshotDirHints = listOf(
        "pictures/screenshots",
        "dcim/screenshots",
        "screenshots" // generic catch-all, checked against the directory part only
    )

    private val screenshotNameHints = listOf(
        "screenshot", // Screenshot_20261127-101122.png (most OEMs incl. realme)
        "screen_shot",
        "screenshot_",
        "لقطة" // Arabic devices occasionally localize the file name
    )

    fun looksLikeScreenshot(relativePath: String?, displayName: String?): Boolean {
        val dir = (relativePath ?: "").trimEnd('/').lowercase()
        val name = (displayName ?: "").lowercase()

        if (dir.isNotEmpty()) {
            for (hint in screenshotDirHints) {
                if (dir.contains(hint)) return true
            }
        }
        if (name.isNotEmpty()) {
            for (hint in screenshotNameHints) {
                if (name.contains(hint)) return true
            }
        }
        return false
    }

    /** A screenshot "just taken" if its date is within [windowMs] of [nowMs]. */
    fun isFresh(addedSeconds: Long, nowMs: Long, windowMs: Long = DEFAULT_WINDOW_MS): Boolean {
        val addedMs = addedSeconds * 1000
        return addedMs in (nowMs - windowMs)..(nowMs + 60_000)
    }

    const val DEFAULT_WINDOW_MS = 5 * 60 * 1000L
}
