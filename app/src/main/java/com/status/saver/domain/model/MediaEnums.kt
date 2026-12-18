package com.status.saver.domain.model

enum class MediaType {
    IMAGE,
    VIDEO
}

enum class MediaFilter(val label: String) {
    ALL("All"),
    PHOTOS("Photos"),
    VIDEOS("Videos")
}

enum class SortOrder(val label: String) {
    NEWEST("Newest"),
    OLDEST("Oldest"),
    LARGEST("Largest")
}

enum class ThemeMode(val label: String) {
    SYSTEM("System default"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class WhatsAppSource(val label: String, val packageName: String, val relativeMediaPath: String) {
    WHATSAPP(
        label = "WhatsApp",
        packageName = "com.whatsapp",
        relativeMediaPath = "Android/media/com.whatsapp/WhatsApp/Media/.Statuses"
    ),
    WHATSAPP_BUSINESS(
        label = "WhatsApp Business",
        packageName = "com.whatsapp.w4b",
        relativeMediaPath = "Android/media/com.whatsapp.w4b/WhatsApp Business/Media/.Statuses"
    )
}
