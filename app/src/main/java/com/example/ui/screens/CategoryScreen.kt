package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FileCategory
import com.example.model.FileItem
import com.example.model.ViewType
import com.example.ui.components.FileGridItem
import com.example.ui.components.FileListItem
import com.example.ui.theme.ArchiveOrange
import com.example.ui.theme.AudioGreen
import com.example.ui.theme.CodeCyan
import com.example.ui.theme.DocBlue
import com.example.ui.theme.FolderYellow
import com.example.ui.theme.ImagePurple
import com.example.ui.theme.SophisticatedPurple
import com.example.ui.theme.VideoPink
import com.example.viewmodel.FileManagerViewModel

@Composable
fun CategoryScreen(
    viewModel: FileManagerViewModel,
    selectedCategory: FileCategory,
    categoryFiles: List<FileItem>,
    recentFiles: List<FileItem>,
    favoriteFiles: List<FileItem>,
    viewType: ViewType,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val categories = listOf(
        Pair(FileCategory.DOCUMENTS, Icons.Default.Description to DocBlue),
        Pair(FileCategory.IMAGES, Icons.Default.Image to ImagePurple),
        Pair(FileCategory.AUDIO, Icons.Default.Audiotrack to AudioGreen),
        Pair(FileCategory.VIDEOS, Icons.Default.VideoFile to VideoPink),
        Pair(FileCategory.CODE, Icons.Default.Code to CodeCyan),
        Pair(FileCategory.ARCHIVES, Icons.Default.Archive to ArchiveOrange),
        Pair(FileCategory.FAVORITES, Icons.Default.Star to FolderYellow),
        Pair(FileCategory.RECENT, Icons.Default.Schedule to SophisticatedPurple)
    )

    val activeList = when (selectedCategory) {
        FileCategory.RECENT -> recentFiles
        FileCategory.FAVORITES -> favoriteFiles
        else -> categoryFiles
    }

    Column(modifier = modifier.fillMaxSize().testTag("category_screen")) {
        // Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = "Categories",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (selectedCategory == FileCategory.RECENT && recentFiles.isNotEmpty()) {
                            TextButton(onClick = { viewModel.clearRecentsList() }) {
                                Text("Clear History", fontSize = 12.sp)
                            }
                        }

                        IconButton(
                            onClick = { viewModel.toggleViewType() },
                            modifier = Modifier.testTag("category_toggle_view")
                        ) {
                            Icon(
                                imageVector = if (viewType == ViewType.LIST) Icons.Default.GridView else Icons.Default.ViewList,
                                contentDescription = "Switch View"
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Horizontal scrollable category pill chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { (cat, iconPair) ->
                        val isSelected = selectedCategory == cat
                        val (icon, color) = iconPair

                        Surface(
                            color = if (isSelected) color.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, color) else null,
                            onClick = { viewModel.selectCategory(cat) },
                            modifier = Modifier.testTag("category_chip_${cat.name}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (isSelected) color else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = cat.title,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) color else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // Active Category Title & Count
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text(
                text = "${selectedCategory.title} (${activeList.size})",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Files List
        if (activeList.isEmpty()) {
            EmptyCategoryState(category = selectedCategory)
        } else {
            if (viewType == ViewType.LIST) {
                LazyColumn(
                    contentPadding = PaddingValues(top = 4.dp, bottom = 88.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(activeList, key = { it.path }) { item ->
                        FileListItem(
                            item = item,
                            isSelected = false,
                            isSelectionMode = false,
                            onClick = { viewModel.onFileClicked(item, context) },
                            onLongClick = { viewModel.toggleSelection(item) },
                            onToggleSelect = { },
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
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(activeList, key = { it.path }) { item ->
                        FileGridItem(
                            item = item,
                            isSelected = false,
                            isSelectionMode = false,
                            onClick = { viewModel.onFileClicked(item, context) },
                            onLongClick = { viewModel.toggleSelection(item) },
                            onToggleSelect = { },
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
}

@Composable
fun EmptyCategoryState(category: FileCategory) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Icon(
                imageVector = Icons.Default.Category,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "No ${category.title} found",
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Files matching this category will appear here automatically",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
