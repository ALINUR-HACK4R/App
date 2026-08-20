package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AudioPlayerCard
import com.example.ui.components.ClipboardBar
import com.example.ui.components.CreateFileDialog
import com.example.ui.components.CreateFolderDialog
import com.example.ui.components.DeleteConfirmDialog
import com.example.ui.components.FileDetailsDialog
import com.example.ui.components.ImageViewerDialog
import com.example.ui.components.PdfViewerDialog
import com.example.ui.components.RenameDialog
import com.example.ui.components.TextEditorDialog
import com.example.ui.components.ZipCompressDialog
import com.example.viewmodel.FileManagerViewModel

@Composable
fun MainAppScreen(
    viewModel: FileManagerViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Observe state
    val showIntro by viewModel.showIntro.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val currentFiles by viewModel.currentFiles.collectAsStateWithLifecycle()
    val breadcrumbs by viewModel.breadcrumbs.collectAsStateWithLifecycle()
    val viewType by viewModel.viewType.collectAsStateWithLifecycle()
    val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()
    val selectedItems by viewModel.selectedItems.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val clipboardState by viewModel.clipboardState.collectAsStateWithLifecycle()
    val storageStats by viewModel.storageStats.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val categoryFiles by viewModel.categoryFiles.collectAsStateWithLifecycle()
    val recentFiles by viewModel.recents.collectAsStateWithLifecycle()
    val favoriteFiles by viewModel.favorites.collectAsStateWithLifecycle()
    val trashList by viewModel.trashList.collectAsStateWithLifecycle()
    val toastMsg by viewModel.toastMessage.collectAsStateWithLifecycle()

    // Dialog States
    val showCreateFolder by viewModel.showCreateFolderDialog.collectAsStateWithLifecycle()
    val showCreateFile by viewModel.showCreateFileDialog.collectAsStateWithLifecycle()
    val renameTarget by viewModel.renameTarget.collectAsStateWithLifecycle()
    val zipTarget by viewModel.zipTarget.collectAsStateWithLifecycle()
    val deleteTarget by viewModel.deleteTarget.collectAsStateWithLifecycle()
    val activeDetails by viewModel.activeDetailsFile.collectAsStateWithLifecycle()
    val detailsChecksum by viewModel.detailsChecksum.collectAsStateWithLifecycle()
    val activePdfPreview by viewModel.activePdfFile.collectAsStateWithLifecycle()
    val activeTextEditor by viewModel.activeTextEditorFile.collectAsStateWithLifecycle()
    val textEditorContent by viewModel.textEditorContent.collectAsStateWithLifecycle()
    val activeImagePreview by viewModel.activeImagePreviewFile.collectAsStateWithLifecycle()
    val activeAudioFile by viewModel.activeAudioFile.collectAsStateWithLifecycle()

    // Show ALINUR STUDIO Intro Screen if active
    if (showIntro) {
        AlinurStudioIntroScreen(
            onEnterStudio = { viewModel.closeIntro() },
            modifier = modifier
        )
        return
    }

    // Toast listener
    LaunchedEffect(toastMsg) {
        toastMsg?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.consumeToast()
        }
    }

    // Back handling: If in deep folder, navigate up
    BackHandler(enabled = selectedTab == 0 && breadcrumbs.size > 1) {
        viewModel.navigateUp()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                modifier = Modifier.testTag("main_navigation_bar")
            ) {
                // Tab 0: Explorer
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { viewModel.setSelectedTab(0) },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == 0) Icons.Filled.Folder else Icons.Outlined.Folder,
                            contentDescription = "Browse"
                        )
                    },
                    label = { Text("Browse", fontSize = 12.sp, fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal) },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedIconColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("nav_tab_browse")
                )

                // Tab 1: Categories
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { viewModel.setSelectedTab(1) },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == 1) Icons.Filled.Category else Icons.Outlined.Category,
                            contentDescription = "Categories"
                        )
                    },
                    label = { Text("Categories", fontSize = 12.sp, fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal) },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedIconColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("nav_tab_categories")
                )

                // Tab 2: Storage
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { viewModel.setSelectedTab(2) },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == 2) Icons.Filled.PieChart else Icons.Outlined.PieChart,
                            contentDescription = "Storage"
                        )
                    },
                    label = { Text("Storage", fontSize = 12.sp, fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal) },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedIconColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("nav_tab_storage")
                )

                // Tab 3: Trash
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { viewModel.setSelectedTab(3) },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (trashList.isNotEmpty()) {
                                    Badge(containerColor = MaterialTheme.colorScheme.error) {
                                        Text("${trashList.size}")
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (selectedTab == 3) Icons.Filled.Delete else Icons.Outlined.Delete,
                                contentDescription = "Trash"
                            )
                        }
                    },
                    label = { Text("Trash", fontSize = 12.sp, fontWeight = if (selectedTab == 3) FontWeight.Bold else FontWeight.Normal) },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedIconColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("nav_tab_trash")
                )
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val displayFiles = if (searchQuery.isNotBlank()) searchResults else currentFiles

            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "tab_switch"
            ) { tab ->
                when (tab) {
                    0 -> ExplorerScreen(
                        viewModel = viewModel,
                        files = displayFiles,
                        breadcrumbs = breadcrumbs,
                        viewType = viewType,
                        sortOption = sortOption,
                        selectedItems = selectedItems,
                        searchQuery = searchQuery
                    )
                    1 -> CategoryScreen(
                        viewModel = viewModel,
                        selectedCategory = selectedCategory,
                        categoryFiles = categoryFiles,
                        recentFiles = recentFiles,
                        favoriteFiles = favoriteFiles,
                        viewType = viewType
                    )
                    2 -> StorageScreen(
                        viewModel = viewModel,
                        stats = storageStats,
                        trashCount = trashList.size
                    )
                    3 -> TrashScreen(
                        viewModel = viewModel,
                        trashItems = trashList
                    )
                }
            }

            // Floating Clipboard Bar
            ClipboardBar(
                clipboardState = clipboardState,
                onPaste = { viewModel.pasteClipboard() },
                onCancel = { viewModel.clearClipboard() },
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            // Active Audio Player Card
            activeAudioFile?.let { audioFile ->
                AudioPlayerCard(
                    item = audioFile,
                    onDismiss = { viewModel.closeAudioPlayer() },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }

    // Modal & Dialog Hosts
    if (showCreateFolder) {
        CreateFolderDialog(
            onDismiss = { viewModel.closeCreateFolderDialog() },
            onConfirm = { viewModel.createFolder(it) }
        )
    }

    if (showCreateFile) {
        CreateFileDialog(
            onDismiss = { viewModel.closeCreateFileDialog() },
            onConfirm = { name, content -> viewModel.createFile(name, content) }
        )
    }

    renameTarget?.let { item ->
        RenameDialog(
            item = item,
            onDismiss = { viewModel.closeRenameDialog() },
            onConfirm = { viewModel.renameFile(it) }
        )
    }

    deleteTarget?.let { items ->
        DeleteConfirmDialog(
            items = items,
            onDismiss = { viewModel.closeDeleteDialog() },
            onConfirm = { viewModel.deleteConfirmed() }
        )
    }

    zipTarget?.let { items ->
        ZipCompressDialog(
            items = items,
            onDismiss = { viewModel.closeZipDialog() },
            onConfirm = { viewModel.compressFiles(it) }
        )
    }

    activeDetails?.let { item ->
        FileDetailsDialog(
            item = item,
            checksums = detailsChecksum,
            onDismiss = { viewModel.closeFileDetails() }
        )
    }

    activePdfPreview?.let { item ->
        PdfViewerDialog(
            item = item,
            onDismiss = { viewModel.closePdfPreview() }
        )
    }

    activeTextEditor?.let { item ->
        TextEditorDialog(
            item = item,
            content = textEditorContent,
            onContentChange = { viewModel.updateEditorContent(it) },
            onSave = { viewModel.saveEditorContent() },
            onDismiss = { viewModel.closeTextEditor() }
        )
    }

    activeImagePreview?.let { item ->
        ImageViewerDialog(
            item = item,
            onDismiss = { viewModel.closeImagePreview() }
        )
    }
}
