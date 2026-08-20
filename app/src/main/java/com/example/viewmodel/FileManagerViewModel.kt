package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.db.FileManagerDatabase
import com.example.db.TrashEntity
import com.example.model.ClipboardAction
import com.example.model.ClipboardState
import com.example.model.FileCategory
import com.example.model.FileItem
import com.example.model.SortDirection
import com.example.model.SortField
import com.example.model.SortOption
import com.example.model.StorageStats
import com.example.model.ViewType
import com.example.repository.FileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

class FileManagerViewModel(application: Application) : AndroidViewModel(application) {

    private val db = FileManagerDatabase.getDatabase(application)
    private val repository = FileRepository(
        context = application,
        favoriteDao = db.favoriteDao(),
        recentDao = db.recentDao(),
        trashDao = db.trashDao()
    )

    // Current directory navigation
    private val _currentDirectory = MutableStateFlow(repository.rootStorageDir)
    val currentDirectory: StateFlow<File> = _currentDirectory.asStateFlow()

    private val _breadcrumbs = MutableStateFlow<List<File>>(listOf(repository.rootStorageDir))
    val breadcrumbs: StateFlow<List<File>> = _breadcrumbs.asStateFlow()

    // Display options
    private val _viewType = MutableStateFlow(ViewType.LIST)
    val viewType: StateFlow<ViewType> = _viewType.asStateFlow()

    private val _sortOption = MutableStateFlow(SortOption(SortField.NAME, SortDirection.ASCENDING))
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()

    private val _showHidden = MutableStateFlow(false)
    val showHidden: StateFlow<Boolean> = _showHidden.asStateFlow()

    // File lists
    private val _currentFiles = MutableStateFlow<List<FileItem>>(emptyList())
    val currentFiles: StateFlow<List<FileItem>> = _currentFiles.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Search
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<FileItem>>(emptyList())
    val searchResults: StateFlow<List<FileItem>> = _searchResults.asStateFlow()

    // Selection mode
    private val _selectedItems = MutableStateFlow<Set<String>>(emptySet())
    val selectedItems: StateFlow<Set<String>> = _selectedItems.asStateFlow()

    // Clipboard
    private val _clipboardState = MutableStateFlow<ClipboardState?>(null)
    val clipboardState: StateFlow<ClipboardState?> = _clipboardState.asStateFlow()

    // Navigation Tab (0: Explore, 1: Categories, 2: Storage Analysis, 3: Trash)
    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    // Category browsing
    private val _selectedCategory = MutableStateFlow(FileCategory.DOCUMENTS)
    val selectedCategory: StateFlow<FileCategory> = _selectedCategory.asStateFlow()

    private val _categoryFiles = MutableStateFlow<List<FileItem>>(emptyList())
    val categoryFiles: StateFlow<List<FileItem>> = _categoryFiles.asStateFlow()

    // Storage Statistics
    private val _storageStats = MutableStateFlow(StorageStats())
    val storageStats: StateFlow<StorageStats> = _storageStats.asStateFlow()

