package com.status.saver.data.repository

import com.status.saver.data.local.dao.CollectionWithStats
import com.status.saver.data.local.entity.SavedMediaEntity
import com.status.saver.domain.model.MediaCollection
import com.status.saver.domain.model.MediaType
import com.status.saver.domain.model.SavedMediaItem

fun SavedMediaEntity.toDomain(): SavedMediaItem = SavedMediaItem(
    id = id,
    sourceUri = sourceUri,
    savedUri = savedUri,
    fileName = fileName,
    mimeType = mimeType,
    mediaType = runCatching { MediaType.valueOf(mediaType) }.getOrDefault(MediaType.IMAGE),
    sizeBytes = sizeBytes,
    savedAt = savedAt,
    contentHash = contentHash,
    isFavorite = isFavorite
)

fun CollectionWithStats.toDomain(): MediaCollection = MediaCollection(
    id = id,
    name = name,
    coverMediaUri = coverMediaUri,
    coverMediaId = coverMediaId,
    mediaCount = mediaCount,
    createdAt = createdAt
)
