package com.status.saver.domain.repository

import com.status.saver.core.common.AppResult
import com.status.saver.domain.model.BulkSaveProgress
import com.status.saver.domain.model.BulkSaveSummary
import com.status.saver.domain.model.SaveResult
import com.status.saver.domain.model.SavedMediaItem
import com.status.saver.domain.model.StatusItem
import com.status.saver.domain.model.StorageStatus
import com.status.saver.domain.model.WhatsAppSource
import kotlinx.coroutines.flow.Flow

interface StatusRepository {
    suspend fun validateAndPersistTreeUri(uriString: String, source: WhatsAppSource): AppResult<StorageStatus>
    suspend fun getStorageStatus(source: WhatsAppSource? = null): StorageStatus
    suspend fun scanStatuses(source: WhatsAppSource? = null): AppResult<List<StatusItem>>
    suspend fun saveStatus(item: StatusItem): AppResult<SaveResult>
    suspend fun bulkSaveStatuses(
        items: List<StatusItem>,
        onProgress: (BulkSaveProgress) -> Unit = {}
    ): BulkSaveSummary
    suspend fun isDuplicate(item: StatusItem): SavedMediaItem?
    fun observeSavedSourceUris(): Flow<Map<String, String>>
}
