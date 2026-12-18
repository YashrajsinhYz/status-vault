package com.status.saver.core.common

sealed class AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>()
    data class Error(val error: AppError) : AppResult<Nothing>()
}

sealed class AppError(val userMessage: String, val cause: Throwable? = null) {
    data object NoFolderSelected : AppError(
        "No WhatsApp status folder has been selected yet."
    )
    data object PermissionDenied : AppError(
        "Folder access permission was denied. Please grant access to continue."
    )
    data object PermissionRevoked : AppError(
        "Folder access permission was revoked or expired. Please re-select the WhatsApp folder."
    )
    data object InvalidFolder : AppError(
        "The selected folder does not appear to be a valid WhatsApp media directory."
    )
    data object StatusesUnavailable : AppError(
        "Could not locate the .Statuses folder inside the selected directory. Android restrictions or WhatsApp storage layout may block access on this device."
    )
    data class SourceUnavailable(val detail: String = "The original status file is no longer available.") :
        AppError(detail)
    data class UnsupportedMimeType(val mimeType: String?) :
        AppError("Unsupported media format (${mimeType ?: "unknown"}).")
    data class SaveFailed(val detail: String = "Could not save media to your device.", val error: Throwable? = null) :
        AppError(detail, error)
    data object InsufficientStorage : AppError(
        "Not enough storage space to save this media."
    )
    data class DuplicateMedia(val existingSavedUri: String) :
        AppError("This status is already saved in your library.")
    data object ShareAppUnavailable : AppError(
        "The requested app is not installed on this device."
    )
    data class DatabaseError(val detail: String = "A local storage error occurred.", val error: Throwable? = null) :
        AppError(detail, error)
    data class Unknown(val detail: String = "Something went wrong. Please try again.", val error: Throwable? = null) :
        AppError(detail, error)
}
