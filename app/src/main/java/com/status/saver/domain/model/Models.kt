package com.status.saver.domain.model

data class StatusItem(
    val sourceUri: String,
    val fileName: String,
    val mimeType: String,
    val mediaType: MediaType,
    val sizeBytes: Long,
    val lastModified: Long,
    val durationMs: Long = 0L,
    val isSaved: Boolean = false,
    val savedUri: String? = null
)

data class SavedMediaItem(
    val id: Long,
    val sourceUri: String,
    val savedUri: String,
    val fileName: String,
    val mimeType: String,
    val mediaType: MediaType,
    val sizeBytes: Long,
    val savedAt: Long,
    val contentHash: String? = null,
    val isFavorite: Boolean = false
)

data class MediaCollection(
    val id: Long,
    val name: String,
    val coverMediaUri: String?,
    val coverMediaId: Long?,
    val mediaCount: Int,
    val createdAt: Long
)

data class SaveResult(
    val savedItem: SavedMediaItem,
    val wasDuplicate: Boolean = false
)

data class BulkSaveSummary(
    val totalRequested: Int,
    val savedCount: Int,
    val skippedDuplicateCount: Int,
    val failedItems: List<FailedSaveItem>
) {
    val failedCount: Int get() = failedItems.size
}

data class FailedSaveItem(
    val status: StatusItem,
    val reason: String
)

data class BulkSaveProgress(
    val completed: Int,
    val total: Int,
    val currentFileName: String
)

data class StorageStatus(
    val hasPersistedPermission: Boolean,
    val treeUri: String?,
    val statusesFolderUri: String?,
    val isStatusesFolderAccessible: Boolean,
    val source: WhatsAppSource,
    val displayPath: String?,
    val issueMessage: String? = null
)

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val defaultSortOrder: SortOrder = SortOrder.NEWEST,
    val whatsappTreeUri: String? = null,
    val whatsappBusinessTreeUri: String? = null,
    val activeSource: WhatsAppSource = WhatsAppSource.WHATSAPP,
    val onboardingCompleted: Boolean = false,
    val preferredLanguage: String = "System"
)
