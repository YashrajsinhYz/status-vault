package com.status.saver.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.status.saver.data.local.entity.CollectionEntity
import com.status.saver.data.local.entity.CollectionMediaCrossRef
import com.status.saver.data.local.entity.SavedMediaEntity
import kotlinx.coroutines.flow.Flow

data class CollectionWithStats(
    val id: Long,
    val name: String,
    val coverMediaId: Long?,
    val coverMediaUri: String?,
    val mediaCount: Int,
    val createdAt: Long
)

@Dao
interface CollectionDao {
    @Query(
        """
        SELECT c.id,
               c.name,
               c.coverMediaId,
               COALESCE(
                   (SELECT sm.savedUri FROM saved_media sm WHERE sm.id = c.coverMediaId LIMIT 1),
                   (SELECT sm2.savedUri FROM saved_media sm2
                    INNER JOIN collection_media_cross_ref ref2 ON ref2.mediaId = sm2.id
                    WHERE ref2.collectionId = c.id
                    ORDER BY ref2.addedAt DESC LIMIT 1)
               ) AS coverMediaUri,
               (SELECT COUNT(*) FROM collection_media_cross_ref ref WHERE ref.collectionId = c.id) AS mediaCount,
               c.createdAt
        FROM collections c
        ORDER BY c.createdAt DESC
        """
    )
    fun observeCollectionsWithStats(): Flow<List<CollectionWithStats>>

    @Query(
        """
        SELECT sm.* FROM saved_media sm
        INNER JOIN collection_media_cross_ref ref ON ref.mediaId = sm.id
        WHERE ref.collectionId = :collectionId
        ORDER BY ref.addedAt DESC
        """
    )
    fun observeMediaInCollection(collectionId: Long): Flow<List<SavedMediaEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCollection(collection: CollectionEntity): Long

    @Query("UPDATE collections SET name = :newName WHERE id = :collectionId")
    suspend fun renameCollection(collectionId: Long, newName: String)

    @Query("UPDATE collections SET coverMediaId = :coverMediaId WHERE id = :collectionId")
    suspend fun updateCoverMedia(collectionId: Long, coverMediaId: Long?)

    @Query("DELETE FROM collection_media_cross_ref WHERE collectionId = :collectionId")
    suspend fun deleteCrossRefsForCollection(collectionId: Long)

    @Query("DELETE FROM collection_media_cross_ref WHERE mediaId IN (:mediaIds)")
    suspend fun deleteCrossRefsForMediaIds(mediaIds: List<Long>)

    @Query("DELETE FROM collections WHERE id = :collectionId")
    suspend fun deleteCollection(collectionId: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addMediaCrossRefs(refs: List<CollectionMediaCrossRef>)

    @Query("DELETE FROM collection_media_cross_ref WHERE collectionId = :collectionId AND mediaId = :mediaId")
    suspend fun removeMediaCrossRef(collectionId: Long, mediaId: Long)
}
