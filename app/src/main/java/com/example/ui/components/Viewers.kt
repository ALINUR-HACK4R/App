package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.media.MediaPlayer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.NavigateBefore
import androidx.compose.material.icons.filled.NavigateNext
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.model.FileItem
import com.example.ui.theme.AudioGreen
import com.example.ui.theme.DocBlue
import com.example.ui.theme.FolderYellow
import com.example.ui.theme.SophisticatedPurple
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

// ==========================================
// 1. NATIVE PDF PREVIEW COMPONENT
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfViewerDialog(
    item: FileItem,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var pageCount by remember { mutableIntStateOf(0) }
    var currentPageIndex by remember { mutableIntStateOf(0) }
    var currentBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isLoadingPage by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Zoom & Pan state
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    // Jump to page dialog
    var showJumpDialog by remember { mutableStateOf(false) }
    var jumpPageInput by remember { mutableStateOf("") }

    // Renderer reference holder
    var pdfRendererHolder by remember { mutableStateOf<PdfRenderer?>(null) }
    var pfdHolder by remember { mutableStateOf<ParcelFileDescriptor?>(null) }

    // Initialize PdfRenderer safely
    DisposableEffect(item.path) {
        try {
            val pfd = ParcelFileDescriptor.open(item.file, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = PdfRenderer(pfd)
            pfdHolder = pfd
            pdfRendererHolder = renderer
            pageCount = renderer.pageCount
            currentPageIndex = 0
            errorMessage = null
        } catch (e: Exception) {
            errorMessage = "Unable to open PDF: ${e.localizedMessage ?: "Corrupt or encrypted file"}"
            isLoadingPage = false
        }

        onDispose {
            try {
                pdfRendererHolder?.close()
                pfdHolder?.close()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Render active page to Bitmap
    LaunchedEffect(currentPageIndex, pdfRendererHolder) {
        val renderer = pdfRendererHolder ?: return@LaunchedEffect
        if (pageCount <= 0) return@LaunchedEffect

        isLoadingPage = true
        // Reset scale and offset when switching pages
        scale = 1f
        offset = Offset.Zero

        withContext(Dispatchers.IO) {
            try {
                val page = renderer.openPage(currentPageIndex)
                val densityDpi = context.resources.displayMetrics.densityDpi
                val screenWidth = context.resources.displayMetrics.widthPixels
                
                // Calculate high resolution rendering scale
                val targetWidth = (screenWidth * 1.5f).toInt().coerceAtLeast(1080)
                val aspectRatio = page.height.toFloat() / page.width.toFloat()
                val targetHeight = (targetWidth * aspectRatio).toInt().coerceAtLeast(1080)

                val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
                val canvas = android.graphics.Canvas(bitmap)
                canvas.drawColor(android.graphics.Color.WHITE)

                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                page.close()

                withContext(Dispatchers.Main) {
                    currentBitmap = bitmap
                    isLoadingPage = false
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    errorMessage = "Error rendering page ${currentPageIndex + 1}: ${e.localizedMessage}"
                    isLoadingPage = false
                }
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .testTag("pdf_viewer_dialog"),
            color = Color(0xFF141218)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top App Bar
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = item.name,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (pageCount > 0) {
                                Text(
                                    text = "Page ${currentPageIndex + 1} of $pageCount • ${item.formattedSize}",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                        }
                    },
                    actions = {
                        // Jump to page
                        if (pageCount > 1) {
                            IconButton(onClick = {
                                jumpPageInput = "${currentPageIndex + 1}"
                                showJumpDialog = true
                            }) {
                                Icon(Icons.Default.FindInPage, contentDescription = "Jump to page", tint = Color.White)
                            }
                        }

                        // Share PDF
                        IconButton(onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "application/pdf"
                                putExtra(Intent.EXTRA_STREAM, Uri.fromFile(item.file))
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share PDF"))
                        }) {
                            Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF1E1B24)
                    )
                )

                // Main PDF Rendering Viewport
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(Color(0xFF0F0E13))
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                scale = (scale * zoom).coerceIn(0.8f, 5f)
                                offset = if (scale > 1f) {
                                    Offset(
                                        x = (offset.x + pan.x).coerceIn(-1000f * scale, 1000f * scale),
                                        y = (offset.y + pan.y).coerceIn(-1500f * scale, 1500f * scale)
                                    )
                                } else {
                                    Offset.Zero
                                }
                            }
                        }
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onDoubleTap = {
                                    scale = if (scale > 1.2f) 1f else 2.5f
                                    offset = Offset.Zero
                                }
                            )
                        }
                ) {
                    if (errorMessage != null) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = errorMessage ?: "Failed to load document",
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                fontSize = 14.sp
                            )
                        }
                    } else if (currentBitmap != null) {
                        Image(
                            bitmap = currentBitmap!!.asImageBitmap(),
                            contentDescription = "PDF Page ${currentPageIndex + 1}",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(if (scale <= 1f) 12.dp else 0.dp)
                                .graphicsLayer(
                                    scaleX = scale,
                                    scaleY = scale,
                                    translationX = offset.x,
                                    translationY = offset.y
                                )
                        )
                    }

                    if (isLoadingPage) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = 0.7f))
                        ) {
                            CircularProgressIndicator(
                                color = SophisticatedPurple,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }

                    // Floating Zoom Controls (bottom right of viewport)
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Zoom in
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF2B2930).copy(alpha = 0.85f),
                            modifier = Modifier.size(38.dp)
                        ) {
                            IconButton(onClick = { scale = (scale + 0.5f).coerceAtMost(5f) }) {
                                Icon(Icons.Default.ZoomIn, contentDescription = "Zoom In", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                        // Zoom out
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF2B2930).copy(alpha = 0.85f),
                            modifier = Modifier.size(38.dp)
                        ) {
                            IconButton(onClick = { scale = (scale - 0.5f).coerceAtLeast(0.8f) }) {
                                Icon(Icons.Default.ZoomOut, contentDescription = "Zoom Out", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                        // Reset zoom
                        if (scale != 1f || offset != Offset.Zero) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF2B2930).copy(alpha = 0.85f),
                                modifier = Modifier.size(38.dp)
                            ) {
                                IconButton(onClick = {
                                    scale = 1f
                                    offset = Offset.Zero
                                }) {
                                    Icon(Icons.Default.RestartAlt, contentDescription = "Reset Zoom", tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                // Bottom Page Control Navigation Bar
                if (pageCount > 1) {
                    Surface(
                        color = Color(0xFF1E1B24),
                        tonalElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            // Slider & Page Buttons Row
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                IconButton(
                                    onClick = {
                                        if (currentPageIndex > 0) currentPageIndex--
                                    },
                                    enabled = currentPageIndex > 0
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Previous Page",
                                        tint = if (currentPageIndex > 0) Color.White else Color.Gray
                                    )
                                }

                                Slider(
                                    value = currentPageIndex.toFloat(),
                                    onValueChange = { currentPageIndex = it.toInt() },
                                    valueRange = 0f..(pageCount - 1).toFloat(),
                                    steps = (pageCount - 2).coerceAtLeast(0),
                                    colors = SliderDefaults.colors(
                                        thumbColor = SophisticatedPurple,
                                        activeTrackColor = SophisticatedPurple,
                                        inactiveTrackColor = Color(0xFF49454F)
                                    ),
                                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                                )

                                IconButton(
                                    onClick = {
                                        if (currentPageIndex < pageCount - 1) currentPageIndex++
                                    },
                                    enabled = currentPageIndex < pageCount - 1
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "Next Page",
                                        tint = if (currentPageIndex < pageCount - 1) Color.White else Color.Gray
                                    )
                                }
                            }

                            // Quick Page Badges Carousel
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 4.dp)
                            ) {
                                items(pageCount) { idx ->
                                    val isSelected = idx == currentPageIndex
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (isSelected) SophisticatedPurple else Color(0xFF2B2930),
                                        modifier = Modifier
                                            .clickable { currentPageIndex = idx }
                                    ) {
                                        Text(
                                            text = "${idx + 1}",
                                            color = if (isSelected) Color(0xFF381E72) else Color.White,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Jump to page modal dialog
    if (showJumpDialog) {
        AlertDialog(
            onDismissRequest = { showJumpDialog = false },
            title = { Text("Jump to Page (1 - $pageCount)") },
            text = {
                OutlinedTextField(
                    value = jumpPageInput,
                    onValueChange = { jumpPageInput = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Page Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        val num = jumpPageInput.toIntOrNull()
                        if (num != null && num in 1..pageCount) {
                            currentPageIndex = num - 1
                            showJumpDialog = false
                        }
                    }),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val num = jumpPageInput.toIntOrNull()
                        if (num != null && num in 1..pageCount) {
                            currentPageIndex = num - 1
                            showJumpDialog = false
                        } else {
                            Toast.makeText(context, "Enter a valid page between 1 and $pageCount", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Go")
                }
            },
            dismissButton = {
                TextButton(onClick = { showJumpDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// ==========================================
// 2. ENHANCED IMAGE PREVIEW COMPONENT
// ==========================================

@Composable
fun ImageViewerDialog(
    item: FileItem,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var rotationAngle by remember { mutableFloatStateOf(0f) }
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var showInfoPanel by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .testTag("image_viewer_dialog")
        ) {
            // Main Interactive Zoomable Image
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            scale = (scale * zoom).coerceIn(0.7f, 6f)
                            offset = if (scale > 1f) {
                                Offset(
                                    x = (offset.x + pan.x).coerceIn(-1200f * scale, 1200f * scale),
                                    y = (offset.y + pan.y).coerceIn(-1800f * scale, 1800f * scale)
                                )
                            } else {
                                Offset.Zero
                            }
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = {
                                scale = if (scale > 1.2f) 1f else 2.5f
                                offset = Offset.Zero
                            }
                        )
                    }
            ) {
                AsyncImage(
                    model = item.file,
                    contentDescription = item.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offset.x,
                            translationY = offset.y,
                            rotationZ = rotationAngle
                        )
                )
            }

            // Top Overlay Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .align(Alignment.TopCenter)
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                ) {
                    Text(
                        text = item.name,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${item.extension.uppercase()} • ${item.formattedSize}",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                }

                Row {
                    // Rotate
                    IconButton(onClick = { rotationAngle = (rotationAngle + 90f) % 360f }) {
                        Icon(Icons.Default.RotateRight, contentDescription = "Rotate", tint = Color.White)
                    }

                    // Info toggle
                    IconButton(onClick = { showInfoPanel = !showInfoPanel }) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = "Info",
                            tint = if (showInfoPanel) SophisticatedPurple else Color.White
                        )
                    }

                    // Share
                    IconButton(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "image/*"
                                putExtra(Intent.EXTRA_STREAM, Uri.fromFile(item.file))
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Image"))
                        }
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.White)
                    }
                }
            }

            // Bottom Reset & Zoom HUD
            AnimatedVisibility(
                visible = scale != 1f || rotationAngle != 0f,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = if (showInfoPanel) 140.dp else 24.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Black.copy(alpha = 0.75f),
                    modifier = Modifier.clickable {
                        scale = 1f
                        offset = Offset.Zero
                        rotationAngle = 0f
                    }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.RestartAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${(scale * 100).toInt()}% • Reset",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Collapsible Image Metadata Bottom Card
            AnimatedVisibility(
                visible = showInfoPanel,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                Card(
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1B24).copy(alpha = 0.95f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Image Details",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 16.sp
                            )
                            IconButton(onClick = { showInfoPanel = false }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        InfoRow(label = "Format", value = item.extension.uppercase())
                        InfoRow(label = "Size", value = item.formattedSize)
                        InfoRow(label = "Modified", value = item.formattedDate)
                        InfoRow(label = "Path", value = item.path)
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp)
        Text(
            text = value,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 16.dp)
        )
    }
}

// ==========================================
// 3. TEXT & CODE PREVIEW / EDITOR COMPONENT
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextEditorDialog(
    item: FileItem,
    content: String,
    onContentChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var isEditMode by remember { mutableStateOf(false) }
    var wordWrap by remember { mutableStateOf(true) }
    var fontSizeSp by remember { mutableFloatStateOf(13f) }
    var hasUnsavedChanges by remember { mutableStateOf(false) }

    // In-file search state
    var isSearchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val lineCount = content.lines().size
    val wordCount = if (content.isBlank()) 0 else content.trim().split("\\s+".toRegex()).size
    val charCount = content.length

    // Search matches calculation
    val searchMatchIndices = remember(content, searchQuery) {
        if (searchQuery.isBlank()) emptyList()
        else {
            val list = mutableListOf<Int>()
            var idx = content.indexOf(searchQuery, 0, ignoreCase = true)
            while (idx >= 0) {
                list.add(idx)
                idx = content.indexOf(searchQuery, idx + searchQuery.length, ignoreCase = true)
            }
            list
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .testTag("text_editor_dialog"),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top App Bar
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = item.name,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$lineCount lines • $wordCount words • $charCount chars",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    },
                    actions = {
                        // Search in file
                        IconButton(onClick = { isSearchOpen = !isSearchOpen }) {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = "Search in file",
                                tint = if (isSearchOpen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Word wrap toggle
                        IconButton(onClick = { wordWrap = !wordWrap }) {
                            Icon(
                                Icons.AutoMirrored.Filled.FormatAlignLeft,
                                contentDescription = "Toggle Wrap",
                                tint = if (wordWrap) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Copy all
                        IconButton(onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText(item.name, content))
                            Toast.makeText(context, "Copied content to clipboard", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy all")
                        }

                        // Edit / Preview Mode Switcher
                        Button(
                            onClick = {
                                if (isEditMode && hasUnsavedChanges) {
                                    onSave()
                                    hasUnsavedChanges = false
                                }
                                isEditMode = !isEditMode
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isEditMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("toggle_edit_mode_button")
                        ) {
                            Icon(
                                imageVector = if (isEditMode) Icons.Default.Save else Icons.Default.Edit,
                                contentDescription = null,
                                tint = if (isEditMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isEditMode) "Save" else "Edit",
                                color = if (isEditMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 13.sp
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )

                // In-File Search Subheader Bar
                AnimatedVisibility(visible = isSearchOpen) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        tonalElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Find in document...", fontSize = 13.sp) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedBorderColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            )

                            if (searchQuery.isNotBlank()) {
                                Text(
                                    text = "${searchMatchIndices.size} match${if (searchMatchIndices.size == 1) "" else "es"}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            }

                            IconButton(onClick = {
                                searchQuery = ""
                                isSearchOpen = false
                            }) {
                                Icon(Icons.Default.Close, contentDescription = "Close search", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                // Font size quick zoom pill bar
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isEditMode) "✏️ EDITING MODE" else "👁️ PREVIEW MODE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isEditMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { fontSizeSp = (fontSizeSp - 1f).coerceAtLeast(10f) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease Font", modifier = Modifier.size(14.dp))
                        }
                        Text("${fontSizeSp.toInt()}sp", fontSize = 11.sp, modifier = Modifier.padding(horizontal = 4.dp))
                        IconButton(
                            onClick = { fontSizeSp = (fontSizeSp + 1f).coerceAtMost(24f) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Increase Font", modifier = Modifier.size(14.dp))
                        }
                    }
                }

                // Document Body (Gutter + Text Display/Editor)
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) {
                    // Line numbers gutter
                    val lineNumbersText = (1..lineCount).joinToString("\n")
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(44.dp)
                    ) {
                        Text(
                            text = lineNumbersText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = fontSizeSp.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            lineHeight = (fontSizeSp * 1.5f).sp,
                            textAlign = TextAlign.End,
                            modifier = Modifier
                                .padding(vertical = 12.dp, horizontal = 6.dp)
                        )
                    }

                    // Content Container (Editable TextField vs Selectable Annotated Text)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f)
                    ) {
                        if (isEditMode) {
                            TextField(
                                value = content,
                                onValueChange = {
                                    onContentChange(it)
                                    hasUnsavedChanges = true
                                },
                                textStyle = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = fontSizeSp.sp,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    lineHeight = (fontSizeSp * 1.5f).sp
                                ),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.background,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.background,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                ),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("text_editor_input")
                            )
                        } else {
                            // Read-Only Preview Mode with Highlighting
                            val scrollState = rememberScrollState()
                            val horizontalScrollState = rememberScrollState()

                            SelectionContainer(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(scrollState)
                                    .then(
                                        if (!wordWrap) Modifier.horizontalScroll(horizontalScrollState)
                                        else Modifier
                                    )
                                    .padding(12.dp)
                            ) {
                                val annotatedText = buildAnnotatedString {
                                    if (searchQuery.isBlank() || searchMatchIndices.isEmpty()) {
                                        append(content)
                                    } else {
                                        var lastIndex = 0
                                        for (matchStart in searchMatchIndices) {
                                            if (matchStart > lastIndex) {
                                                append(content.substring(lastIndex, matchStart))
                                            }
                                            val matchEnd = (matchStart + searchQuery.length).coerceAtMost(content.length)
                                            withStyle(
                                                style = SpanStyle(
                                                    background = SophisticatedPurple.copy(alpha = 0.6f),
                                                    color = Color(0xFF21005D),
                                                    fontWeight = FontWeight.Bold
                                                )
                                            ) {
                                                append(content.substring(matchStart, matchEnd))
                                            }
                                            lastIndex = matchEnd
                                        }
                                        if (lastIndex < content.length) {
                                            append(content.substring(lastIndex))
                                        }
                                    }
                                }

                                Text(
                                    text = annotatedText,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = fontSizeSp.sp,
                                    lineHeight = (fontSizeSp * 1.5f).sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 4. AUDIO PLAYER PREVIEW COMPONENT
// ==========================================

@Composable
fun AudioPlayerCard(
    item: FileItem,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isPlaying by remember { mutableStateOf(false) }
    var currentPosition by remember { mutableIntStateOf(0) }
    var duration by remember { mutableIntStateOf(1) }

    val mediaPlayer = remember {
        MediaPlayer().apply {
            try {
                setDataSource(context, Uri.fromFile(item.file))
                prepare()
                duration = this.duration.coerceAtLeast(1)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    DisposableEffect(item.path) {
        onDispose {
            try {
                mediaPlayer.stop()
                mediaPlayer.release()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            try {
                if (mediaPlayer.isPlaying) {
                    currentPosition = mediaPlayer.currentPosition
                } else {
                    isPlaying = false
                }
            } catch (e: Exception) {
                isPlaying = false
            }
            delay(500)
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("audio_player_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(AudioGreen.copy(alpha = 0.2f))
                    ) {
                        Icon(
                            Icons.Default.Audiotrack,
                            contentDescription = null,
                            tint = AudioGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = item.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = item.formattedSize,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = {
                        mediaPlayer.stop()
                        onDismiss()
                    },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Seekbar
            Slider(
                value = (currentPosition.toFloat() / duration.toFloat()).coerceIn(0f, 1f),
                onValueChange = { progress ->
                    val newPos = (progress * duration).toInt()
                    currentPosition = newPos
                    mediaPlayer.seekTo(newPos)
                },
                colors = SliderDefaults.colors(
                    thumbColor = AudioGreen,
                    activeTrackColor = AudioGreen
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Controls & Timers
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = formatTime(currentPosition),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                IconButton(
                    onClick = {
                        if (isPlaying) {
                            mediaPlayer.pause()
                            isPlaying = false
                        } else {
                            mediaPlayer.start()
                            isPlaying = true
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }

                Text(
                    text = formatTime(duration),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun formatTime(millis: Int): String {
    val totalSeconds = millis / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d", minutes, seconds)
}
