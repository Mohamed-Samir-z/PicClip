package com.picclip.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "clip_entries")
data class ClipEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    /** Text content for TEXT/LINK entries; absolute file path for IMAGE entries. */
    val content: String,
    val createdAt: Long,
    val pinned: Boolean = false
) {
    companion object {
        const val TYPE_TEXT = "text"
        const val TYPE_LINK = "link"
        const val TYPE_IMAGE = "image"
    }
}
