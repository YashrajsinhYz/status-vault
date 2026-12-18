package com.status.saver.data.repository

import com.status.saver.core.common.AppError
import com.status.saver.core.common.AppResult
import com.status.saver.core.datastore.PreferencesDataStore
import com.status.saver.data.datasource.MediaStoreDataSource
import com.status.saver.data.datasource.SavedMediaFileResult
import com.status.saver.data.datasource.WhatsAppStatusDataSource
import com.status.saver.data.local.dao.SavedMediaDao
import com.status.saver.data.local.entity.SavedMediaEntity
import com.status.saver.domain.model.MediaType
import com.status.saver.domain.model.StatusItem
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class StatusRepositoryImplTest {

    private lateinit var whatsAppStatusDataSource: WhatsAppStatusDataSource
    private lateinit var mediaStoreDataSource: MediaStoreDataSource
    private lateinit var savedMediaDao: SavedMediaDao
    private lateinit var preferencesDataStore: PreferencesDataStore
    private lateinit var repository: StatusRepositoryImpl

    private val sampleStatus = StatusItem(
        sourceUri = "content://com.android.externalstorage.documents/tree/primary/document/status_1.jpg",
        fileName = "status_1.jpg",
        mimeType = "image/jpeg",
        mediaType = MediaType.IMAGE,
        sizeBytes = 2048L,
        lastModified = 1_700_000_000_000L
    )

    @Before
    fun setUp() {
        whatsAppStatusDataSource = mockk()
        mediaStoreDataSource = mockk()
        savedMediaDao = mockk()
        preferencesDataStore = mockk(relaxed = true)

        repository = StatusRepositoryImpl(
            whatsAppStatusDataSource = whatsAppStatusDataSource,
            mediaStoreDataSource = mediaStoreDataSource,
            savedMediaDao = savedMediaDao,
            preferencesDataStore = preferencesDataStore
        )
    }

    @Test
    fun saveStatus_returnsDuplicateWithoutCopying_whenExistingFileStillExists() = runTest {
        val existing = SavedMediaEntity(
            id = 42L,
            sourceUri = sampleStatus.sourceUri,
            savedUri = "content://media/external/images/media/42",
            fileName = sampleStatus.fileName,
            mimeType = sampleStatus.mimeType,
            mediaType = "IMAGE",
            sizeBytes = sampleStatus.sizeBytes,
            savedAt = 1_700_000_000_000L
        )
        coEvery { savedMediaDao.findBySourceUri(sampleStatus.sourceUri) } returns existing
        coEvery { mediaStoreDataSource.exists(existing.savedUri) } returns true

        val result = repository.saveStatus(sampleStatus)

        assertTrue(result is AppResult.Success)
        val saveResult = (result as AppResult.Success).data
        assertTrue(saveResult.wasDuplicate)
        assertEquals(42L, saveResult.savedItem.id)
        coVerify(exactly = 0) { mediaStoreDataSource.saveStatusToMediaStore(any()) }
    }

    @Test
    fun saveStatus_copiesAndInserts_whenNotDuplicate() = runTest {
        coEvery { savedMediaDao.findBySourceUri(sampleStatus.sourceUri) } returns null
        coEvery { savedMediaDao.findByMetadata(sampleStatus.fileName, sampleStatus.sizeBytes) } returns null
        coEvery { mediaStoreDataSource.saveStatusToMediaStore(sampleStatus) } returns AppResult.Success(
            SavedMediaFileResult(
                savedUri = "content://media/external/images/media/99",
                fileName = sampleStatus.fileName,
                sizeBytes = sampleStatus.sizeBytes,
                contentHash = "abc123"
            )
        )
        coEvery { savedMediaDao.insert(any()) } returns 99L

        val result = repository.saveStatus(sampleStatus)

        assertTrue(result is AppResult.Success)
        val saveResult = (result as AppResult.Success).data
        assertFalse(saveResult.wasDuplicate)
        assertEquals(99L, saveResult.savedItem.id)
        coVerify(exactly = 1) { savedMediaDao.insert(any()) }
    }

    @Test
    fun bulkSaveStatuses_tracksSavedSkippedAndFailedCounts() = runTest {
        val dupStatus = sampleStatus.copy(sourceUri = "uri://dup", fileName = "dup.jpg")
        val okStatus = sampleStatus.copy(sourceUri = "uri://ok", fileName = "ok.jpg")
        val failStatus = sampleStatus.copy(sourceUri = "uri://fail", fileName = "fail.jpg")

        val existingEntity = SavedMediaEntity(
            id = 1L,
            sourceUri = dupStatus.sourceUri,
            savedUri = "content://media/1",
            fileName = dupStatus.fileName,
            mimeType = "image/jpeg",
            mediaType = "IMAGE",
            sizeBytes = dupStatus.sizeBytes,
            savedAt = 1_000L
        )

        coEvery { savedMediaDao.findBySourceUri("uri://dup") } returns existingEntity
        coEvery { mediaStoreDataSource.exists("content://media/1") } returns true

        coEvery { savedMediaDao.findBySourceUri("uri://ok") } returns null
        coEvery { savedMediaDao.findByMetadata("ok.jpg", any()) } returns null
        coEvery { mediaStoreDataSource.saveStatusToMediaStore(okStatus) } returns AppResult.Success(
            SavedMediaFileResult("content://media/2", "ok.jpg", 2048L, "hash")
        )
        coEvery { savedMediaDao.insert(any()) } returns 2L

        coEvery { savedMediaDao.findBySourceUri("uri://fail") } returns null
        coEvery { savedMediaDao.findByMetadata("fail.jpg", any()) } returns null
        coEvery { mediaStoreDataSource.saveStatusToMediaStore(failStatus) } returns
            AppResult.Error(AppError.InsufficientStorage)

        val summary = repository.bulkSaveStatuses(listOf(dupStatus, okStatus, failStatus))

        assertEquals(3, summary.totalRequested)
        assertEquals(1, summary.savedCount)
        assertEquals(1, summary.skippedDuplicateCount)
        assertEquals(1, summary.failedCount)
    }
}
