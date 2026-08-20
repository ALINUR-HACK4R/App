package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FileItem
import com.example.model.SortDirection
import com.example.model.SortField
import com.example.model.SortOption
import com.example.model.ViewType
import com.example.ui.components.BreadcrumbBar
import com.example.ui.components.FileGridItem
import com.example.ui.components.FileListItem
import com.example.viewmodel.FileManagerViewModel
import java.io.File

@Composable
fun ExplorerScreen(
    viewModel: FileManagerViewModel,
    files: List<FileItem>,
    breadcrumbs: List<File>,
    viewType: ViewType,
    sortOption: SortOption,
    selectedItems: Set<String>,
    searchQuery: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isSelectionMode = selectedItems.isNotEmpty()

    var showSortMenu by remember { mutableStateOf(false) }
    var showCreateMenu by remember { mutableStateOf(false) }
    var isSearchExpanded by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Controls Bar / Search Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                    if (isSelectionMode) {
                        // Multi-selection Action Bar
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { viewModel.clearSelection() },
                                    modifier = Modifier.testTag("clear_selection_button")
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Cancel Selection")
                                }
                                Text(
                                    text = "${selectedItems.size} selected",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { viewModel.selectAll() },
                                    modifier = Modifier.testTag("select_all_button")
                                ) {
                                    Icon(Icons.Default.SelectAll, contentDescription = "Select All")
                                }
                                IconButton(
                                    onClick = { viewModel.copySelected() },
                                    modifier = Modifier.testTag("batch_copy_button")
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy")
                                }
                                IconButton(
                                    onClick = { viewModel.cutSelected() },
                                    modifier = Modifier.testTag("batch_cut_button")
                                ) {
                                    Icon(Icons.Default.ContentCut, contentDescription = "Cut")
                                }
                                IconButton(
                                    onClick = { viewModel.promptZip(viewModel.getSelectedFileItems()) },
                                    modifier = Modifier.testTag("batch_zip_button")
                                ) {
                                    Icon(Icons.Default.Archive, contentDescription = "Zip")
                                }
                                IconButton(
                                    onClick = { viewModel.promptDelete(viewModel.getSelectedFileItems()) },
                                    modifier = Modifier.testTag("batch_delete_button")
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    } else {
                        // Normal Toolbar
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (!isSearchExpanded) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "ALINUR STUDIO",
                                                fontWeight = FontWeight.Black,
                                                fontSize = 18.sp,
                                                letterSpacing = 1.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                modifier = Modifier.clickable { viewModel.openIntro() }
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.AutoAwesome,
                                                        contentDescription = "Studio Intro",
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(3.dp))
                                                    Text(
                                                        text = "INTRO",
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = "Files & Previews Explorer",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            // Search bar when expanded or Icon
                            if (isSearchExpanded) {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { viewModel.setSearchQuery(it) },
                                    placeholder = { Text("Search files & folders...") },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                    trailingIcon = {
                                        IconButton(onClick = {
                                            viewModel.setSearchQuery("")
                                            isSearchExpanded = false
                                        }) {
                                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp)
                                        .testTag("search_text_input")
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (!isSearchExpanded) {
                                    IconButton(
                                        onClick = { isSearchExpanded = true },
                                        modifier = Modifier.testTag("open_search_button")
                                    ) {
                                        Icon(Icons.Default.Search, contentDescription = "Search")
                                    }
                                }

                                IconButton(
                                    onClick = { viewModel.toggleViewType() },
                                    modifier = Modifier.testTag("toggle_view_type_button")
                                ) {
                                    Icon(
                                        imageVector = if (viewType == ViewType.LIST) Icons.Default.GridView else Icons.Default.ViewList,
                                        contentDescription = "Switch View"
                                    )
                                }

                                Box {
                                    IconButton(
                                        onClick = { showSortMenu = true },
                                        modifier = Modifier.testTag("sort_button")
                                    ) {
                                        Icon(Icons.Default.Sort, contentDescription = "Sort")
                                    }

                                    SortDropdownMenu(
                                        expanded = showSortMenu,
                                        onDismiss = { showSortMenu = false },
                                        currentSort = sortOption,
                                        onSelectSort = { viewModel.setSortOption(it) }
                                    )
                                }

                                IconButton(
                                    onClick = { viewModel.refreshCurrentDirectory() },
                                    modifier = Modifier.testTag("refresh_button")
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                                }
                            }
                        }
                    }
                }
            }

            // Breadcrumbs Bar
            BreadcrumbBar(
                breadcrumbs = breadcrumbs,
                rootStorageDir = viewModel.currentDirectory.value,
                onNavigateTo = { viewModel.navigateToBreadcrumb(it) },
                onNavigateUp = { viewModel.navigateUp() }
            )

            // Files Content Area
            if (files.isEmpty()) {
                EmptyFolderState(
                    searchQuery = searchQuery,
                    onCreateFolder = { viewModel.openCreateFolderDialog() },
                    onCreateFile = { viewModel.openCreateFileDialog() }
                )
            } else {
                if (viewType == ViewType.LIST) {
                    LazyColumn(
                        contentPadding = PaddingValues(top = 4.dp, bottom = 88.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("file_lazy_list")
                    ) {
                        items(files, key = { it.path }) { item ->
                            val isSelected = selectedItems.contains(item.path)
                            FileListItem(
                                item = item,
                                isSelected = isSelected,
                                isSelectionMode = isSelectionMode,
                                onClick = { viewModel.onFileClicked(item, context) },
                                onLongClick = { viewModel.toggleSelection(item) },
                                onToggleSelect = { viewModel.toggleSelection(item) },
                                onToggleFavorite = { viewModel.toggleFavorite(item) },
                                onRename = { viewModel.openRenameDialog(item) },
                                onCopy = { viewModel.copySelected() },
                                onCut = { viewModel.cutSelected() },
                                onDetails = { viewModel.openFileDetails(item) },
                                onZip = { viewModel.promptZip(listOf(item)) },
                                onExtract = { viewModel.extractZip(item) },
                                onDelete = { viewModel.promptDelete(listOf(item)) },
                                onShare = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "*/*"
                                        putExtra(Intent.EXTRA_STREAM, Uri.fromFile(item.file))
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share ${item.name}"))
                                }
                            )
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 130.dp),
                        contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 88.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("file_lazy_grid")
                    ) {
                        items(files, key = { it.path }) { item ->
                            val isSelected = selectedItems.contains(item.path)
                            FileGridItem(
                                item = item,
                                isSelected = isSelected,
                                isSelectionMode = isSelectionMode,
                                onClick = { viewModel.onFileClicked(item, context) },
                                onLongClick = { viewModel.toggleSelection(item) },
                                onToggleSelect = { viewModel.toggleSelection(item) },
                                onToggleFavorite = { viewModel.toggleFavorite(item) },
                                onRename = { viewModel.openRenameDialog(item) },
                                onCopy = { viewModel.copySelected() },
                                onCut = { viewModel.cutSelected() },
                                onDetails = { viewModel.openFileDetails(item) },
                                onZip = { viewModel.promptZip(listOf(item)) },
                                onExtract = { viewModel.extractZip(item) },
                                onDelete = { viewModel.promptDelete(listOf(item)) },
                                onShare = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "*/*"
                                        putExtra(Intent.EXTRA_STREAM, Uri.fromFile(item.file))
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share ${item.name}"))
                                }
                            )
                        }
                    }
                }
            }
        }

        // Floating Action Button for Create (Folder or File)
        if (!isSelectionMode) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 20.dp)
            ) {
                FloatingActionButton(
                    onClick = { showCreateMenu = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("create_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add New")
                }

                DropdownMenu(
                    expanded = showCreateMenu,
                    onDismissRequest = { showCreateMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("New Folder") },
                        leadingIcon = { Icon(Icons.Default.CreateNewFolder, contentDescription = null) },
                        onClick = {
                            showCreateMenu = false
                            viewModel.openCreateFolderDialog()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("New File") },
                        leadingIcon = { Icon(Icons.Default.Description, contentDescription = null) },
                        onClick = {
                            showCreateMenu = false
                            viewModel.openCreateFileDialog()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SortDropdownMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    currentSort: SortOption,
    onSelectSort: (SortOption) -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        val options = listOf(
            Pair("Name (A to Z)", SortOption(SortField.NAME, SortDirection.ASCENDING)),
            Pair("Name (Z to A)", SortOption(SortField.NAME, SortDirection.DESCENDING)),
            Pair("Date (Newest first)", SortOption(SortField.DATE, SortDirection.DESCENDING)),
            Pair("Date (Oldest first)", SortOption(SortField.DATE, SortDirection.ASCENDING)),
            Pair("Size (Largest first)", SortOption(SortField.SIZE, SortDirection.DESCENDING)),
            Pair("Size (Smallest first)", SortOption(SortField.SIZE, SortDirection.ASCENDING)),
            Pair("File Type", SortOption(SortField.TYPE, SortDirection.ASCENDING))
        )

        options.forEach { (label, option) ->
            val isSelected = currentSort == option
            DropdownMenuItem(
                text = {
                    Text(
                        text = label,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                },
                leadingIcon = {
                    if (isSelected) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                },
                onClick = {
                    onSelectSort(option)
                    onDismiss()
                }
            )
        }
    }
}

@Composable
fun EmptyFolderState(
    searchQuery: String,
    onCreateFolder: () -> Unit,
    onCreateFile: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp)
            .testTag("empty_folder_state")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
        ) {
            Icon(
                imageVector = Icons.Default.FolderOpen,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (searchQuery.isNotBlank()) "No matching files found" else "This folder is empty",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (searchQuery.isNotBlank()) "Try searching for a different keyword"
            else "Create a new folder or file to get started",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (searchQuery.isBlank()) {
            Spacer(modifier = Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onCreateFolder,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.CreateNewFolder, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New Folder")
                }
                Button(
                    onClick = onCreateFile,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New File")
                }
            }
        }
    }
}
