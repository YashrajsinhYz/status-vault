package com.status.saver.platform.sharing

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import com.status.saver.BuildConfig
import com.status.saver.core.common.AppError
import com.status.saver.core.common.AppResult
import com.status.saver.domain.model.WhatsAppSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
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
            clipData = ClipData.newRawUri("", uri)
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
            clipData = ClipData.newRawUri("", uris.first()).apply {
                uris.drop(1).forEach { extraUri -> addItem(ClipData.Item(extraUri)) }
            }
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

        val alternateSource = if (source == WhatsAppSource.WHATSAPP) {
            WhatsAppSource.WHATSAPP_BUSINESS
        } else {
            WhatsAppSource.WHATSAPP
        }
        val alternateResult = shareMedia(uriString, mimeType, alternateSource.packageName)
        if (alternateResult is AppResult.Success) return alternateResult

        // Fallback to standard Sharesheet only if neither WhatsApp nor WhatsApp Business is installed
        return shareMedia(uriString, mimeType, targetPackage = null)
    }

    /**
     * Copies the installed APK into the FileProvider-backed cache directory and
     * shares it directly via Android Sharesheet so another device can install it
     * without requiring a Play Store listing.
     */
    suspend fun shareAppApk(): AppResult<Unit> = withContext(Dispatchers.IO) {
        val appInfo = context.applicationInfo

        if (!appInfo.splitPublicSourceDirs.isNullOrEmpty() || !appInfo.splitSourceDirs.isNullOrEmpty()) {
            return@withContext AppResult.Error(
                AppError.SourceUnavailable(
                    "This install uses split APKs and cannot be shared as a single file. Install a universal APK build to share it."
                )
            )
        }

        if ((appInfo.flags and ApplicationInfo.FLAG_TEST_ONLY) != 0) {
            return@withContext AppResult.Error(
                AppError.SourceUnavailable(
                    "This build was deployed as test-only by Android Studio, which other phones block from installing. Build and install a standard APK (Build > Build APK(s)) to share."
                )
            )
        }

        val sourcePath = appInfo.publicSourceDir
            ?: appInfo.sourceDir
            ?: return@withContext AppResult.Error(
                AppError.SourceUnavailable("Installed APK path is unavailable on this device.")
            )

        val sourceFile = File(sourcePath)
        if (!sourceFile.exists() || !sourceFile.canRead() || sourceFile.length() <= 0L) {
            return@withContext AppResult.Error(
                AppError.SourceUnavailable("Could not read installed APK file.")
            )
        }

        val sharedDir = File(context.cacheDir, "shared").apply {
            if (!exists()) mkdirs()
        }
        val exportFile = File(sharedDir, "StatusVault-v${BuildConfig.VERSION_NAME}.apk")
        val tempFile = File(sharedDir, "StatusVault-v${BuildConfig.VERSION_NAME}.apk.tmp")

        try {
            if (!exportFile.exists() || exportFile.length() != sourceFile.length()) {
                tempFile.delete()
                sourceFile.inputStream().use { input ->
                    tempFile.outputStream().use { output ->
                        input.copyTo(output, bufferSize = 32 * 1024)
                        output.flush()
                    }
                }
                if (tempFile.length() != sourceFile.length()) {
                    tempFile.delete()
                    return@withContext AppResult.Error(
                        AppError.SaveFailed("APK copy was incomplete.")
                    )
                }
                exportFile.delete()
                if (!tempFile.renameTo(exportFile)) {
                    tempFile.copyTo(exportFile, overwrite = true)
                    tempFile.delete()
                }
            }
        } catch (e: Exception) {
            tempFile.delete()
            return@withContext AppResult.Error(
                AppError.SaveFailed("Failed to prepare APK for sharing.", e)
            )
        }

        val apkUri = try {
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                exportFile
            )
        } catch (e: Exception) {
            return@withContext AppResult.Error(
                AppError.Unknown("Could not create shareable URI for APK.", e)
            )
        }

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/vnd.android.package-archive"
            putExtra(Intent.EXTRA_STREAM, apkUri)
            putExtra(Intent.EXTRA_SUBJECT, "StatusVault v${BuildConfig.VERSION_NAME}")
            clipData = ClipData.newRawUri("StatusVault APK", apkUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val chooser = Intent.createChooser(sendIntent, "Share StatusVault APK").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        withContext(Dispatchers.Main) {
            try {
                context.startActivity(chooser)
                AppResult.Success(Unit)
            } catch (_: ActivityNotFoundException) {
                AppResult.Error(AppError.ShareAppUnavailable)
            } catch (e: Exception) {
                AppResult.Error(AppError.Unknown("Could not open share dialog.", e))
            }
        }
    }
}
