package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ClipDao {

    @Query("SELECT * FROM clips ORDER BY isPinned DESC, timestamp DESC")
    fun getAllClips(): Flow<List<ClipItem>>

    @Query("SELECT * FROM clips WHERE content LIKE '%' || :query || '%' OR label LIKE '%' || :query || '%' ORDER BY isPinned DESC, timestamp DESC")
    fun searchClips(query: String): Flow<List<ClipItem>>

    @Query("SELECT * FROM clips WHERE category = :category AND (content LIKE '%' || :query || '%' OR label LIKE '%' || :query || '%') ORDER BY isPinned DESC, timestamp DESC")
    fun searchClipsWithCategory(query: String, category: String): Flow<List<ClipItem>>

    @Query("SELECT * FROM clips WHERE isPinned = 1 AND (content LIKE '%' || :query || '%' OR label LIKE '%' || :query || '%') ORDER BY timestamp DESC")
    fun searchPinnedClips(query: String): Flow<List<ClipItem>>

    @Query("SELECT * FROM clips WHERE category = :category ORDER BY isPinned DESC, timestamp DESC")
    fun getClipsByCategory(category: String): Flow<List<ClipItem>>

    @Query("SELECT * FROM clips WHERE isPinned = 1 ORDER BY timestamp DESC")
    fun getPinnedClips(): Flow<List<ClipItem>>

    @Query("SELECT * FROM clips WHERE content = :content LIMIT 1")
    suspend fun findByContent(content: String): ClipItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClip(clip: ClipItem): Long

    @Update
    suspend fun updateClip(clip: ClipItem)

    @Delete
    suspend fun deleteClip(clip: ClipItem)

    @Query("DELETE FROM clips WHERE id = :id")
    suspend fun deleteClipById(id: Long)

    @Query("DELETE FROM clips WHERE isPinned = 0")
    suspend fun clearUnpinnedClips()

    @Query("DELETE FROM clips")
    suspend fun clearAllClips()

    @Query("UPDATE clips SET copyCount = copyCount + 1, timestamp = :timestamp WHERE id = :id")
    suspend fun recordCopyAction(id: Long, timestamp: Long = System.currentTimeMillis())

    @Query("SELECT COUNT(*) FROM clips")
    fun getClipCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM clips WHERE isPinned = 1")
    fun getPinnedCount(): Flow<Int>
}
