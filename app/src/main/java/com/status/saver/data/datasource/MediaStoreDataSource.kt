package com.status.saver.data.datasource

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import com.status.saver.core.common.AppError
import com.status.saver.core.common.AppResult
import com.status.saver.domain.model.MediaType
import com.status.saver.domain.model.StatusItem
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

data class SavedMediaFileResult(
    val savedUri: String,
    val fileName: String,
    val sizeBytes: Long,
    val contentHash: String?
)

@Singleton
class MediaStoreDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val TAG = "MediaStoreDS"
        private const val BUFFER_SIZE = 16 * 1024
        const val IMAGES_RELATIVE_PATH = "Pictures/StatusVault/Images/"
        const val VIDEOS_RELATIVE_PATH = "Movies/StatusVault/Videos/"
        private const val MAX_HASH_BYTES = 15L * 1024L * 1024L // Hash only up to 15 MB to keep IO responsive
    }

    suspend fun saveStatusToMediaStore(status: StatusItem): AppResult<SavedMediaFileResult> =
        withContext(Dispatchers.IO) {
            val sourceUri = runCatching { Uri.parse(status.sourceUri) }.getOrNull()
                ?: return@withContext AppResult.Error(AppError.SourceUnavailable())

            val resolver = context.contentResolver
            val isVideo = status.mediaType == MediaType.VIDEO
            val collectionUri = if (isVideo) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                } else {
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                }
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                } else {
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                }
            }

            val safeFileName = sanitizeFileName(status.fileName, status.mimeType)
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, safeFileName)
                put(MediaStore.MediaColumns.MIME_TYPE, status.mimeType)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val relativePath = if (isVideo) VIDEOS_RELATIVE_PATH else IMAGES_RELATIVE_PATH
                    put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath)
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                } else {
                    val dirType = if (isVideo) Environment.DIRECTORY_MOVIES else Environment.DIRECTORY_PICTURES
                    val subDir = if (isVideo) "StatusVault/Videos" else "StatusVault/Images"
                    val targetDir = java.io.File(
                        Environment.getExternalStoragePublicDirectory(dirType),
                        subDir
                    )
                    if (!targetDir.exists()) targetDir.mkdirs()
                    @Suppress("DEPRECATION")
                    put(MediaStore.MediaColumns.DATA, java.io.File(targetDir, safeFileName).absolutePath)
                }
            }

            var destinationUri: Uri? = null
            try {
                destinationUri = resolver.insert(collectionUri, values)
                    ?: return@withContext AppResult.Error(AppError.SaveFailed("Failed to create MediaStore record."))

                val shouldHash = status.sizeBytes in 1..MAX_HASH_BYTES
                val digest = if (shouldHash) MessageDigest.getInstance("SHA-256") else null
                var totalCopied = 0L

                val inputStream = resolver.openInputStream(sourceUri)
                    ?: throw IOException("Source status stream could not be opened.")

                inputStream.use { input ->
                    val outputStream = resolver.openOutputStream(destinationUri)
                        ?: throw IOException("Destination MediaStore stream could not be opened.")

                    outputStream.use { output ->
                        val buffer = ByteArray(BUFFER_SIZE)
                        while (true) {
                            val bytesRead = input.read(buffer)
                            if (bytesRead <= 0) break
                            output.write(buffer, 0, bytesRead)
                            digest?.update(buffer, 0, bytesRead)
                            totalCopied += bytesRead
                        }
                        output.flush()
                    }
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val completeValues = ContentValues().apply {
                        put(MediaStore.MediaColumns.IS_PENDING, 0)
                    }
                    resolver.update(destinationUri, completeValues, null, null)
                }

                val hashHex = digest?.digest()?.joinToString("") { "%02x".format(it) }
                AppResult.Success(
                    SavedMediaFileResult(
                        savedUri = destinationUri.toString(),
                        fileName = safeFileName,
                        sizeBytes = if (totalCopied > 0L) totalCopied else status.sizeBytes,
                        contentHash = hashHex
                    )
                )
            } catch (e: SecurityException) {
                destinationUri?.let { runCatching { resolver.delete(it, null, null) } }
                Log.w(TAG, "SecurityException saving status", e)
                AppResult.Error(AppError.PermissionRevoked)
            } catch (e: IOException) {
                destinationUri?.let { runCatching { resolver.delete(it, null, null) } }
                val message = e.message?.lowercase().orEmpty()
                if (message.contains("enospc") || message.contains("space")) {
                    AppResult.Error(AppError.InsufficientStorage)
                } else {
                    Log.e(TAG, "IOException saving status", e)
                    AppResult.Error(AppError.SaveFailed("Failed to copy media file.", e))
                }
            } catch (e: Exception) {
                destinationUri?.let { runCatching { resolver.delete(it, null, null) } }
                Log.e(TAG, "Unexpected error saving status", e)
                AppResult.Error(AppError.SaveFailed("Failed to save media to device.", e))
            }
        }

    suspend fun exists(uriString: String): Boolean = withContext(Dispatchers.IO) {
        val uri = runCatching { Uri.parse(uriString) }.getOrNull() ?: return@withContext false
        return@withContext try {
            context.contentResolver.query(
                uri,
                arrayOf(MediaStore.MediaColumns._ID),
                null,
                null,
                null
            )?.use { cursor ->
                cursor.moveToFirst()
            } ?: false
        } catch (_: Exception) {
            false
        }
    }

    suspend fun deleteUri(uriString: String): Boolean = withContext(Dispatchers.IO) {
        val uri = runCatching { Uri.parse(uriString) }.getOrNull() ?: return@withContext false
        return@withContext try {
            context.contentResolver.delete(uri, null, null) > 0
        } catch (e: Exception) {
            Log.w(TAG, "Failed to delete MediaStore URI", e)
            false
        }
    }

    private fun sanitizeFileName(rawName: String, mimeType: String): String {
        val cleaned = rawName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        if (cleaned.contains('.')) return cleaned
        val ext = when (mimeType) {
            "image/jpeg" -> "jpg"
            "image/png" -> "png"
            "image/webp" -> "webp"
            "image/gif" -> "gif"
            "video/mp4" -> "mp4"
            "video/3gpp" -> "3gp"
            "video/webm" -> "webm"
            else -> if (mimeType.startsWith("video/")) "mp4" else "jpg"
        }
        return "${cleaned.ifBlank { "status_${System.currentTimeMillis()}" }}.$ext"
    }
}