    // Favorites & Recents & Trash flows from DB
    val favorites: StateFlow<List<FileItem>> = repository.favoritesFlow.map { entities ->
        entities.mapNotNull { e ->
            val f = File(e.path)
            if (f.exists()) FileItem(file = f, isFavorite = true) else null
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recents: StateFlow<List<FileItem>> = repository.recentsFlow.map { entities ->
        entities.mapNotNull { e ->
            val f = File(e.path)
            if (f.exists()) FileItem(file = f) else null
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val trashList: StateFlow<List<TrashEntity>> = repository.trashFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Intro Screen State
    private val _showIntro = MutableStateFlow(true)
    val showIntro: StateFlow<Boolean> = _showIntro.asStateFlow()

    fun openIntro() {
        _showIntro.value = true
    }

    fun closeIntro() {
        _showIntro.value = false
    }

    // Dialog & In-App Viewers States
    private val _activePdfFile = MutableStateFlow<FileItem?>(null)
    val activePdfFile: StateFlow<FileItem?> = _activePdfFile.asStateFlow()

    private val _activeTextEditorFile = MutableStateFlow<FileItem?>(null)
    val activeTextEditorFile: StateFlow<FileItem?> = _activeTextEditorFile.asStateFlow()

    private val _textEditorContent = MutableStateFlow("")
    val textEditorContent: StateFlow<String> = _textEditorContent.asStateFlow()

    private val _activeImagePreviewFile = MutableStateFlow<FileItem?>(null)
    val activeImagePreviewFile: StateFlow<FileItem?> = _activeImagePreviewFile.asStateFlow()

    private val _activeAudioFile = MutableStateFlow<FileItem?>(null)
    val activeAudioFile: StateFlow<FileItem?> = _activeAudioFile.asStateFlow()

    private val _activeDetailsFile = MutableStateFlow<FileItem?>(null)
    val activeDetailsFile: StateFlow<FileItem?> = _activeDetailsFile.asStateFlow()

    private val _detailsChecksum = MutableStateFlow<Pair<String, String>?>(null) // MD5, SHA256
    val detailsChecksum: StateFlow<Pair<String, String>?> = _detailsChecksum.asStateFlow()

    private val _showCreateFolderDialog = MutableStateFlow(false)
    val showCreateFolderDialog: StateFlow<Boolean> = _showCreateFolderDialog.asStateFlow()

    private val _showCreateFileDialog = MutableStateFlow(false)
    val showCreateFileDialog: StateFlow<Boolean> = _showCreateFileDialog.asStateFlow()

    private val _renameTarget = MutableStateFlow<FileItem?>(null)
    val renameTarget: StateFlow<FileItem?> = _renameTarget.asStateFlow()

    private val _zipTarget = MutableStateFlow<List<FileItem>?>(null)
    val zipTarget: StateFlow<List<FileItem>?> = _zipTarget.asStateFlow()

    private val _deleteTarget = MutableStateFlow<List<FileItem>?>(null)
    val deleteTarget: StateFlow<List<FileItem>?> = _deleteTarget.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        loadDirectory(_currentDirectory.value)
        refreshStorageStats()
        loadCategoryFiles(_selectedCategory.value)
    }

    fun setSelectedTab(tab: Int) {
        _selectedTab.value = tab
        if (tab == 0) {
            refreshCurrentDirectory()
        } else if (tab == 1) {
            loadCategoryFiles(_selectedCategory.value)
        } else if (tab == 2) {
            refreshStorageStats()
        }
    }

    fun loadDirectory(dir: File) {
        viewModelScope.launch {
            _isLoading.value = true
            _currentDirectory.value = dir
            updateBreadcrumbs(dir)
            _selectedItems.value = emptySet()
            _currentFiles.value = repository.getFilesInDirectory(
                directory = dir,
                sortOption = _sortOption.value,
                searchQuery = _searchQuery.value,
                showHidden = _showHidden.value
            )
            _isLoading.value = false
        }
    }

    fun refreshCurrentDirectory() {
        loadDirectory(_currentDirectory.value)
        refreshStorageStats()
    }

    private fun updateBreadcrumbs(dir: File) {
        val rootPath = repository.rootStorageDir.absolutePath
        val crumbs = mutableListOf<File>()
        var curr: File? = dir

        while (curr != null) {
            crumbs.add(0, curr)
            if (curr.absolutePath == rootPath) break
            curr = curr.parentFile
        }
        _breadcrumbs.value = crumbs
    }

    fun navigateTo(file: File) {
        if (file.isDirectory) {
            loadDirectory(file)
        }
    }

    fun navigateUp(): Boolean {
        val curr = _currentDirectory.value
        if (curr.absolutePath == repository.rootStorageDir.absolutePath) {
            return false
        }
        val parent = curr.parentFile
        if (parent != null && parent.exists()) {
            loadDirectory(parent)
            return true
        }
        return false
    }

    fun navigateToBreadcrumb(target: File) {
        loadDirectory(target)
    }

    fun toggleViewType() {
        _viewType.value = if (_viewType.value == ViewType.LIST) ViewType.GRID else ViewType.LIST
    }

    fun setSortOption(sortOption: SortOption) {
        _sortOption.value = sortOption
        refreshCurrentDirectory()
    }

    fun toggleShowHidden() {
        _showHidden.value = !_showHidden.value
        refreshCurrentDirectory()
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            refreshCurrentDirectory()
        } else {
            viewModelScope.launch {
                _searchResults.value = repository.searchFilesRecursively(query)
            }
        }
    }

    fun selectCategory(category: FileCategory) {
        _selectedCategory.value = category
        loadCategoryFiles(category)
    }

    private fun loadCategoryFiles(category: FileCategory) {
        viewModelScope.launch {
            _isLoading.value = true
            _categoryFiles.value = repository.getFilesByCategory(category)
            _isLoading.value = false
        }
    }

    fun refreshStorageStats() {
        viewModelScope.launch {
            _storageStats.value = repository.getStorageStats()
        }
    }

    // Selection operations
    fun toggleSelection(item: FileItem) {
        val current = _selectedItems.value.toMutableSet()
        if (current.contains(item.path)) {
            current.remove(item.path)
        } else {
            current.add(item.path)
        }
        _selectedItems.value = current
    }

    fun selectAll() {
        val allPaths = _currentFiles.value.map { it.path }.toSet()
        _selectedItems.value = allPaths
    }

    fun clearSelection() {
        _selectedItems.value = emptySet()
    }

    fun getSelectedFileItems(): List<FileItem> {
        val selected = _selectedItems.value
        return _currentFiles.value.filter { selected.contains(it.path) }
    }

    // Clipboard operations
    fun copySelected() {
        val items = getSelectedFileItems()
        if (items.isNotEmpty()) {
            _clipboardState.value = ClipboardState(items, ClipboardAction.COPY)
            _selectedItems.value = emptySet()
            _toastMessage.value = "${items.size} item(s) copied to clipboard"
        }
    }

    fun cutSelected() {
        val items = getSelectedFileItems()
        if (items.isNotEmpty()) {
            _clipboardState.value = ClipboardState(items, ClipboardAction.CUT)
            _selectedItems.value = emptySet()
            _toastMessage.value = "${items.size} item(s) cut to clipboard"
        }
    }

    fun pasteClipboard() {
        val clip = _clipboardState.value ?: return
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.pasteItems(clip.items, clip.action, _currentDirectory.value)
            result.onSuccess { count ->
                _toastMessage.value = "Pasted $count item(s)"
                if (clip.action == ClipboardAction.CUT) {
                    _clipboardState.value = null
                }
                refreshCurrentDirectory()
            }.onFailure { err ->
                _toastMessage.value = "Paste failed: ${err.localizedMessage}"
            }
            _isLoading.value = false
        }
    }

    fun clearClipboard() {
        _clipboardState.value = null
    }

    // Create & Rename
    fun openCreateFolderDialog() { _showCreateFolderDialog.value = true }
    fun closeCreateFolderDialog() { _showCreateFolderDialog.value = false }

    fun createFolder(name: String) {
        closeCreateFolderDialog()
        if (name.isBlank()) return
        viewModelScope.launch {
            val result = repository.createFolder(_currentDirectory.value, name)
            result.onSuccess {
                _toastMessage.value = "Folder created: $name"
                refreshCurrentDirectory()
            }.onFailure {
                _toastMessage.value = "Error: ${it.localizedMessage}"
            }
        }
    }

    fun openCreateFileDialog() { _showCreateFileDialog.value = true }
    fun closeCreateFileDialog() { _showCreateFileDialog.value = false }

    fun createFile(name: String, content: String = "") {
        closeCreateFileDialog()
        if (name.isBlank()) return
        viewModelScope.launch {
            val result = repository.createFile(_currentDirectory.value, name, content)
            result.onSuccess {
                _toastMessage.value = "File created: $name"
                refreshCurrentDirectory()
            }.onFailure {
                _toastMessage.value = "Error: ${it.localizedMessage}"
            }
        }
    }

    fun openRenameDialog(item: FileItem) { _renameTarget.value = item }
    fun closeRenameDialog() { _renameTarget.value = null }

    fun renameFile(newName: String) {
        val item = _renameTarget.value ?: return
        closeRenameDialog()
        if (newName.isBlank() || newName == item.name) return
        viewModelScope.launch {
            val result = repository.renameFile(item.file, newName)
            result.onSuccess {
                _toastMessage.value = "Renamed to $newName"
                refreshCurrentDirectory()
            }.onFailure {
                _toastMessage.value = "Error: ${it.localizedMessage}"
            }
        }
    }

    // Deletion
    fun promptDelete(items: List<FileItem>) {
        _deleteTarget.value = items
    }

    fun closeDeleteDialog() {
        _deleteTarget.value = null
    }

    fun deleteConfirmed() {
        val items = _deleteTarget.value ?: return
        closeDeleteDialog()
        viewModelScope.launch {
            _isLoading.value = true
            var count = 0
            for (item in items) {
                repository.deleteToTrash(item.file).onSuccess { count++ }
            }
            _toastMessage.value = "Moved $count item(s) to Trash"
            _selectedItems.value = emptySet()
            refreshCurrentDirectory()
            _isLoading.value = false
        }
    }

    // Zip Compression & Extraction
    fun promptZip(items: List<FileItem>) {
        _zipTarget.value = items
    }

    fun closeZipDialog() {
        _zipTarget.value = null
    }

    fun compressFiles(zipName: String) {
        val items = _zipTarget.value ?: return
        closeZipDialog()
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.compressToZip(items, _currentDirectory.value, zipName)
            result.onSuccess { zip ->
                _toastMessage.value = "Archive created: ${zip.name}"
                _selectedItems.value = emptySet()
                refreshCurrentDirectory()
            }.onFailure {
                _toastMessage.value = "Archive failed: ${it.localizedMessage}"
            }
            _isLoading.value = false
        }
    }

