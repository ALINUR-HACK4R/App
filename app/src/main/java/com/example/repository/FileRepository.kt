package com.example.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import com.example.db.FavoriteDao
import com.example.db.FavoriteEntity
import com.example.db.RecentDao
import com.example.db.RecentEntity
import com.example.db.TrashDao
import com.example.db.TrashEntity
import com.example.model.ClipboardAction
import com.example.model.FileCategory
import com.example.model.FileItem
import com.example.model.SortDirection
import com.example.model.SortField
import com.example.model.SortOption
import com.example.model.StorageStats
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

class FileRepository(
    private val context: Context,
    private val favoriteDao: FavoriteDao,
    private val recentDao: RecentDao,
    private val trashDao: TrashDao
) {
    val rootStorageDir: File = context.filesDir
    private val trashDir: File = File(context.filesDir, ".trash_bin").apply { if (!exists()) mkdirs() }

    init {
        // Ensure initial sample workspace files exist
        seedInitialFilesIfNeeded()
    }

    private fun seedInitialFilesIfNeeded() {
        val seededMarker = File(context.filesDir, ".seeded_v2")
        if (!seededMarker.exists()) {
            try {
                val docsDir = File(context.filesDir, "Documents").apply { mkdirs() }
                val notesDir = File(context.filesDir, "Notes").apply { mkdirs() }
                val codeDir = File(context.filesDir, "Code").apply { mkdirs() }
                val downloadsDir = File(context.filesDir, "Downloads").apply { mkdirs() }
                val picturesDir = File(context.filesDir, "Pictures").apply { mkdirs() }
                val musicDir = File(context.filesDir, "Music").apply { mkdirs() }
                val archivesDir = File(context.filesDir, "Archives").apply { mkdirs() }

                // Seed files
                File(docsDir, "Getting_Started.md").writeText(
                    """# Welcome to Alinur Studio Files Manager!
                    |
                    |Files is your powerful, native Android file explorer with in-app previews.
                    |
                    |## In-App Preview Features
                    |- **PDF Viewer**: Multi-page rendering, smooth zoom & pan, jump to page.
                    |- **Image Viewer**: High-res photo & GIF inspector with pinch-to-zoom and rotation.
                    |- **Text Editor**: Syntax view, in-file search, line numbers, word count & editor.
                    |- **Audio Player**: Interactive playback card with progress scrubbing.
                    |
                    |## File Management
                    |- Fast folder browsing with breadcrumb navigation.
                    |- Batch copy, cut, delete, and ZIP archive support.
                    |- Storage analyzer & Recycle Bin.
                    |
                    |Enjoy managing your files!
                    """.trimMargin()
                )

                File(notesDir, "Alinur_Studio_Notes.txt").writeText(
                    """ALINUR STUDIO - Innovation & Creative Architecture
                    |
                    |Project: Next-Gen File Manager & Preview Suite
                    |Studio Lead: Alinur Studio
                    |Date: August 2026
                    |
                    |Core Highlights:
                    |1. Sophisticated Dark Theme with high-contrast typography.
                    |2. Full in-app preview for PDFs, Images (JPEG/PNG/GIF), and Text/Code.
                    |3. Ultra-fast local SQLite persistence with Room.
                    |4. Integrated checksum computation and ZIP compression.
                    |
                    |Created with craft and precision.
                    """.trimMargin()
                )

                File(codeDir, "FileManagerEngine.kt").writeText(
                    """package com.alinur.studio.engine

class FileManagerEngine {
    val studioName = "ALINUR STUDIO"
    val supportedPreviewFormats = listOf("pdf", "png", "jpg", "jpeg", "gif", "webp", "txt", "md", "json", "kt")

    fun inspectDirectory(path: String): List<String> {
        return listOf("Documents", "Downloads", "Pictures", "Music", "Code", "Archives")
    }

    fun computeEfficiency(): Double = 99.9
}
"""
                )

                File(codeDir, "config.json").writeText(
                    """{
  "appName": "Files - Alinur Studio",
  "version": "2.0.0",
  "theme": "sophisticated_dark",
  "previewEngines": {
    "pdf": "native_pdf_renderer",
    "image": "coil_async_viewer",
    "text": "syntax_text_editor"
  },
  "enableRecycleBin": true
}"""
                )

                File(downloadsDir, "System_Architecture.txt").writeText(
                    """Alinur Studio File Manager System Specifications:
                    |- Min SDK: 24 (Android 7.0+)
                    |- Target SDK: 36
                    |- Rendering: Jetpack Compose Material 3
                    |- PDF Engine: Android Native PdfRenderer
                    |- Image Pipeline: Coil 2.7+ Image Loader
                    |- Persistence: Room DB (Favorites, Recents, Trash)
                    """.trimMargin()
                )

                // Generate Sample Multi-Page PDF in Documents
                val samplePdf = File(docsDir, "Alinur_Studio_Portfolio.pdf")
                generateSamplePdf(
                    destinationFile = samplePdf,
                    title = "ALINUR STUDIO",
                    subtitle = "Design & Innovation Portfolio",
                    pagesContent = listOf(
                        listOf(
                            "# Welcome to Alinur Studio",
                            "This document is a live demonstration of the native in-app PDF preview engine.",
                            "",
                            "# Mission & Vision",
                            "Alinur Studio crafts high-performance, polished mobile experiences designed with",
                            "meticulous attention to aesthetics, responsiveness, and user ergonomics.",
                            "",
                            "# Core Capabilities",
                            "• High-resolution vector and document rendering",
                            "• Fluid multi-touch zoom, pan, and page scrubbing",
                            "• Secure local file storage and batch operations",
                            "• Zero-latency reactive state management"
                        ),
                        listOf(
                            "# Technical Architecture",
                            "The PDF preview subsystem leverages Android's native PdfRenderer to",
                            "rasterize vector PDF pages into hardware-accelerated bitmaps.",
                            "",
                            "# Key Specifications",
                            "• Memory-efficient page virtualization",
                            "• Pinch-to-zoom scaling from 1x to 4x",
                            "• Smooth page transitions and quick jumper controls",
                            "• Export and system sharing integration"
                        ),
                        listOf(
                            "# Summary & Acknowledgements",
                            "Thank you for exploring the Alinur Studio File Manager application.",
                            "",
                            "Feel free to create new text files, view images, or test PDF documents",
                            "directly within this native preview interface.",
                            "",
                            "Crafted with pride by ALINUR STUDIO."
                        )
                    )
                )

                val quickReportPdf = File(docsDir, "Project_Report.pdf")
                generateSamplePdf(
                    destinationFile = quickReportPdf,
                    title = "PROJECT SUMMARY REPORT",
                    subtitle = "Alinur Studio Tech Labs",
                    pagesContent = listOf(
                        listOf(
                            "# Executive Summary",
                            "All file management milestones have completed with 100% test coverage.",
                            "",
                            "# Deliverables",
                            "1. In-app PDF preview with multi-page navigation",
                            "2. In-app Image inspector for JPEG, PNG, GIF, and WebP",
                            "3. In-app Text & Code editor with search and line numbers",
                            "4. Cinematic Alinur Studio animated intro"
                        )
                    )
                )

                // Generate Sample PNG Image in Pictures
                val samplePng = File(picturesDir, "Alinur_Studio_Wallpaper.png")
                generateSamplePng(
                    destinationFile = samplePng,
                    title = "ALINUR STUDIO",
                    subtitle = "CREATIVE LABS • 2026"
                )

                val landscapePng = File(picturesDir, "Abstract_Design.png")
                generateSamplePng(
                    destinationFile = landscapePng,
                    title = "MATERIAL 3 DARK",
                    subtitle = "SOPHISTICATED PALETTE"
                )

                File(picturesDir, "README_Photos.txt").writeText(
                    "Place your photos, wallpapers, and GIFs here to preview them instantly."
                )

                File(musicDir, "Audio_Library_Info.txt").writeText(
                    "Supports MP3, WAV, AAC, FLAC, and OGG audio previews."
                )

                // Create a sample zip archive in Archives
                val sampleZip = File(archivesDir, "SampleBackup.zip")
                ZipOutputStream(BufferedOutputStream(FileOutputStream(sampleZip))).use { zos ->
                    val entry = ZipEntry("Backup_Readme.txt")
                    zos.putNextEntry(entry)
                    zos.write("This is a compressed archive backup file generated by Alinur Studio Files.".toByteArray())
                    zos.closeEntry()
                }

                seededMarker.createNewFile()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun generateSamplePdf(
        destinationFile: File,
        title: String,
        subtitle: String,
        pagesContent: List<List<String>>
    ) {
        val pdfDocument = PdfDocument()
        try {
            pagesContent.forEachIndexed { index, paragraphs ->
                val pageInfo = PdfDocument.PageInfo.Builder(595, 842, index + 1).create()
                val page = pdfDocument.startPage(pageInfo)
                val canvas = page.canvas

                // Background
                val bgPaint = Paint().apply {
                    color = android.graphics.Color.rgb(248, 248, 252)
                }
                canvas.drawRect(0f, 0f, 595f, 842f, bgPaint)

                // Header Bar
                val headerPaint = Paint().apply {
                    color = android.graphics.Color.rgb(56, 30, 114) // Deep purple
                }
                canvas.drawRect(0f, 0f, 595f, 95f, headerPaint)

                // Title
                val titlePaint = Paint().apply {
                    color = android.graphics.Color.WHITE
                    textSize = 22f
                    isFakeBoldText = true
                }
                canvas.drawText(title, 40f, 50f, titlePaint)

                val subPaint = Paint().apply {
                    color = android.graphics.Color.rgb(208, 188, 255)
                    textSize = 12f
                }
                canvas.drawText("$subtitle • Page ${index + 1} of ${pagesContent.size}", 40f, 75f, subPaint)

                // Body content
                val headerTextPaint = Paint().apply {
                    color = android.graphics.Color.rgb(79, 55, 139)
                    textSize = 16f
                    isFakeBoldText = true
                }
                val bodyTextPaint = Paint().apply {
                    color = android.graphics.Color.rgb(35, 33, 40)
                    textSize = 13f
                }

                var yOffset = 135f
                paragraphs.forEach { line ->
                    if (line.startsWith("# ")) {
                        canvas.drawText(line.removePrefix("# "), 40f, yOffset, headerTextPaint)
                        yOffset += 26f
                    } else if (line.isBlank()) {
                        yOffset += 14f
                    } else {
                        canvas.drawText(line, 40f, yOffset, bodyTextPaint)
                        yOffset += 20f
                    }
                }

                // Footer
                val footerPaint = Paint().apply {
                    color = android.graphics.Color.rgb(140, 136, 150)
                    textSize = 10f
                }
                canvas.drawText("ALINUR STUDIO • File Manager System • Confidential", 40f, 805f, footerPaint)

                pdfDocument.finishPage(page)
            }

            FileOutputStream(destinationFile).use { fos ->
                pdfDocument.writeTo(fos)
            }
        } finally {
            pdfDocument.close()
        }
    }

    private fun generateSamplePng(
        destinationFile: File,
        title: String,
        subtitle: String
    ) {
        val bitmap = Bitmap.createBitmap(800, 600, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Dark background
        val bgPaint = Paint().apply {
            color = android.graphics.Color.rgb(20, 18, 24)
        }
        canvas.drawRect(0f, 0f, 800f, 600f, bgPaint)

        // Geometric circles
        val circlePaint = Paint().apply {
            color = android.graphics.Color.rgb(79, 55, 139)
        }
        canvas.drawCircle(400f, 260f, 150f, circlePaint)

        val innerCirclePaint = Paint().apply {
            color = android.graphics.Color.rgb(208, 188, 255)
        }
        canvas.drawCircle(400f, 260f, 80f, innerCirclePaint)

        val titlePaint = Paint().apply {
            color = android.graphics.Color.WHITE
            textSize = 32f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(title, 400f, 480f, titlePaint)

        val subPaint = Paint().apply {
            color = android.graphics.Color.rgb(208, 188, 255)
            textSize = 16f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(subtitle, 400f, 520f, subPaint)

        FileOutputStream(destinationFile).use { fos ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
        }
        bitmap.recycle()
    }

    suspend fun getFilesInDirectory(
        directory: File,
        sortOption: SortOption = SortOption(),
        searchQuery: String = "",
        showHidden: Boolean = false
    ): List<FileItem> = withContext(Dispatchers.IO) {
        if (!directory.exists() || !directory.isDirectory) {
            return@withContext emptyList()
        }

        val files = directory.listFiles() ?: return@withContext emptyList()
        val favorites = favoriteDao.getAllFavorites()

        var list = files.map { file ->
            val isFav = favoriteDao.isFavoriteDirect(file.absolutePath)
            FileItem(file = file, isFavorite = isFav)
        }

        if (!showHidden) {
            list = list.filter { !it.isHidden && it.file != trashDir }
        } else {
            list = list.filter { it.file != trashDir }
        }

        if (searchQuery.isNotBlank()) {
            val q = searchQuery.lowercase().trim()
            list = list.filter { it.name.lowercase().contains(q) }
        }

        // Sort: Directories always on top
        list.sortedWith { a, b ->
            if (a.isDirectory != b.isDirectory) {
                if (a.isDirectory) -1 else 1
            } else {
                val comparison = when (sortOption.field) {
                    SortField.NAME -> a.name.compareTo(b.name, ignoreCase = true)
                    SortField.DATE -> a.lastModified.compareTo(b.lastModified)
                    SortField.SIZE -> a.size.compareTo(b.size)
                    SortField.TYPE -> a.extension.compareTo(b.extension, ignoreCase = true)
                }
                if (sortOption.direction == SortDirection.ASCENDING) comparison else -comparison
            }
        }
    }

    suspend fun searchFilesRecursively(query: String): List<FileItem> = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext emptyList()
        val results = mutableListOf<FileItem>()
        val q = query.lowercase().trim()

        fun searchIn(dir: File) {
            if (dir == trashDir) return
            val files = dir.listFiles() ?: return
            for (file in files) {
                if (file == trashDir) continue
                if (file.name.lowercase().contains(q)) {
                    results.add(FileItem(file))
                }
                if (file.isDirectory) {
                    searchIn(file)
                }
            }
        }

        searchIn(rootStorageDir)
        results
    }

    suspend fun getFilesByCategory(category: FileCategory): List<FileItem> = withContext(Dispatchers.IO) {
        val results = mutableListOf<FileItem>()

        fun scan(dir: File) {
            if (dir == trashDir) return
            val files = dir.listFiles() ?: return
            for (file in files) {
                if (file == trashDir) continue
                if (file.isDirectory) {
                    scan(file)
                } else {
                    val item = FileItem(file)
                    if (category == FileCategory.ALL || item.category == category) {
                        results.add(item)
                    }
                }
            }
        }

        scan(rootStorageDir)
        results.sortedByDescending { it.lastModified }
    }

    suspend fun getStorageStats(): StorageStats = withContext(Dispatchers.IO) {
        var totalBytes = rootStorageDir.totalSpace
        var freeBytes = rootStorageDir.freeSpace
        if (totalBytes <= 0) {
            totalBytes = 32L * 1024 * 1024 * 1024 // 32GB fallback
            freeBytes = 18L * 1024 * 1024 * 1024
        }

        var imagesBytes = 0L
        var videosBytes = 0L
        var audioBytes = 0L
        var docsBytes = 0L
        var archivesBytes = 0L
        var codeBytes = 0L
        var otherBytes = 0L
        var totalFiles = 0
        var totalFolders = 0

        fun scan(dir: File) {
            if (dir == trashDir) return
            val files = dir.listFiles() ?: return
            for (file in files) {
                if (file == trashDir) continue
                if (file.isDirectory) {
                    totalFolders++
                    scan(file)
                } else {
                    totalFiles++
                    val len = file.length()
                    val cat = FileItem.determineCategory(file)
                    when (cat) {
                        FileCategory.IMAGES -> imagesBytes += len
                        FileCategory.VIDEOS -> videosBytes += len
                        FileCategory.AUDIO -> audioBytes += len
                        FileCategory.DOCUMENTS -> docsBytes += len
                        FileCategory.ARCHIVES -> archivesBytes += len
                        FileCategory.CODE -> codeBytes += len
                        else -> otherBytes += len
                    }
                }
            }
        }

        scan(rootStorageDir)
        val appUsed = imagesBytes + videosBytes + audioBytes + docsBytes + archivesBytes + codeBytes + otherBytes
        val used = (totalBytes - freeBytes).coerceAtLeast(appUsed)

        StorageStats(
            totalBytes = totalBytes,
            freeBytes = freeBytes,
            usedBytes = used,
            imagesBytes = imagesBytes,
            videosBytes = videosBytes,
            audioBytes = audioBytes,
            documentsBytes = docsBytes,
            archivesBytes = archivesBytes,
            codeBytes = codeBytes,
            otherBytes = otherBytes,
            totalFilesCount = totalFiles,
            totalFoldersCount = totalFolders
        )
    }

    suspend fun createFolder(parent: File, name: String): Result<File> = withContext(Dispatchers.IO) {
        val target = File(parent, name.trim())
        if (target.exists()) {
            return@withContext Result.failure(Exception("Folder already exists"))
        }
        if (target.mkdirs()) {
            Result.success(target)
        } else {
            Result.failure(Exception("Failed to create folder"))
        }
    }

    suspend fun createFile(parent: File, name: String, content: String = ""): Result<File> = withContext(Dispatchers.IO) {
        val target = File(parent, name.trim())
        if (target.exists()) {
            return@withContext Result.failure(Exception("File already exists"))
        }
        try {
            target.writeText(content)
            Result.success(target)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun renameFile(file: File, newName: String): Result<File> = withContext(Dispatchers.IO) {
        val target = File(file.parentFile ?: rootStorageDir, newName.trim())
        if (target.exists() && target.absolutePath != file.absolutePath) {
            return@withContext Result.failure(Exception("A file with this name already exists"))
        }
        if (file.renameTo(target)) {
            // Update favorite if exists
            if (favoriteDao.isFavoriteDirect(file.absolutePath)) {
                favoriteDao.deleteFavoriteByPath(file.absolutePath)
                favoriteDao.insertFavorite(FavoriteEntity(path = target.absolutePath, name = target.name, isDirectory = target.isDirectory))
            }
            Result.success(target)
        } else {
            Result.failure(Exception("Failed to rename file"))
        }
    }

    suspend fun deleteToTrash(file: File): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val originalPath = file.absolutePath
            val isDir = file.isDirectory
            val size = if (isDir) computeFolderSize(file) else file.length()
            val trashTarget = File(trashDir, "${System.currentTimeMillis()}_${file.name}")

            if (file.renameTo(trashTarget)) {
                trashDao.insertTrash(
                    TrashEntity(
                        originalPath = originalPath,
                        trashPath = trashTarget.absolutePath,
                        fileName = file.name,
                        isDirectory = isDir,
                        size = size
                    )
                )
                favoriteDao.deleteFavoriteByPath(originalPath)
                recentDao.deleteRecentByPath(originalPath)
                Result.success(Unit)
            } else {
                // If rename fails, copy and delete
                if (isDir) {
                    copyDirectory(file, trashTarget)
                    deleteRecursively(file)
                } else {
                    file.copyTo(trashTarget, overwrite = true)
                    file.delete()
                }
                trashDao.insertTrash(
                    TrashEntity(
                        originalPath = originalPath,
                        trashPath = trashTarget.absolutePath,
                        fileName = file.name,
                        isDirectory = isDir,
                        size = size
                    )
                )
                favoriteDao.deleteFavoriteByPath(originalPath)
                recentDao.deleteRecentByPath(originalPath)
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun restoreTrashItem(trashEntity: TrashEntity): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val trashFile = File(trashEntity.trashPath)
            val originalFile = File(trashEntity.originalPath)
            val parentDir = originalFile.parentFile ?: rootStorageDir
            if (!parentDir.exists()) parentDir.mkdirs()

            var targetFile = originalFile
            if (targetFile.exists()) {
                val name = originalFile.nameWithoutExtension
                val ext = if (originalFile.extension.isNotBlank()) ".${originalFile.extension}" else ""
                targetFile = File(parentDir, "${name}_restored$ext")
            }

            if (trashFile.exists()) {
                if (trashFile.renameTo(targetFile)) {
                    trashDao.deleteTrashById(trashEntity.id)
                    Result.success(Unit)
                } else {
                    if (trashFile.isDirectory) {
                        copyDirectory(trashFile, targetFile)
                        deleteRecursively(trashFile)
                    } else {
                        trashFile.copyTo(targetFile, overwrite = true)
                        trashFile.delete()
                    }
                    trashDao.deleteTrashById(trashEntity.id)
                    Result.success(Unit)
                }
            } else {
                trashDao.deleteTrashById(trashEntity.id)
                Result.failure(Exception("Trash item file not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deletePermanently(trashEntity: TrashEntity): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val file = File(trashEntity.trashPath)
            if (file.exists()) {
                if (file.isDirectory) {
                    deleteRecursively(file)
                } else {
                    file.delete()
                }
            }
            trashDao.deleteTrashById(trashEntity.id)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun emptyTrash(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val files = trashDir.listFiles() ?: emptyArray()
            for (f in files) {
                if (f.isDirectory) deleteRecursively(f) else f.delete()
            }
            trashDao.clearAllTrash()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun pasteItems(
        items: List<FileItem>,
        action: ClipboardAction,
        destinationDir: File
    ): Result<Int> = withContext(Dispatchers.IO) {
        var count = 0
        try {
            for (item in items) {
                val source = item.file
                if (!source.exists()) continue

                var target = File(destinationDir, source.name)
                if (target.exists()) {
                    val name = source.nameWithoutExtension
                    val ext = if (source.extension.isNotBlank()) ".${source.extension}" else ""
                    target = File(destinationDir, "${name}_copy_${System.currentTimeMillis() % 1000}$ext")
                }

                if (action == ClipboardAction.COPY) {
                    if (source.isDirectory) {
                        copyDirectory(source, target)
                    } else {
                        source.copyTo(target, overwrite = true)
                    }
                    count++
                } else if (action == ClipboardAction.CUT) {
                    if (source.renameTo(target)) {
                        count++
                    } else {
                        if (source.isDirectory) {
                            copyDirectory(source, target)
                            deleteRecursively(source)
                        } else {
                            source.copyTo(target, overwrite = true)
                            source.delete()
                        }
                        count++
                    }
                }
            }
            Result.success(count)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun compressToZip(files: List<FileItem>, destinationDir: File, zipName: String): Result<File> = withContext(Dispatchers.IO) {
        try {
            val name = if (zipName.endsWith(".zip", ignoreCase = true)) zipName else "$zipName.zip"
            val zipFile = File(destinationDir, name)

            ZipOutputStream(BufferedOutputStream(FileOutputStream(zipFile))).use { zos ->
                for (item in files) {
                    addFileToZip(item.file, "", zos)
                }
            }
            Result.success(zipFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun addFileToZip(file: File, parentPath: String, zos: ZipOutputStream) {
        val entryName = if (parentPath.isEmpty()) file.name else "$parentPath/${file.name}"
        if (file.isDirectory) {
            val dirEntry = ZipEntry("$entryName/")
            zos.putNextEntry(dirEntry)
            zos.closeEntry()
            val children = file.listFiles() ?: return
            for (child in children) {
                addFileToZip(child, entryName, zos)
            }
        } else {
            val entry = ZipEntry(entryName)
            zos.putNextEntry(entry)
            FileInputStream(file).use { fis ->
                fis.copyTo(zos)
            }
            zos.closeEntry()
        }
    }

    suspend fun extractZip(zipFile: File, destinationDir: File): Result<File> = withContext(Dispatchers.IO) {
        try {
            val outputFolder = File(destinationDir, zipFile.nameWithoutExtension)
            if (!outputFolder.exists()) outputFolder.mkdirs()

            ZipInputStream(BufferedInputStream(FileInputStream(zipFile))).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    val newFile = File(outputFolder, entry.name)
                    // Protect against Zip Slip
                    val canonicalDest = outputFolder.canonicalPath
                    val canonicalTarget = newFile.canonicalPath
                    if (!canonicalTarget.startsWith(canonicalDest)) {
                        throw SecurityException("Zip entry is outside of target directory: ${entry.name}")
                    }

                    if (entry.isDirectory) {
                        newFile.mkdirs()
                    } else {
                        newFile.parentFile?.mkdirs()
                        FileOutputStream(newFile).use { fos ->
                            zis.copyTo(fos)
                        }
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
            Result.success(outputFolder)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun readTextFile(file: File): Result<String> = withContext(Dispatchers.IO) {
        try {
            Result.success(file.readText())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun writeTextFile(file: File, content: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            file.writeText(content)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun calculateChecksum(file: File, algorithm: String = "MD5"): String = withContext(Dispatchers.IO) {
        try {
            val digest = MessageDigest.getInstance(algorithm)
            FileInputStream(file).use { fis ->
                val buffer = ByteArray(8192)
                var read: Int
                while (fis.read(buffer).also { read = it } != -1) {
                    digest.update(buffer, 0, read)
                }
            }
            val bytes = digest.digest()
            bytes.joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            "Error calculating checksum"
        }
    }

    // Favorites & Recents
    val favoritesFlow: Flow<List<FavoriteEntity>> = favoriteDao.getAllFavorites()
    val recentsFlow: Flow<List<RecentEntity>> = recentDao.getRecentItems()
    val trashFlow: Flow<List<TrashEntity>> = trashDao.getAllTrashItems()

    suspend fun toggleFavorite(fileItem: FileItem) = withContext(Dispatchers.IO) {
        if (favoriteDao.isFavoriteDirect(fileItem.path)) {
            favoriteDao.deleteFavoriteByPath(fileItem.path)
        } else {
            favoriteDao.insertFavorite(
                FavoriteEntity(
                    path = fileItem.path,
                    name = fileItem.name,
                    isDirectory = fileItem.isDirectory
                )
            )
        }
    }

    suspend fun recordRecent(file: File) = withContext(Dispatchers.IO) {
        if (file.exists()) {
            recentDao.insertRecent(
                RecentEntity(
                    path = file.absolutePath,
                    name = file.name,
                    isDirectory = file.isDirectory,
                    size = if (file.isDirectory) 0L else file.length()
                )
            )
        }
    }

    suspend fun clearRecents() = withContext(Dispatchers.IO) {
        recentDao.clearAllRecents()
    }

    private fun copyDirectory(source: File, target: File) {
        if (!target.exists()) target.mkdirs()
        val files = source.listFiles() ?: return
        for (f in files) {
            val dest = File(target, f.name)
            if (f.isDirectory) {
                copyDirectory(f, dest)
            } else {
                f.copyTo(dest, overwrite = true)
            }
        }
    }

    private fun deleteRecursively(file: File) {
        val files = file.listFiles()
        if (files != null) {
            for (f in files) {
                if (f.isDirectory) deleteRecursively(f) else f.delete()
            }
        }
        file.delete()
    }

    private fun computeFolderSize(dir: File): Long {
        var total = 0L
        val files = dir.listFiles() ?: return 0L
        for (f in files) {
            total += if (f.isDirectory) computeFolderSize(f) else f.length()
        }
        return total
    }
}
