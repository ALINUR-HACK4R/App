package com.example.model

import android.net.Uri
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class FileCategory(val title: String, val iconName: String) {
    ALL("All Files", "folder"),
    DOCUMENTS("Documents", "description"),
    IMAGES("Images", "image"),
    AUDIO("Audio", "audiotrack"),
    VIDEOS("Videos", "videocam"),
    ARCHIVES("Archives", "archive"),
    CODE("Code & Scripts", "code"),
    DOWNLOADS("Downloads", "download"),
    RECENT("Recent", "schedule"),
    FAVORITES("Favorites", "star"),
    TRASH("Trash", "delete")
}

enum class ViewType {
    LIST,
    GRID
}

enum class SortField {
    NAME,
    DATE,
    SIZE,
    TYPE
}

enum class SortDirection {
    ASCENDING,
    DESCENDING
}

data class SortOption(
    val field: SortField = SortField.NAME,
    val direction: SortDirection = SortDirection.ASCENDING
)

enum class ClipboardAction {
    COPY,
    CUT
}

data class ClipboardState(
    val items: List<FileItem> = emptyList(),
    val action: ClipboardAction = ClipboardAction.COPY
)

data class FileItem(
    val file: File,
    val name: String = file.name,
    val path: String = file.absolutePath,
    val isDirectory: Boolean = file.isDirectory,
    val size: Long = if (file.isDirectory) 0L else file.length(),
    val lastModified: Long = file.lastModified(),
    val isHidden: Boolean = file.isHidden || file.name.startsWith("."),
    val extension: String = if (file.isDirectory) "" else file.extension.lowercase(),
    val childrenCount: Int = if (file.isDirectory) (file.listFiles()?.size ?: 0) else 0,
    val isFavorite: Boolean = false,
    val category: FileCategory = determineCategory(file)
) {
    val formattedSize: String
        get() {
            if (isDirectory) return "$childrenCount items"
            return formatFileSize(size)
        }

    val formattedDate: String
        get() {
            val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
            return sdf.format(Date(lastModified))
        }

    companion object {
        fun formatFileSize(bytes: Long): String {
            if (bytes <= 0) return "0 B"
            val units = arrayOf("B", "KB", "MB", "GB", "TB")
            val digitGroups = (Math.log10(bytes.toDouble()) / Math.log10(1024.0)).toInt()
            val index = digitGroups.coerceIn(0, units.size - 1)
            val value = bytes / Math.pow(1024.0, index.toDouble())
            return String.format(Locale.US, "%.1f %s", value, units[index])
        }

        fun determineCategory(file: File): FileCategory {
            if (file.isDirectory) return FileCategory.ALL
            val ext = file.extension.lowercase()
            return when (ext) {
                "jpg", "jpeg", "png", "webp", "gif", "bmp", "svg", "heic" -> FileCategory.IMAGES
                "mp3", "wav", "ogg", "m4a", "aac", "flac", "wma", "opus" -> FileCategory.AUDIO
                "mp4", "mkv", "webm", "avi", "mov", "wmv", "3gp", "flv" -> FileCategory.VIDEOS
                "pdf", "doc", "docx", "txt", "rtf", "odt", "xls", "xlsx", "ppt", "pptx", "csv", "md" -> FileCategory.DOCUMENTS
                "zip", "rar", "7z", "tar", "gz", "bz2", "xz" -> FileCategory.ARCHIVES
                "kt", "java", "py", "js", "ts", "html", "css", "xml", "json", "sh", "sql", "c", "cpp", "h", "cs", "go", "rs", "yaml", "yml" -> FileCategory.CODE
                else -> FileCategory.DOCUMENTS
            }
        }
    }
}

data class StorageStats(
    val totalBytes: Long = 0L,
    val freeBytes: Long = 0L,
    val usedBytes: Long = 0L,
    val imagesBytes: Long = 0L,
    val videosBytes: Long = 0L,
    val audioBytes: Long = 0L,
    val documentsBytes: Long = 0L,
    val archivesBytes: Long = 0L,
    val codeBytes: Long = 0L,
    val otherBytes: Long = 0L,
    val totalFilesCount: Int = 0,
    val totalFoldersCount: Int = 0
) {
    val usedPercentage: Float
        get() = if (totalBytes > 0) (usedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f

    val formattedTotal: String get() = FileItem.formatFileSize(totalBytes)
    val formattedFree: String get() = FileItem.formatFileSize(freeBytes)
    val formattedUsed: String get() = FileItem.formatFileSize(usedBytes)
}
