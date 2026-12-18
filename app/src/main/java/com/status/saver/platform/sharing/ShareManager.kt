package com.status.saver.platform.sharing

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import com.status.saver.core.common.AppError
import com.status.saver.core.common.AppResult
import com.status.saver.domain.model.WhatsAppSource
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ShareManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun isPackageInstalled(packageName: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(packageName, 0)
            }
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }

    /**
     * Shares a single media item via the Android Sharesheet using content URIs.
     */
    fun shareMedia(
        uriString: String,
        mimeType: String,
        targetPackage: String? = null
    ): AppResult<Unit> {
        val uri = runCatching { Uri.parse(uriString) }.getOrNull()
            ?: return AppResult.Error(AppError.SourceUnavailable())

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (targetPackage != null) {
                setPackage(targetPackage)
            }
        }

        val launchIntent = if (targetPackage == null) {
            Intent.createChooser(sendIntent, "Share via")
        } else {
            if (!isPackageInstalled(targetPackage)) {
                return AppResult.Error(AppError.ShareAppUnavailable)
            }
            sendIntent
        }.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        return try {
            context.startActivity(launchIntent)
            AppResult.Success(Unit)
        } catch (_: ActivityNotFoundException) {
            AppResult.Error(AppError.ShareAppUnavailable)
        } catch (e: Exception) {
            AppResult.Error(AppError.Unknown("Could not open share dialog.", e))
        }
    }

    /**
     * Shares multiple media items using ACTION_SEND_MULTIPLE with content URIs.
     */
    fun shareMultipleMedia(
        items: List<Pair<String, String>>, // Pair(uriString, mimeType)
        targetPackage: String? = null
    ): AppResult<Unit> {
        if (items.isEmpty()) return AppResult.Success(Unit)
        if (items.size == 1) {
            val (uri, mime) = items.first()
            return shareMedia(uri, mime, targetPackage)
        }

        val uris = ArrayList(items.mapNotNull { runCatching { Uri.parse(it.first) }.getOrNull() })
        if (uris.isEmpty()) return AppResult.Error(AppError.SourceUnavailable())

        val allImages = items.all { it.second.startsWith("image/") }
        val allVideos = items.all { it.second.startsWith("video/") }
        val combinedMime = when {
            allImages -> "image/*"
            allVideos -> "video/*"
            else -> "*/*"
        }

        val intent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            type = combinedMime
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (targetPackage != null) {
                setPackage(targetPackage)
            }
        }

        val launchIntent = if (targetPackage == null) {
            Intent.createChooser(intent, "Share ${uris.size} items")
        } else {
            if (!isPackageInstalled(targetPackage)) {
                return AppResult.Error(AppError.ShareAppUnavailable)
            }
            intent
        }.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        return try {
            context.startActivity(launchIntent)
            AppResult.Success(Unit)
        } catch (_: ActivityNotFoundException) {
            AppResult.Error(AppError.ShareAppUnavailable)
        } catch (e: Exception) {
            AppResult.Error(AppError.Unknown("Could not share selected items.", e))
        }
    }

    fun shareToWhatsApp(
        uriString: String,
        mimeType: String,
        source: WhatsAppSource = WhatsAppSource.WHATSAPP
    ): AppResult<Unit> {
        val primaryResult = shareMedia(uriString, mimeType, source.packageName)
        if (primaryResult is AppResult.Success) return primaryResult
        // Fallback to standard Sharesheet if WhatsApp isn't installed
        return shareMedia(uriString, mimeType, targetPackage = null)
    }
}
