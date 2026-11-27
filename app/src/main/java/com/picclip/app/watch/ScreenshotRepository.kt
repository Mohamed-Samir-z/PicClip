package com.picclip.app.watch

import android.content.ContentResolver
import android.content.ContentUris
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File

data class Screenshot(
    val mediaId: Long,
    val contentUri: Uri,
    val file: File,
    val dateAddedSeconds: Long
)

/** Finds screenshots in the shared media store. */
class ScreenshotRepository(private val resolver: ContentResolver) {

    fun findLatestScreenshot(maxAgeMs: Long): Screenshot? {
        val now = System.currentTimeMillis()
        val collection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)

        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.DATE_ADDED,
            MediaStore.Images.Media.RELATIVE_PATH
        )

        val cursor: Cursor? = resolver.query(
            collection,
            projection,
            null,
            null,
            "${MediaStore.Images.Media.DATE_ADDED} DESC"
        ) ?: return null

        cursor.use { c ->
            val idCol = c.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val nameCol = c.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            val dateCol = c.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
            val pathCol = c.getColumnIndexOrThrow(MediaStore.Images.Media.RELATIVE_PATH)

            // Scan only the newest handful of rows; a fresh screenshot is one of them.
            var scanned = 0
            while (c.moveToNext() && scanned < 25) {
                scanned++
                val dateAdded = c.getLong(dateCol)
                if (!ScreenshotHeuristics.isFresh(dateAdded, now, maxAgeMs)) {
                    break // results are newest-first; older than the window means stop
                }
                val relPath = c.getString(pathCol)
                val name = c.getString(nameCol)
                if (!ScreenshotHeuristics.looksLikeScreenshot(relPath, name)) continue

                val id = c.getLong(idCol)
                val file = File(
                    Environment.getExternalStorageDirectory(),
                    (relPath ?: "").trimEnd('/') + "/" + (name ?: "")
                )
                if (!file.exists()) continue

                return Screenshot(
                    mediaId = id,
                    contentUri = ContentUris.withAppendedId(collection, id),
                    file = file,
                    dateAddedSeconds = dateAdded
                )
            }
        }
        return null
    }

    companion object {
        val mediaStoreCollection: Uri =
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
    }
}
