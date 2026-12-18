package com.status.saver.domain.repository

import com.status.saver.core.common.AppResult
import com.status.saver.domain.model.MediaCollection
import com.status.saver.domain.model.SavedMediaItem
import com.status.saver.domain.model.SortOrder
import com.status.saver.domain.model.ThemeMode
import com.status.saver.domain.model.UserPreferences
import com.status.saver.domain.model.WhatsAppSource
import kotlinx.coroutines.flow.Flow

interface SavedMediaRepository {
    fun observeSavedMedia(): Flow<List<SavedMediaItem>>
    fun observeFavorites(): Flow<List<SavedMediaItem>>
    suspend fun getById(id: Long): SavedMediaItem?
    suspend fun toggleFavorite(id: Long, isFavorite: Boolean): AppResult<Unit>
    suspend fun deleteSavedMedia(items: List<SavedMediaItem>, deletePhysicalFile: Boolean = true): AppResult<Int>
    suspend fun pruneStaleRecords(): Int
    suspend fun getTotalSavedSizeBytes(): Long
}

interface CollectionRepository {
    fun observeCollections(): Flow<List<MediaCollection>>
    fun observeMediaInCollection(collectionId: Long): Flow<List<SavedMediaItem>>
    suspend fun createCollection(name: String): AppResult<Long>
    suspend fun renameCollection(collectionId: Long, newName: String): AppResult<Unit>
    suspend fun deleteCollection(collectionId: Long): AppResult<Unit>
    suspend fun addMediaToCollection(collectionId: Long, mediaIds: List<Long>): AppResult<Unit>
    suspend fun removeMediaFromCollection(collectionId: Long, mediaId: Long): AppResult<Unit>
}

interface PreferencesRepository {
    val preferencesFlow: Flow<UserPreferences>
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setDefaultSortOrder(order: SortOrder)
    suspend fun setActiveSource(source: WhatsAppSource)
    suspend fun setTreeUri(source: WhatsAppSource, uriString: String?)
    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun setPreferredLanguage(language: String)
}
