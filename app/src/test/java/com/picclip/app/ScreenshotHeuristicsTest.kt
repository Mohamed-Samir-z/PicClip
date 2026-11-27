package com.picclip.app

import com.picclip.app.watch.ScreenshotHeuristics
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScreenshotHeuristicsTest {

    @Test
    fun `pictures screenshots directory matches`() {
        assertTrue(
            ScreenshotHeuristics.looksLikeScreenshot(
                "Pictures/Screenshots/",
                "Screenshot_20261127-101122.png"
            )
        )
    }

    @Test
    fun `dcim screenshots directory matches`() {
        assertTrue(
            ScreenshotHeuristics.looksLikeScreenshot(
                "DCIM/Screenshots/",
                "img.png"
            )
        )
    }

    @Test
    fun `screenshot file name alone matches`() {
        assertTrue(
            ScreenshotHeuristics.looksLikeScreenshot(
                "Pictures/",
                "Screenshot_2026-11-27-10-11-22-33_com.whatsapp.jpg"
            )
        )
    }

    @Test
    fun `camera photo does not match`() {
        assertFalse(
            ScreenshotHeuristics.looksLikeScreenshot(
                "DCIM/Camera/",
                "IMG_20261127_101122.jpg"
            )
        )
    }

    @Test
    fun `downloaded image does not match`() {
        assertFalse(
            ScreenshotHeuristics.looksLikeScreenshot(
                "Download/",
                "meme-123.jpg"
            )
        )
    }

    @Test
    fun `null path with screenshot name still matches`() {
        assertTrue(ScreenshotHeuristics.looksLikeScreenshot(null, "screenshot final.png"))
    }

    @Test
    fun `fresh within window`() {
        val nowMs = 1_000_000_000_000L
        val addedSeconds = (nowMs - 30_000) / 1000
        assertTrue(ScreenshotHeuristics.isFresh(addedSeconds, nowMs))
    }

    @Test
    fun `stale outside window`() {
        val nowMs = 1_000_000_000_000L
        val addedSeconds = (nowMs - 10 * 60 * 1000) / 1000
        assertFalse(ScreenshotHeuristics.isFresh(addedSeconds, nowMs))
    }
}
