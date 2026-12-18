package com.status.saver.data.repository

import android.net.Uri
import android.util.Log
import com.status.saver.core.common.AppError
import com.status.saver.core.common.AppResult
import com.status.saver.core.datastore.PreferencesDataStore
import com.status.saver.data.datasource.MediaStoreDataSource
import com.status.saver.data.datasource.WhatsAppStatusDataSource
import com.status.saver.data.local.dao.SavedMediaDao
import com.status.saver.data.local.entity.SavedMediaEntity
import com.status.saver.domain.model.BulkSaveProgress
import com.status.saver.domain.model.BulkSaveSummary
import com.status.saver.domain.model.FailedSaveItem
import com.status.saver.domain.model.SaveResult
import com.status.saver.domain.model.SavedMediaItem
import com.status.saver.domain.model.StatusItem
import com.status.saver.domain.model.StorageStatus
import com.status.saver.domain.model.WhatsAppSource
import com.status.saver.domain.repository.StatusRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StatusRepositoryImpl @Inject constructor(
    private val whatsAppStatusDataSource: WhatsAppStatusDataSource,
    private val mediaStoreDataSource: MediaStoreDataSource,
    private val savedMediaDao: SavedMediaDao,
    private val preferencesDataStore: PreferencesDataStore
) : StatusRepository {

    companion object {
        private const val TAG = "StatusRepository"
        private const val BULK_CONCURRENCY = 2
    }

    override suspend fun validateAndPersistTreeUri(
        uriString: String,
        source: WhatsAppSource
    ): AppResult<StorageStatus> = withContext(Dispatchers.IO) {
        val uri = runCatching { Uri.parse(uriString) }.getOrNull()
            ?: return@withContext AppResult.Error(AppError.InvalidFolder)

        val persisted = whatsAppStatusDataSource.takePersistablePermission(uri)
        if (!persisted) {
            return@withContext AppResult.Error(AppError.PermissionDenied)
        }

        val status = whatsAppStatusDataSource.inspectStorage(uriString, source)
        if (!status.isStatusesFolderAccessible) {
            return@withContext AppResult.Error(
                if (status.hasPersistedPermission) AppError.StatusesUnavailable else AppError.PermissionRevoked
            )
        }

        preferencesDataStore.setTreeUri(source, uriString)
        preferencesDataStore.setActiveSource(source)
        preferencesDataStore.setOnboardingCompleted(true)
        AppResult.Success(status)
    }

    override suspend fun getStorageStatus(source: WhatsAppSource?): StorageStatus {
        val prefs = preferencesDataStore.preferencesFlow.first()
        val resolvedSource = source ?: prefs.activeSource
        val uriString = when (resolvedSource) {
            WhatsAppSource.WHATSAPP -> prefs.whatsappTreeUri
            WhatsAppSource.WHATSAPP_BUSINESS -> prefs.whatsappBusinessTreeUri
        }
        return whatsAppStatusDataSource.inspectStorage(uriString, resolvedSource)
    }

    override suspend fun scanStatuses(source: WhatsAppSource?): AppResult<List<StatusItem>> =
        withContext(Dispatchers.IO) {
            val prefs = preferencesDataStore.preferencesFlow.first()
            val resolvedSource = source ?: prefs.activeSource
            val uriString = when (resolvedSource) {
                WhatsAppSource.WHATSAPP -> prefs.whatsappTreeUri
                WhatsAppSource.WHATSAPP_BUSINESS -> prefs.whatsappBusinessTreeUri
            }

            when (val result = whatsAppStatusDataSource.scanStatuses(uriString, resolvedSource)) {
                is AppResult.Error -> result
                is AppResult.Success -> {
                    val savedMap = savedMediaDao.getAllOnce().associateBy { it.sourceUri }
                    val enriched = result.data.map { item ->
                        val existing = savedMap[item.sourceUri]
                        if (existing != null) {
                            item.copy(isSaved = true, savedUri = existing.savedUri)
                        } else {
                            item
                        }
                    }
                    AppResult.Success(enriched)
                }
            }
        }

    override suspend fun isDuplicate(item: StatusItem): SavedMediaItem? = withContext(Dispatchers.IO) {
        savedMediaDao.findBySourceUri(item.sourceUri)?.let { entity ->
            if (mediaStoreDataSource.exists(entity.savedUri)) {
                return@withContext entity.toDomain()
            } else {
                savedMediaDao.deleteByIds(listOf(entity.id))
            }
        }
        if (item.sizeBytes > 0L) {
            savedMediaDao.findByMetadata(item.fileName, item.sizeBytes)?.let { entity ->
                if (mediaStoreDataSource.exists(entity.savedUri)) {
                    return@withContext entity.toDomain()
                } else {
                    savedMediaDao.deleteByIds(listOf(entity.id))
                }
            }
        }
        null
    }

    override suspend fun saveStatus(item: StatusItem): AppResult<SaveResult> =
        withContext(Dispatchers.IO) {
            val duplicate = isDuplicate(item)
            if (duplicate != null) {
                return@withContext AppResult.Success(SaveResult(savedItem = duplicate, wasDuplicate = true))
            }

            when (val saveFileResult = mediaStoreDataSource.saveStatusToMediaStore(item)) {
                is AppResult.Error -> saveFileResult
                is AppResult.Success -> {
                    val fileData = saveFileResult.data
                    try {
                        val entity = SavedMediaEntity(
                            sourceUri = item.sourceUri,
                            savedUri = fileData.savedUri,
                            fileName = fileData.fileName,
                            mimeType = item.mimeType,
                            mediaType = item.mediaType.name,
                            sizeBytes = fileData.sizeBytes,
                            savedAt = System.currentTimeMillis(),
                            contentHash = fileData.contentHash,
                            isFavorite = false
                        )
                        val id = savedMediaDao.insert(entity)
                        AppResult.Success(
                            SaveResult(
                                savedItem = entity.copy(id = id).toDomain(),
                                wasDuplicate = false
                            )
                        )
                    } catch (e: Exception) {
                        Log.e(TAG, "Database insert failed after saving media", e)
                        AppResult.Error(AppError.DatabaseError("Saved file, but failed to record it in library.", e))
                    }
                }
            }
        }

    override suspend fun bulkSaveStatuses(
        items: List<StatusItem>,
        onProgress: (BulkSaveProgress) -> Unit
    ): BulkSaveSummary = withContext(Dispatchers.IO) {
        if (items.isEmpty()) {
            return@withContext BulkSaveSummary(0, 0, 0, emptyList())
        }

        val semaphore = Semaphore(BULK_CONCURRENCY)
        val completed = AtomicInteger(0)
        var savedCount = 0
        var skippedCount = 0
        val failed = mutableListOf<FailedSaveItem>()

        for (item in items) {
            semaphore.withPermit {
                onProgress(
                    BulkSaveProgress(
                        completed = completed.get(),
                        total = items.size,
                        currentFileName = item.fileName
                    )
                )
                when (val result = saveStatus(item)) {
                    is AppResult.Success -> {
                        if (result.data.wasDuplicate) skippedCount++ else savedCount++
                    }
                    is AppResult.Error -> {
                        failed.add(FailedSaveItem(item, result.error.userMessage))
                    }
                }
                val done = completed.incrementAndGet()
                onProgress(
                    BulkSaveProgress(
                        completed = done,
                        total = items.size,
                        currentFileName = item.fileName
                    )
                )
            }
        }

        BulkSaveSummary(
            totalRequested = items.size,
            savedCount = savedCount,
            skippedDuplicateCount = skippedCount,
            failedItems = failed
        )
    }

    override fun observeSavedSourceUris(): Flow<Map<String, String>> =
        savedMediaDao.observeAll().map { entities ->
            entities.associate { it.sourceUri to it.savedUri }
        }
}
