package com.status.saver.data.repository

import android.util.Log
import com.status.saver.core.common.AppError
import com.status.saver.core.common.AppResult
import com.status.saver.core.datastore.PreferencesDataStore
import com.status.saver.data.datasource.MediaStoreDataSource
import com.status.saver.data.local.dao.CollectionDao
import com.status.saver.data.local.dao.SavedMediaDao
import com.status.saver.data.local.entity.CollectionEntity
import com.status.saver.data.local.entity.CollectionMediaCrossRef
import com.status.saver.domain.model.MediaCollection
import com.status.saver.domain.model.SavedMediaItem
import com.status.saver.domain.model.SortOrder
import com.status.saver.domain.model.ThemeMode
import com.status.saver.domain.model.UserPreferences
import com.status.saver.domain.model.WhatsAppSource
import com.status.saver.domain.repository.CollectionRepository
import com.status.saver.domain.repository.PreferencesRepository
import com.status.saver.domain.repository.SavedMediaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SavedMediaRepositoryImpl @Inject constructor(
    private val savedMediaDao: SavedMediaDao,
    private val collectionDao: CollectionDao,
    private val mediaStoreDataSource: MediaStoreDataSource
) : SavedMediaRepository {

    companion object {
        private const val TAG = "SavedMediaRepository"
    }

    override fun observeSavedMedia(): Flow<List<SavedMediaItem>> =
        savedMediaDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeFavorites(): Flow<List<SavedMediaItem>> =
        savedMediaDao.observeFavorites().map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: Long): SavedMediaItem? =
        savedMediaDao.getById(id)?.toDomain()

    override suspend fun toggleFavorite(id: Long, isFavorite: Boolean): AppResult<Unit> =
        withContext(Dispatchers.IO) {
            try {
                savedMediaDao.updateFavorite(id, isFavorite)
                AppResult.Success(Unit)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to update favorite status", e)
                AppResult.Error(AppError.DatabaseError("Could not update favorite status.", e))
            }
        }

    override suspend fun deleteSavedMedia(
        items: List<SavedMediaItem>,
        deletePhysicalFile: Boolean
    ): AppResult<Int> = withContext(Dispatchers.IO) {
        if (items.isEmpty()) return@withContext AppResult.Success(0)
        try {
            if (deletePhysicalFile) {
                items.forEach { item ->
                    mediaStoreDataSource.deleteUri(item.savedUri)
                }
            }
            val ids = items.map { it.id }
            collectionDao.deleteCrossRefsForMediaIds(ids)
            val deleted = savedMediaDao.deleteByIds(ids)
            AppResult.Success(deleted)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete saved media", e)
            AppResult.Error(AppError.DatabaseError("Could not delete selected items.", e))
        }
    }

    override suspend fun pruneStaleRecords(): Int = withContext(Dispatchers.IO) {
        val all = savedMediaDao.getAllOnce()
        val staleIds = all.filter { !mediaStoreDataSource.exists(it.savedUri) }.map { it.id }
        if (staleIds.isNotEmpty()) {
            collectionDao.deleteCrossRefsForMediaIds(staleIds)
            savedMediaDao.deleteByIds(staleIds)
        }
        staleIds.size
    }

    override suspend fun getTotalSavedSizeBytes(): Long = withContext(Dispatchers.IO) {
        savedMediaDao.getTotalSizeBytes()
    }
}

@Singleton
class CollectionRepositoryImpl @Inject constructor(
    private val collectionDao: CollectionDao
) : CollectionRepository {

    companion object {
        private const val TAG = "CollectionRepository"
    }

    override fun observeCollections(): Flow<List<MediaCollection>> =
        collectionDao.observeCollectionsWithStats().map { list -> list.map { it.toDomain() } }

    override fun observeMediaInCollection(collectionId: Long): Flow<List<SavedMediaItem>> =
        collectionDao.observeMediaInCollection(collectionId).map { list -> list.map { it.toDomain() } }

    override suspend fun createCollection(name: String): AppResult<Long> = withContext(Dispatchers.IO) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            return@withContext AppResult.Error(AppError.Unknown("Collection name cannot be empty."))
        }
        try {
            val id = collectionDao.insertCollection(
                CollectionEntity(
                    name = trimmed,
                    createdAt = System.currentTimeMillis()
                )
            )
            AppResult.Success(id)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create collection", e)
            AppResult.Error(AppError.DatabaseError("Could not create collection.", e))
        }
    }

    override suspend fun renameCollection(collectionId: Long, newName: String): AppResult<Unit> =
        withContext(Dispatchers.IO) {
            val trimmed = newName.trim()
            if (trimmed.isEmpty()) {
                return@withContext AppResult.Error(AppError.Unknown("Collection name cannot be empty."))
            }
            try {
                collectionDao.renameCollection(collectionId, trimmed)
                AppResult.Success(Unit)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to rename collection", e)
                AppResult.Error(AppError.DatabaseError("Could not rename collection.", e))
            }
        }

    override suspend fun deleteCollection(collectionId: Long): AppResult<Unit> =
        withContext(Dispatchers.IO) {
            try {
                // Deleting a collection NEVER deletes underlying saved media files
                collectionDao.deleteCrossRefsForCollection(collectionId)
                collectionDao.deleteCollection(collectionId)
                AppResult.Success(Unit)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to delete collection", e)
                AppResult.Error(AppError.DatabaseError("Could not delete collection.", e))
            }
        }

    override suspend fun addMediaToCollection(collectionId: Long, mediaIds: List<Long>): AppResult<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val now = System.currentTimeMillis()
                val refs = mediaIds.map { mediaId ->
                    CollectionMediaCrossRef(
                        collectionId = collectionId,
                        mediaId = mediaId,
                        addedAt = now
                    )
                }
                collectionDao.addMediaCrossRefs(refs)
                AppResult.Success(Unit)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to add media to collection", e)
                AppResult.Error(AppError.DatabaseError("Could not add media to collection.", e))
            }
        }

    override suspend fun removeMediaFromCollection(collectionId: Long, mediaId: Long): AppResult<Unit> =
        withContext(Dispatchers.IO) {
            try {
                collectionDao.removeMediaCrossRef(collectionId, mediaId)
                AppResult.Success(Unit)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to remove media from collection", e)
                AppResult.Error(AppError.DatabaseError("Could not remove media from collection.", e))
            }
        }
}

@Singleton
class PreferencesRepositoryImpl @Inject constructor(
    private val dataStore: PreferencesDataStore
) : PreferencesRepository {
    override val preferencesFlow: Flow<UserPreferences> = dataStore.preferencesFlow
    override suspend fun setThemeMode(mode: ThemeMode) = dataStore.setThemeMode(mode)
    override suspend fun setDefaultSortOrder(order: SortOrder) = dataStore.setDefaultSortOrder(order)
    override suspend fun setActiveSource(source: WhatsAppSource) = dataStore.setActiveSource(source)
    override suspend fun setTreeUri(source: WhatsAppSource, uriString: String?) = dataStore.setTreeUri(source, uriString)
    override suspend fun setOnboardingCompleted(completed: Boolean) = dataStore.setOnboardingCompleted(completed)
    override suspend fun setPreferredLanguage(language: String) = dataStore.setPreferredLanguage(language)
}
