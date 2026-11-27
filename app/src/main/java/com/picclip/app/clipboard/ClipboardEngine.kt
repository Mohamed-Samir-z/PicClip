package com.picclip.app.clipboard

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.util.Patterns
import androidx.core.content.FileProvider
import com.picclip.app.data.ClipDao
import com.picclip.app.data.ClipEntry
import com.picclip.app.settings.SettingsStore
import java.io.File

/**
 * Everything PicClip does with the system clipboard lives here.
 *
 * Platform facts this relies on (see docs/TECHNICAL_FEASIBILITY.md):
 * - Writing the clipboard is allowed without window focus (AOSP ClipboardService).
 * - Reading the clipboard requires focus or being the default IME.
 * - When another app reads our image clip, the system grants it read access to
 *   our FileProvider URI automatically.
 */
class ClipboardEngine(
    private val context: Context,
    private val dao: ClipDao,
    private val settings: SettingsStore
) {
    private val clipboard: ClipboardManager
        get() = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

    sealed class CopyResult {
        data object Success : CopyResult()
        data class Failure(val reason: String) : CopyResult()
    }

    fun copyText(text: String): CopyResult {
        if (text.isBlank()) return CopyResult.Failure("empty text")
        return runCatching {
            val clip = ClipData.newPlainText("PicClip text", text)
            clipboard.setPrimaryClip(clip)
        }.fold(
            onSuccess = {
                settings.lastClipSignature = "text:$text"
                CopyResult.Success
            },
            onFailure = { CopyResult.Failure(it.message ?: it.javaClass.simpleName) }
        )
    }

    fun copyLink(url: String): CopyResult {
        if (!Patterns.WEB_URL.matcher(url).matches()) return CopyResult.Failure("not a link")
        return copyText(url)
    }

    /**
     * Copies an image file to the clipboard as a FileProvider content URI.
     * The pasting app receives an automatic read grant when it reads the clip.
     */
    fun copyImage(imageFile: File): CopyResult {
        if (!imageFile.exists() || !imageFile.canRead()) {
            return CopyResult.Failure("file not readable: ${imageFile.name}")
        }
        return runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                imageFile
            )
            val clip = ClipData.newUri(context.contentResolver, imageFile.name, uri)
            clipboard.setPrimaryClip(clip)
        }.fold(
            onSuccess = {
                settings.lastClipSignature = "image:${imageFile.absolutePath}"
                CopyResult.Success
            },
            onFailure = { CopyResult.Failure(it.message ?: it.javaClass.simpleName) }
        )
    }

    /** Records a copy we made into the local history. */
    suspend fun recordCopied(entry: ClipEntry) {
        dao.insert(entry)
        dao.pruneToLimit(settings.historyLimit)
        val retention = settings.retentionDays
        if (retention != SettingsStore.RETENTION_FOREVER) {
            dao.pruneOlderThan(System.currentTimeMillis() - retention * DAY_MS)
        }
    }

    /**
     * Reads the current clipboard while PicClip is in the foreground and
     * records it if it is new. Never call from the background: the system
     * returns nothing without focus by design.
     */
    suspend fun captureForegroundClipboard() {
        val clip = clipboard.primaryClip ?: return
        if (clip.itemCount == 0) return
        val item = clip.getItemAt(0)
        val description = clip.description

        when {
            item.uri != null && hasImageMime(description) -> {
                val signature = "image-uri:${item.uri}"
                if (settings.lastClipSignature != signature) {
                    settings.lastClipSignature = signature
                    dao.insert(
                        ClipEntry(
                            type = ClipEntry.TYPE_IMAGE,
                            content = item.uri.toString(),
                            createdAt = System.currentTimeMillis()
                        )
                    )
                }
            }
            item.text != null -> {
                val text = item.text.toString()
                if (text.isBlank()) return
                val isLink = Patterns.WEB_URL.matcher(text).matches()
                val signature = "text:$text"
                if (settings.lastClipSignature != signature) {
                    settings.lastClipSignature = signature
                    dao.insert(
                        ClipEntry(
                            type = if (isLink) ClipEntry.TYPE_LINK else ClipEntry.TYPE_TEXT,
                            content = text,
                            createdAt = System.currentTimeMillis()
                        )
                    )
                }
            }
        }
        dao.pruneToLimit(settings.historyLimit)
    }

    private fun hasImageMime(description: ClipDescription): Boolean {
        for (i in 0 until description.mimeTypeCount) {
            if (description.getMimeType(i).startsWith("image/")) return true
        }
        return false
    }

    private companion object {
        const val DAY_MS = 24L * 60 * 60 * 1000
    }
}
