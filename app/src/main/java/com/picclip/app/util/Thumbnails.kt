package com.picclip.app.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory

object Thumbnails {

    /** Downscaled decode for list previews; returns null when unreadable. */
    fun decode(filePath: String, targetSizePx: Int = 192): Bitmap? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(filePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            var sample = 1
            val longest = maxOf(bounds.outWidth, bounds.outHeight)
            while (longest / (sample * 2) >= targetSizePx) sample *= 2

            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            BitmapFactory.decodeFile(filePath, opts)
        }.getOrNull()
    }
}
