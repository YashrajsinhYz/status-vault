package com.status.saver.domain.usecase

import com.status.saver.core.common.AppResult
import com.status.saver.domain.model.BulkSaveProgress
import com.status.saver.domain.model.BulkSaveSummary
import com.status.saver.domain.model.SaveResult
import com.status.saver.domain.model.SavedMediaItem
import com.status.saver.domain.model.StatusItem
import com.status.saver.domain.model.WhatsAppSource
import com.status.saver.domain.repository.SavedMediaRepository
import com.status.saver.domain.repository.StatusRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ScanStatuses @Inject constructor(
    private val statusRepository: StatusRepository
) {
    suspend operator fun invoke(source: WhatsAppSource? = null): AppResult<List<StatusItem>> =
        statusRepository.scanStatuses(source)
}

class SaveStatus @Inject constructor(
    private val statusRepository: StatusRepository
) {
    suspend operator fun invoke(item: StatusItem): AppResult<SaveResult> =
        statusRepository.saveStatus(item)
}

class BulkSaveStatuses @Inject constructor(
    private val statusRepository: StatusRepository
) {
    suspend operator fun invoke(
        items: List<StatusItem>,
        onProgress: (BulkSaveProgress) -> Unit = {}
    ): BulkSaveSummary = statusRepository.bulkSaveStatuses(items, onProgress)
}

class DetectDuplicates @Inject constructor(
    private val statusRepository: StatusRepository
) {
    suspend operator fun invoke(item: StatusItem): SavedMediaItem? =
        statusRepository.isDuplicate(item)
}

class GetSavedMedia @Inject constructor(
    private val savedMediaRepository: SavedMediaRepository
) {
    operator fun invoke(): Flow<List<SavedMediaItem>> =
        savedMediaRepository.observeSavedMedia()
}

class DeleteSavedMedia @Inject constructor(
    private val savedMediaRepository: SavedMediaRepository
) {
    suspend operator fun invoke(
        items: List<SavedMediaItem>,
        deletePhysicalFile: Boolean = true
    ): AppResult<Int> = savedMediaRepository.deleteSavedMedia(items, deletePhysicalFile)
}
