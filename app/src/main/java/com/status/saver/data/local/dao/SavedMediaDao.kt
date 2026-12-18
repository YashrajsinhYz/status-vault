package com.status.saver.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.status.saver.data.local.entity.SavedMediaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedMediaDao {
    @Query("SELECT * FROM saved_media ORDER BY savedAt DESC")
    fun observeAll(): Flow<List<SavedMediaEntity>>

    @Query("SELECT * FROM saved_media WHERE isFavorite = 1 ORDER BY savedAt DESC")
    fun observeFavorites(): Flow<List<SavedMediaEntity>>

    @Query("SELECT * FROM saved_media")
    suspend fun getAllOnce(): List<SavedMediaEntity>

    @Query("SELECT * FROM saved_media WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): SavedMediaEntity?

    @Query("SELECT * FROM saved_media WHERE sourceUri = :sourceUri LIMIT 1")
    suspend fun findBySourceUri(sourceUri: String): SavedMediaEntity?

    @Query("SELECT * FROM saved_media WHERE fileName = :fileName AND sizeBytes = :sizeBytes LIMIT 1")
    suspend fun findByMetadata(fileName: String, sizeBytes: Long): SavedMediaEntity?

    @Query("SELECT * FROM saved_media WHERE contentHash = :hash LIMIT 1")
    suspend fun findByHash(hash: String): SavedMediaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SavedMediaEntity): Long

    @Query("UPDATE saved_media SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Long, isFavorite: Boolean)

    @Query("DELETE FROM saved_media WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>): Int

    @Query("SELECT COALESCE(SUM(sizeBytes), 0) FROM saved_media")
    suspend fun getTotalSizeBytes(): Long
}