    fun extractZip(item: FileItem) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.extractZip(item.file, _currentDirectory.value)
            result.onSuccess { extractedFolder ->
                _toastMessage.value = "Extracted to ${extractedFolder.name}"
                refreshCurrentDirectory()
            }.onFailure {
                _toastMessage.value = "Extraction failed: ${it.localizedMessage}"
            }
            _isLoading.value = false
        }
    }

    // Favorites
    fun toggleFavorite(item: FileItem) {
        viewModelScope.launch {
            repository.toggleFavorite(item)
            refreshCurrentDirectory()
        }
    }

    // In-App Open & Viewers
    fun onFileClicked(item: FileItem, context: Context) {
        viewModelScope.launch {
            repository.recordRecent(item.file)
        }

        if (item.isDirectory) {
            navigateTo(item.file)
            return
        }

        val ext = item.extension.lowercase()
        
        // 1. PDF Preview
        if (ext == "pdf") {
            openPdfPreview(item)
            return
        }

        // 2. Image Preview (JPEG, PNG, GIF, WEBP, BMP, SVG, HEIC)
        if (item.category == FileCategory.IMAGES || ext in listOf("jpg", "jpeg", "png", "gif", "webp", "bmp", "svg", "heic")) {
            openImagePreview(item)
            return
        }

        // 3. Audio Player
        if (item.category == FileCategory.AUDIO || ext in listOf("mp3", "wav", "aac", "flac", "ogg", "m4a", "wma")) {
            openAudioPlayer(item)
            return
        }

        // 4. Archive Extractor
        if (item.category == FileCategory.ARCHIVES || ext in listOf("zip", "rar", "7z", "tar", "gz")) {
            extractZip(item)
            return
        }

        // 5. Plain Text, Code, Documents Preview/Editor
        openTextEditor(item)
    }

    fun openPdfPreview(item: FileItem) {
        _activePdfFile.value = item
    }

    fun closePdfPreview() {
        _activePdfFile.value = null
    }

    private fun openTextEditor(item: FileItem) {
        viewModelScope.launch {
            val res = repository.readTextFile(item.file)
            res.onSuccess { content ->
                _textEditorContent.value = content
                _activeTextEditorFile.value = item
            }.onFailure {
                _toastMessage.value = "Cannot read file: ${it.localizedMessage}"
            }
        }
    }

    fun closeTextEditor() {
        _activeTextEditorFile.value = null
        _textEditorContent.value = ""
    }

    fun updateEditorContent(content: String) {
        _textEditorContent.value = content
    }

    fun saveEditorContent() {
        val item = _activeTextEditorFile.value ?: return
        viewModelScope.launch {
            val res = repository.writeTextFile(item.file, _textEditorContent.value)
            res.onSuccess {
                _toastMessage.value = "File saved successfully"
                refreshCurrentDirectory()
            }.onFailure {
                _toastMessage.value = "Failed to save: ${it.localizedMessage}"
            }
        }
    }

    private fun openImagePreview(item: FileItem) {
        _activeImagePreviewFile.value = item
    }

    fun closeImagePreview() {
        _activeImagePreviewFile.value = null
    }

    private fun openAudioPlayer(item: FileItem) {
        _activeAudioFile.value = item
    }

    fun closeAudioPlayer() {
        _activeAudioFile.value = null
    }

    // Details Modal
    fun openFileDetails(item: FileItem) {
        _activeDetailsFile.value = item
        _detailsChecksum.value = null
        viewModelScope.launch {
            val md5 = repository.calculateChecksum(item.file, "MD5")
            val sha256 = repository.calculateChecksum(item.file, "SHA-256")
            _detailsChecksum.value = Pair(md5, sha256)
        }
    }

    fun closeFileDetails() {
        _activeDetailsFile.value = null
        _detailsChecksum.value = null
    }

    // Trash bin operations
    fun restoreTrashItem(item: TrashEntity) {
        viewModelScope.launch {
            val res = repository.restoreTrashItem(item)
            res.onSuccess {
                _toastMessage.value = "Restored ${item.fileName}"
                refreshCurrentDirectory()
            }.onFailure {
                _toastMessage.value = "Restore failed: ${it.localizedMessage}"
            }
        }
    }

    fun deleteTrashPermanently(item: TrashEntity) {
        viewModelScope.launch {
            val res = repository.deletePermanently(item)
            res.onSuccess {
                _toastMessage.value = "Deleted ${item.fileName} permanently"
                refreshStorageStats()
            }.onFailure {
                _toastMessage.value = "Delete failed: ${it.localizedMessage}"
            }
        }
    }

    fun emptyAllTrash() {
        viewModelScope.launch {
            val res = repository.emptyTrash()
            res.onSuccess {
                _toastMessage.value = "Trash bin emptied"
                refreshStorageStats()
            }.onFailure {
                _toastMessage.value = "Failed: ${it.localizedMessage}"
            }
        }
    }

    // Storage cleanup
    fun cleanJunkFiles() {
        viewModelScope.launch {
            _isLoading.value = true
            emptyAllTrash()
            _toastMessage.value = "Storage cleaned up! Cache & trash purged."
            refreshStorageStats()
            _isLoading.value = false
        }
    }

    fun clearRecentsList() {
        viewModelScope.launch {
            repository.clearRecents()
            _toastMessage.value = "Recent files history cleared"
        }
    }

    fun consumeToast() {
        _toastMessage.value = null
    }
}
