package com.status.saver.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "saved_media",
    indices = [
        Index(value = ["sourceUri"]),
        Index(value = ["savedUri"], unique = true),
        Index(value = ["contentHash"])
    ]
)
data class SavedMediaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val sourceUri: String,
    val savedUri: String,
    val fileName: String,
    val mimeType: String,
    val mediaType: String,
    val sizeBytes: Long,
    val savedAt: Long,
    val contentHash: String? = null,
    val isFavorite: Boolean = false
)

@Entity(tableName = "collections")
data class CollectionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val coverMediaId: Long? = null,
    val createdAt: Long
)

@Entity(
    tableName = "collection_media_cross_ref",
    primaryKeys = ["collectionId", "mediaId"],
    indices = [
        Index(value = ["mediaId"])
    ]
)
data class CollectionMediaCrossRef(
    val collectionId: Long,
    val mediaId: Long,
    val addedAt: Long
)
