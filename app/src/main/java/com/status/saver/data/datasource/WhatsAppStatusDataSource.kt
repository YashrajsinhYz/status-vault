package com.status.saver.data.datasource

import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import android.util.Log
import androidx.documentfile.provider.DocumentFile
import com.status.saver.core.common.AppError
import com.status.saver.core.common.AppResult
import com.status.saver.domain.model.MediaType
import com.status.saver.domain.model.StatusItem
import com.status.saver.domain.model.StorageStatus
import com.status.saver.domain.model.WhatsAppSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WhatsAppStatusDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val TAG = "WhatsAppStatusDS"
        private const val STATUSES_DIR_NAME = ".Statuses"
        private val SUPPORTED_IMAGE_EXTENSIONS = setOf("jpg", "jpeg", "png", "webp", "gif", "heic", "heif")
        private val SUPPORTED_VIDEO_EXTENSIONS = setOf("mp4", "3gp", "mkv", "webm", "mov")

        /**
         * Suggests the initial URI hint for Android's ACTION_OPEN_DOCUMENT_TREE picker (API 26+).
         * This is only a convenience hint; the user explicitly grants access via the system picker.
         */
        fun buildInitialPickerUri(source: WhatsAppSource): Uri? {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return null
            val docId = when (source) {
                WhatsAppSource.WHATSAPP -> "primary:Android/media/com.whatsapp/WhatsApp/Media/.Statuses"
                WhatsAppSource.WHATSAPP_BUSINESS -> "primary:Android/media/com.whatsapp.w4b/WhatsApp Business/Media/.Statuses"
            }
            return DocumentsContract.buildDocumentUri(
                "com.android.externalstorage.documents",
                docId
            )
        }
    }

    /**
     * Takes persistable read permission for the user-selected SAF tree URI.
     */
    fun takePersistablePermission(treeUri: Uri): Boolean {
        return try {
            val takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(treeUri, takeFlags)
            true
        } catch (e: SecurityException) {
            Log.w(TAG, "Failed to persist read permission for selected tree URI", e)
            false
        } catch (e: IllegalArgumentException) {
            Log.w(TAG, "Invalid URI when persisting permission", e)
            false
        }
    }

    fun hasPersistedReadPermission(uriString: String?): Boolean {
        if (uriString.isNullOrBlank()) return false
        val targetUri = runCatching { Uri.parse(uriString) }.getOrNull() ?: return false
        return context.contentResolver.persistedUriPermissions.any { permission ->
            permission.uri == targetUri && permission.isReadPermission
        }
    }

    suspend fun inspectStorage(treeUriString: String?, source: WhatsAppSource): StorageStatus =
        withContext(Dispatchers.IO) {
            if (treeUriString.isNullOrBlank()) {
                return@withContext StorageStatus(
                    hasPersistedPermission = false,
                    treeUri = null,
                    statusesFolderUri = null,
                    isStatusesFolderAccessible = false,
                    source = source,
                    displayPath = null,
                    issueMessage = AppError.NoFolderSelected.userMessage
                )
            }

            if (!hasPersistedReadPermission(treeUriString)) {
                return@withContext StorageStatus(
                    hasPersistedPermission = false,
                    treeUri = treeUriString,
                    statusesFolderUri = null,
                    isStatusesFolderAccessible = false,
                    source = source,
                    displayPath = formatDisplayPath(treeUriString),
                    issueMessage = AppError.PermissionRevoked.userMessage
                )
            }

            val treeUri = Uri.parse(treeUriString)
            val rootDoc = try {
                DocumentFile.fromTreeUri(context, treeUri)
            } catch (e: Exception) {
                Log.w(TAG, "Could not open DocumentFile from tree URI", e)
                null
            }

            if (rootDoc == null || !rootDoc.exists() || !rootDoc.canRead()) {
                return@withContext StorageStatus(
                    hasPersistedPermission = true,
                    treeUri = treeUriString,
                    statusesFolderUri = null,
                    isStatusesFolderAccessible = false,
                    source = source,
                    displayPath = formatDisplayPath(treeUriString),
                    issueMessage = AppError.InvalidFolder.userMessage
                )
            }

            val statusesDir = locateStatusesDirectory(rootDoc, source)
            if (statusesDir == null || !statusesDir.canRead()) {
                return@withContext StorageStatus(
                    hasPersistedPermission = true,
                    treeUri = treeUriString,
                    statusesFolderUri = null,
                    isStatusesFolderAccessible = false,
                    source = source,
                    displayPath = formatDisplayPath(treeUriString),
                    issueMessage = AppError.StatusesUnavailable.userMessage
                )
            }

            StorageStatus(
                hasPersistedPermission = true,
                treeUri = treeUriString,
                statusesFolderUri = statusesDir.uri.toString(),
                isStatusesFolderAccessible = true,
                source = source,
                displayPath = formatDisplayPath(statusesDir.uri.toString()),
                issueMessage = null
            )
        }

    suspend fun scanStatuses(treeUriString: String?, source: WhatsAppSource): AppResult<List<StatusItem>> =
        withContext(Dispatchers.IO) {
            if (treeUriString.isNullOrBlank()) {
                return@withContext AppResult.Error(AppError.NoFolderSelected)
            }
            if (!hasPersistedReadPermission(treeUriString)) {
                return@withContext AppResult.Error(AppError.PermissionRevoked)
            }

            val treeUri = runCatching { Uri.parse(treeUriString) }.getOrNull()
                ?: return@withContext AppResult.Error(AppError.InvalidFolder)

            val rootDoc = try {
                DocumentFile.fromTreeUri(context, treeUri)
            } catch (e: SecurityException) {
                Log.w(TAG, "SecurityException accessing granted tree URI", e)
                return@withContext AppResult.Error(AppError.PermissionRevoked)
            } catch (e: Exception) {
                Log.w(TAG, "Error opening tree URI", e)
                return@withContext AppResult.Error(AppError.InvalidFolder)
            }

            if (rootDoc == null || !rootDoc.exists() || !rootDoc.canRead()) {
                return@withContext AppResult.Error(AppError.InvalidFolder)
            }

            val statusesDir = locateStatusesDirectory(rootDoc, source)
                ?: return@withContext AppResult.Error(AppError.StatusesUnavailable)

            if (!statusesDir.canRead()) {
                return@withContext AppResult.Error(AppError.PermissionRevoked)
            }

            try {
                val files = statusesDir.listFiles()
                val items = files.mapNotNull { doc ->
                    if (!doc.isFile) return@mapNotNull null
                    val name = doc.name ?: return@mapNotNull null
                    if (name.startsWith(".") || name.equals("nomedia", ignoreCase = true)) {
                        return@mapNotNull null
                    }
                    val mime = resolveMimeType(doc.type, name) ?: return@mapNotNull null
                    val mediaType = when {
                        mime.startsWith("image/") -> MediaType.IMAGE
                        mime.startsWith("video/") -> MediaType.VIDEO
                        else -> return@mapNotNull null
                    }

                    val sizeBytes = doc.length()
                    val lastModified = doc.lastModified()
                    val durationMs = if (mediaType == MediaType.VIDEO) {
                        extractVideoDurationSafe(doc.uri)
                    } else {
                        0L
                    }

                    StatusItem(
                        sourceUri = doc.uri.toString(),
                        fileName = name,
                        mimeType = mime,
                        mediaType = mediaType,
                        sizeBytes = sizeBytes,
                        lastModified = lastModified,
                        durationMs = durationMs
                    )
                }.sortedByDescending { it.lastModified }

                val uniqueItems = deduplicateStatuses(items)
                AppResult.Success(uniqueItems)
            } catch (e: SecurityException) {
                Log.w(TAG, "Permission revoked during status scan", e)
                AppResult.Error(AppError.PermissionRevoked)
            } catch (e: Exception) {
                Log.e(TAG, "Unexpected error scanning statuses", e)
                AppResult.Error(AppError.Unknown("Could not read statuses from the selected folder.", e))
            }
        }

    /**
     * Traverses a user-granted document tree to find `.Statuses`.
     * Handles the user selecting:
     * - `.Statuses` directly
     * - `Media`
     * - `WhatsApp` or `WhatsApp Business`
     * - `com.whatsapp` or `com.whatsapp.w4b`
     * - `Android/media`
     */
    private fun locateStatusesDirectory(root: DocumentFile, source: WhatsAppSource): DocumentFile? {
        val rootName = root.name ?: ""
        if (rootName.equals(STATUSES_DIR_NAME, ignoreCase = true) && root.isDirectory) {
            return root
        }

        // Direct child `.Statuses`
        root.findFile(STATUSES_DIR_NAME)?.takeIf { it.isDirectory }?.let { return it }

        val candidatePaths = when (source) {
            WhatsAppSource.WHATSAPP -> listOf(
                listOf("Media", STATUSES_DIR_NAME),
                listOf("WhatsApp", "Media", STATUSES_DIR_NAME),
                listOf("com.whatsapp", "WhatsApp", "Media", STATUSES_DIR_NAME),
                listOf("media", "com.whatsapp", "WhatsApp", "Media", STATUSES_DIR_NAME)
            )
            WhatsAppSource.WHATSAPP_BUSINESS -> listOf(
                listOf("Media", STATUSES_DIR_NAME),
                listOf("WhatsApp Business", "Media", STATUSES_DIR_NAME),
                listOf("com.whatsapp.w4b", "WhatsApp Business", "Media", STATUSES_DIR_NAME),
                listOf("media", "com.whatsapp.w4b", "WhatsApp Business", "Media", STATUSES_DIR_NAME)
            )
        }

        for (path in candidatePaths) {
            var current: DocumentFile? = root
            for (segment in path) {
                current = current?.findFile(segment)
                if (current == null || !current.isDirectory) break
            }
            if (current != null && current.isDirectory) {
                return current
            }
        }
        return null
    }

    private fun resolveMimeType(reportedMime: String?, fileName: String): String? {
        if (!reportedMime.isNullOrBlank() &&
            (reportedMime.startsWith("image/") || reportedMime.startsWith("video/"))
        ) {
            return reportedMime
        }
        val ext = fileName.substringAfterLast('.', "").lowercase(Locale.US)
        return when {
            ext in SUPPORTED_IMAGE_EXTENSIONS -> when (ext) {
                "jpg", "jpeg" -> "image/jpeg"
                "png" -> "image/png"
                "webp" -> "image/webp"
                "gif" -> "image/gif"
                "heic" -> "image/heic"
                "heif" -> "image/heif"
                else -> "image/*"
            }
            ext in SUPPORTED_VIDEO_EXTENSIONS -> when (ext) {
                "mp4" -> "video/mp4"
                "3gp" -> "video/3gpp"
                "mkv" -> "video/x-matroska"
                "webm" -> "video/webm"
                "mov" -> "video/quicktime"
                else -> "video/*"
            }
            else -> null
        }
    }

    private fun deduplicateStatuses(items: List<StatusItem>): List<StatusItem> {
        if (items.size <= 1) return items

        val sizeCounts = items.groupingBy { it.mediaType to it.sizeBytes }.eachCount()
        val seenUris = HashSet<String>(items.size)
        val seenFingerprints = HashSet<String>()
        val unique = ArrayList<StatusItem>(items.size)

        for (item in items) {
            if (!seenUris.add(item.sourceUri)) continue

            val count = sizeCounts[item.mediaType to item.sizeBytes] ?: 1
            if (count <= 1 || item.sizeBytes <= 0L) {
                unique.add(item)
                continue
            }

            val fingerprint = computeFastFingerprint(item)
            if (seenFingerprints.add(fingerprint)) {
                unique.add(item)
            }
        }
        return unique
    }

    /**
     * Computes a bounded-IO SHA-256 fingerprint (first 128 KB + size) only when
     * multiple files share the exact same mediaType and byte size.
     */
    private fun computeFastFingerprint(item: StatusItem): String {
        val uri = runCatching { Uri.parse(item.sourceUri) }.getOrNull()
            ?: return "${item.mediaType}:${item.sizeBytes}:${item.fileName}"
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            val buffer = ByteArray(16 * 1024)
            var remaining = 128 * 1024
            context.contentResolver.openInputStream(uri)?.use { input ->
                while (remaining > 0) {
                    val read = input.read(buffer, 0, minOf(buffer.size, remaining))
                    if (read <= 0) break
                    digest.update(buffer, 0, read)
                    remaining -= read
                }
            }
            val hex = digest.digest().joinToString("") { "%02x".format(it) }
            "${item.mediaType}:${item.sizeBytes}:$hex"
        } catch (_: Exception) {
            "${item.mediaType}:${item.sizeBytes}:${item.fileName}"
        }
    }

    private fun extractVideoDurationSafe(uri: Uri): Long {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
        } catch (_: Exception) {
            0L
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun formatDisplayPath(uriString: String): String {
        val decoded = Uri.decode(uriString)
        val marker = "primary:"
        return if (decoded.contains(marker)) {
            decoded.substringAfter(marker).substringBefore("/document/").trimEnd('/')
        } else {
            decoded.substringAfterLast("/tree/").substringBefore("/document/")
        }
    }
}
