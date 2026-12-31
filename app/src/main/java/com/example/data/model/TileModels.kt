package com.example.data.model

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color

/**
 * Authentic Windows Phone / Windows 10 Mobile tile sizes measured in sub-columns.
 * Standard mode uses 4 sub-columns (2 Medium tiles wide).
 * "Show more tiles" mode uses 6 sub-columns (3 Medium tiles wide).
 */
enum class TileSize(
    val spanX: Int,
    val spanY: Int,
    val label: String,
    val gridTag: String
) {
    SMALL(1, 1, "Small", "1×1"),
    MEDIUM(2, 2, "Medium", "2×2"),
    WIDE(4, 2, "Wide", "4×2"),
    LARGE(4, 4, "Large", "4×4");

    fun next(): TileSize = when (this) {
        SMALL -> MEDIUM
        MEDIUM -> WIDE
        WIDE -> LARGE
        LARGE -> SMALL
    }

    companion object {
        fun fromName(raw: String): TileSize =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: MEDIUM
    }
}

enum class TileKind {
    APP,
    DOCUMENT,
    FOLDER,
    NOTE,
    SYSTEM_CLOCK,
    SYSTEM_PHONE,
    SYSTEM_MESSAGES,
    SYSTEM_CAMERA,
    SYSTEM_PHOTOS,
    SYSTEM_BATTERY,
    SYSTEM_CALENDAR,
    SYSTEM_DOCUMENTS_HUB,
    SYSTEM_SETTINGS,
    SYSTEM_PIN_DOC;

    companion object {
        fun fromName(raw: String): TileKind =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: APP
    }
}

enum class LauncherDestination {
    START,
    ALL_APPS,
    SETTINGS,
    DOCUMENTS_HUB,
    CALENDAR_HUB
}

enum class AnimationSpeed(val value: Int, val label: String, val durationMultiplier: Float) {
    SNAPPY(0, "Snappy", 0.6f),
    CLASSIC(1, "Authentic Lumia", 1.0f),
    REDUCED(2, "Reduced", 0.0f);

    companion object {
        fun fromValue(v: Int): AnimationSpeed =
            entries.firstOrNull { it.value == v } ?: CLASSIC
    }
}

enum class WallpaperMode(val key: String, val label: String) {
    NONE("none", "Solid"),
    COBALT("cobalt", "Cobalt Silk"),
    AURORA("aurora", "Aurora"),
    CUSTOM("custom", "Custom Photo");

    companion object {
        fun fromKey(key: String): WallpaperMode =
            entries.firstOrNull { it.key == key } ?: COBALT
    }
}

data class LumiaAccent(
    val name: String,
    val color: Color,
    val argb: Long
)

data class InstalledAppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    val sortKey: String,
    val icon: Bitmap? = null,
    val installTime: Long = 0L
)

data class DeviceTelemetry(
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val batteryTempC: Float = 0f,
    val freeStorageGb: Float = 0f,
    val totalStorageGb: Float = 0f,
    val timeText: String = "12:00",
    val amPmText: String = "",
    val dayOfWeek: String = "MONDAY",
    val dayOfMonth: String = "1",
    val monthYear: String = "JAN 2026",
    val fullDateShort: String = "Mon, Jan 1"
) {
    val usedStorageFraction: Float
        get() = if (totalStorageGb > 0f) {
            ((totalStorageGb - freeStorageGb) / totalStorageGb).coerceIn(0f, 1f)
        } else 0f
}

data class DocumentMetadata(
    val displayName: String,
    val mimeType: String,
    val sizeBytes: Long
)

data class LauncherSettings(
    val isDarkTheme: Boolean = true,
    val accentColorArgb: Long = 0xFF0078D7L,
    val columnsCount: Int = 6, // 6 = Windows 10 Mobile "Show more tiles", 4 = Standard
    val tileOpacity: Float = 0.86f,
    val wallpaperMode: WallpaperMode = WallpaperMode.COBALT,
    val customWallpaperUri: String? = null,
    val parallaxEnabled: Boolean = true,
    val liveTilesEnabled: Boolean = true,
    val tiltPressEnabled: Boolean = true,
    val animationSpeed: AnimationSpeed = AnimationSpeed.CLASSIC,
    val fontScale: Float = 1.0f,
    val lowercaseHeaders: Boolean = true
)

data class PositionedTile(
    val tileId: Long,
    val col: Int,
    val row: Int,
    val spanX: Int,
    val spanY: Int
)

fun formatByteSize(bytes: Long): String {
    if (bytes <= 0L) return "Unknown size"
    val kb = 1024.0
    val mb = kb * 1024.0
    val gb = mb * 1024.0
    return when {
        bytes >= gb -> String.format(java.util.Locale.US, "%.1f GB", bytes / gb)
        bytes >= mb -> String.format(java.util.Locale.US, "%.1f MB", bytes / mb)
        bytes >= kb -> String.format(java.util.Locale.US, "%.0f KB", bytes / kb)
        else -> "$bytes B"
    }
}

fun documentExtensionBadge(fileName: String, mimeType: String?): String {
    val ext = fileName.substringAfterLast('.', "").uppercase()
    if (ext.isNotEmpty() && ext.length <= 5) return ext
    val mime = mimeType.orEmpty().lowercase()
    return when {
        "pdf" in mime -> "PDF"
        "word" in mime || "msword" in mime -> "DOC"
        "spreadsheet" in mime || "excel" in mime || "csv" in mime -> "XLS"
        "presentation" in mime || "powerpoint" in mime -> "PPT"
        mime.startsWith("image/") -> "IMG"
        mime.startsWith("video/") -> "VID"
        mime.startsWith("audio/") -> "AUD"
        mime.startsWith("text/") -> "TXT"
        else -> "FILE"
    }
}

fun documentMetroColorArgb(fileName: String, mimeType: String?): Long {
    val badge = documentExtensionBadge(fileName, mimeType)
    return when (badge) {
        "PDF" -> 0xFFB81D24L // Crimson PDF
        "DOC", "DOCX", "ODT", "RTF" -> 0xFF2B579AL // Word Blue
        "XLS", "XLSX", "CSV", "ODS" -> 0xFF217346L // Excel Green
        "PPT", "PPTX", "ODP" -> 0xFFD24726L // PowerPoint Vermilion
        "TXT", "MD", "JSON", "XML", "LOG" -> 0xFF4A6074L // Metro Slate
        "JPG", "JPEG", "PNG", "WEBP", "IMG", "GIF" -> 0xFF8E24AAL // Violet Media
        "MP4", "MKV", "VID", "MOV" -> 0xFF008272L // Teal Video
        "MP3", "WAV", "FLAC", "AUD", "M4A" -> 0xFFFA6800L // Groove Orange
        "ZIP", "RAR", "7Z" -> 0xFF6D4C41L // Archive Brown
        else -> 0xFF0078D7L // Windows Cobalt
    }
}
