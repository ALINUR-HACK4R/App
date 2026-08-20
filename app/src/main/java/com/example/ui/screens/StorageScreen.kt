package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FileItem
import com.example.model.StorageStats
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
fun StorageScreen(
    viewModel: FileManagerViewModel,
    stats: StorageStats,
    trashCount: Int,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().testTag("storage_screen")) {
        // Top Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.PieChart,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Storage Analysis",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(
                    onClick = { viewModel.refreshStorageStats() },
                    modifier = Modifier.testTag("storage_refresh_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Main Storage Usage Overview Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text(
                                    text = "Internal Storage",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${stats.formattedUsed} used of ${stats.formattedTotal}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                val pct = (stats.usedPercentage * 100).toInt()
                                Text(
                                    text = "$pct%",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Multi-segment storage bar
                        StorageMultiBar(stats = stats)

                        Spacer(modifier = Modifier.height(16.dp))

                        // Quick info badges
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            StorageStatBadge("Free Space", stats.formattedFree, AudioGreen)
                            StorageStatBadge("Total Files", "${stats.totalFilesCount}", SophisticatedPurple)
                            StorageStatBadge("Total Folders", "${stats.totalFoldersCount}", FolderYellow)
                        }
                    }
                }
            }

            // Quick Cleanup Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(
                                    Icons.Default.CleaningServices,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Quick Junk Cleaner",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = if (trashCount > 0) "$trashCount item(s) in Trash bin" else "Purge temp cache & junk files",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                )
                            }
                        }

                        Button(
                            onClick = { viewModel.cleanJunkFiles() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("clean_now_button")
                        ) {
                            Text("Clean Now", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Category breakdown cards list
            item {
                Text(
                    text = "Storage by File Type",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CategoryStorageRow("Documents & Text", stats.documentsBytes, stats.totalBytes, Icons.Default.Description, DocBlue)
                    CategoryStorageRow("Images & Photos", stats.imagesBytes, stats.totalBytes, Icons.Default.Image, ImagePurple)
                    CategoryStorageRow("Audio & Music", stats.audioBytes, stats.totalBytes, Icons.Default.Audiotrack, AudioGreen)
                    CategoryStorageRow("Videos & Movies", stats.videosBytes, stats.totalBytes, Icons.Default.VideoFile, VideoPink)
                    CategoryStorageRow("Code & Scripts", stats.codeBytes, stats.totalBytes, Icons.Default.Code, CodeCyan)
                    CategoryStorageRow("Archives & ZIPs", stats.archivesBytes, stats.totalBytes, Icons.Default.Archive, ArchiveOrange)
                }
            }

            item {
                Spacer(modifier = Modifier.height(60.dp))
            }
        }
    }
}

@Composable
fun StorageMultiBar(stats: StorageStats) {
    val total = stats.totalBytes.toFloat().coerceAtLeast(1f)
    val docWeight = stats.documentsBytes / total
    val imgWeight = stats.imagesBytes / total
    val audWeight = stats.audioBytes / total
    val vidWeight = stats.videosBytes / total
    val codWeight = stats.codeBytes / total
    val arcWeight = stats.archivesBytes / total
    val freeWeight = (stats.freeBytes / total).coerceAtLeast(0.05f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(14.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        if (docWeight > 0.01f) Box(modifier = Modifier.weight(docWeight.coerceAtLeast(0.01f)).background(DocBlue))
        if (imgWeight > 0.01f) Box(modifier = Modifier.weight(imgWeight.coerceAtLeast(0.01f)).background(ImagePurple))
        if (audWeight > 0.01f) Box(modifier = Modifier.weight(audWeight.coerceAtLeast(0.01f)).background(AudioGreen))
        if (vidWeight > 0.01f) Box(modifier = Modifier.weight(vidWeight.coerceAtLeast(0.01f)).background(VideoPink))
        if (codWeight > 0.01f) Box(modifier = Modifier.weight(codWeight.coerceAtLeast(0.01f)).background(CodeCyan))
        if (arcWeight > 0.01f) Box(modifier = Modifier.weight(arcWeight.coerceAtLeast(0.01f)).background(ArchiveOrange))
        Box(modifier = Modifier.weight(freeWeight).background(MaterialTheme.colorScheme.surfaceVariant))
    }
}

@Composable
fun StorageStatBadge(label: String, value: String, accentColor: Color) {
    Surface(
        color = accentColor.copy(alpha = 0.12f),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = accentColor)
        }
    }
}

@Composable
fun CategoryStorageRow(
    title: String,
    bytes: Long,
    totalBytes: Long,
    icon: ImageVector,
    color: Color
) {
    val fraction = if (totalBytes > 0) (bytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color.copy(alpha = 0.15f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = title,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = FileItem.formatFileSize(bytes),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = color
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                LinearProgressIndicator(
                    progress = { fraction },
                    color = color,
                    trackColor = color.copy(alpha = 0.15f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
            }
        }
    }
}
