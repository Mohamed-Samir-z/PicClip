package com.picclip.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ClipDao {

    @Query("SELECT * FROM clip_entries ORDER BY pinned DESC, createdAt DESC LIMIT :limit")
    fun observeEntries(limit: Int): Flow<List<ClipEntry>>

    @Insert
    suspend fun insert(entry: ClipEntry): Long

    @Query("UPDATE clip_entries SET pinned = :pinned WHERE id = :id")
    suspend fun setPinned(id: Long, pinned: Boolean)

    @Query("DELETE FROM clip_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM clip_entries")
    suspend fun clearAll()

    /** Keep only the newest :limit unpinned entries; pinned ones are never pruned by this. */
    @Query(
        "DELETE FROM clip_entries WHERE pinned = 0 AND id NOT IN " +
            "(SELECT id FROM clip_entries WHERE pinned = 0 ORDER BY createdAt DESC LIMIT :limit)"
    )
    suspend fun pruneToLimit(limit: Int)

    @Query("DELETE FROM clip_entries WHERE pinned = 0 AND createdAt < :olderThanMs")
    suspend fun pruneOlderThan(olderThanMs: Long)
}
