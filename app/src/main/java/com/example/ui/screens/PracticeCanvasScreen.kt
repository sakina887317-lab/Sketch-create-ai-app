package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Compare
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.AppStrings
import com.example.data.model.CanvasStroke
import com.example.data.model.DrawingTool
import com.example.ui.components.PracticeDrawingCanvas
import com.example.ui.components.TutorialPreviewThumb
import com.example.ui.theme.M7CardBorder
import com.example.ui.theme.M7DeepNavy
import com.example.ui.theme.M7RoyalBlue
import com.example.ui.theme.M7SkyTint
import com.example.ui.viewmodel.CanvasSessionState
import com.example.util.ImageUtils
import kotlinx.coroutines.launch

private val M7_COLOR_PALETTE = listOf(
    0xFF0F1E36L, // Charcoal Ink
    0xFF1565C0L, // M7 Royal Blue
    0xFF0A2A66L, // Deep Navy
    0xFF1E88E5L, // Cobalt Blue
    0xFF475569L, // Graphite Grey
    0xFFDC2626L, // Crimson Red
    0xFFD97706L, // Warm Amber
    0xFF059669L, // Emerald Green
    0xFF7C3AEDL, // Violet
    0xFF78350FL  // Sketch Brown
)

@Composable
fun PracticeCanvasScreen(
    language: AppLanguage,
    canvasState: CanvasSessionState,
    onStrokeCompleted: (CanvasStroke) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onClear: () -> Unit,
    onSelectTool: (DrawingTool) -> Unit,
    onSelectColor: (Long) -> Unit,
    onBrushSizeChange: (Float) -> Unit,
    onTogglePanMode: (Boolean) -> Unit,
    onZoomBy: (Float) -> Unit,
    onResetView: () -> Unit,
    onPanChange: (Offset) -> Unit,
    onTitleChange: (String) -> Unit,
    onReferenceBitmapChange: (Bitmap?) -> Unit,
    onGuideOpacityChange: (Float) -> Unit,
    onToggleCompare: () -> Unit,
    onSaveToCloud: (markCompleted: Boolean) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showSaveDialog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }

    val refPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val bmp = ImageUtils.decodeScaledBitmapFromUri(context, uri, 896)
                onReferenceBitmapChange(bmp)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        // Top Action Toolbar
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = canvasState.title.ifBlank { "M7 Sketch" },
                    style = MaterialTheme.typography.titleMedium,
                    color = M7DeepNavy,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showSaveDialog = true }
                )

                IconButton(
                    onClick = onUndo,
                    enabled = canvasState.strokes.isNotEmpty(),
                    modifier = Modifier.testTag("canvas_undo_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo")
                }

                IconButton(
                    onClick = onRedo,
                    enabled = canvasState.redoStack.isNotEmpty(),
                    modifier = Modifier.testTag("canvas_redo_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Redo, contentDescription = "Redo")
                }

                IconButton(
                    onClick = { showClearDialog = true },
                    enabled = canvasState.strokes.isNotEmpty(),
                    modifier = Modifier.testTag("canvas_clear_button")
                ) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear canvas")
                }

                IconButton(
                    onClick = {
                        if (canvasState.strokes.isEmpty()) {
                            onShowMessage(AppStrings.text(language, "डाउनलोड से पहले कुछ बनाएं।", "Draw something before downloading."))
                            return@IconButton
                        }
                        scope.launch {
                            val bmp = ImageUtils.renderStrokesToBitmap(canvasState.strokes, 1080, 1080)
                            ImageUtils.saveBitmapToGalleryOrShare(context, bmp, canvasState.title)
                                .onSuccess {
                                    onShowMessage(AppStrings.text(language, "PNG गैलरी में सेव हो गया!", "PNG saved to gallery!"))
                                }
                                .onFailure { err ->
                                    onShowMessage(err.localizedMessage ?: "Export failed")
                                }
                        }
                    },
                    modifier = Modifier.testTag("canvas_download_button")
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = "Download PNG", tint = M7RoyalBlue)
                }

                IconButton(
                    onClick = {
                        if (canvasState.strokes.isEmpty()) {
                            onShowMessage(AppStrings.text(language, "शेयर करने से पहले कुछ बनाएं।", "Draw something before sharing."))
                            return@IconButton
                        }
                        val bmp = ImageUtils.renderStrokesToBitmap(canvasState.strokes, 1080, 1080)
                        ImageUtils.shareDrawingBitmap(context, bmp, canvasState.title)
                    },
                    modifier = Modifier.testTag("canvas_share_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = "Share drawing", tint = M7RoyalBlue)
                }

                Button(
                    onClick = { showSaveDialog = true },
                    enabled = !canvasState.isSaving,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = M7RoyalBlue),
                    modifier = Modifier.testTag("canvas_save_button")
                ) {
                    if (canvasState.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(AppStrings.text(language, "सेव", "Save"))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Reference / Side-by-Side Compare Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    refPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(40.dp)
            ) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(AppStrings.text(language, "रेफ़रेंस फोटो", "Ref Photo"), style = MaterialTheme.typography.labelMedium)
            }

            if (canvasState.referenceBitmap != null || canvasState.guideSteps.isNotEmpty()) {
                FilterChip(
                    selected = canvasState.compareSideBySide,
                    onClick = onToggleCompare,
                    leadingIcon = {
                        Icon(Icons.Rounded.Compare, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = {
                        Text(AppStrings.text(language, "तुलना करें", "Compare"), style = MaterialTheme.typography.labelMedium)
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = M7RoyalBlue,
                        selectedLabelColor = Color.White
                    )
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.width(170.dp)
                ) {
                    Text(
                        text = AppStrings.text(language, "गाइड", "Guide"),
                        style = MaterialTheme.typography.labelSmall,
                        color = M7DeepNavy
                    )
                    Slider(
                        value = canvasState.guideOpacity,
                        onValueChange = onGuideOpacityChange,
                        valueRange = 0f..0.75f,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Canvas Workspace (with optional Side-by-Side Compare pane)
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (canvasState.compareSideBySide &&
                (canvasState.referenceBitmap != null || canvasState.guideSteps.isNotEmpty())
            ) {
                Box(
                    modifier = Modifier
                        .weight(0.42f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White)
                        .border(1.5.dp, M7CardBorder, RoundedCornerShape(18.dp))
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (canvasState.referenceBitmap != null) {
                        Image(
                            bitmap = canvasState.referenceBitmap.asImageBitmap(),
                            contentDescription = "Reference photo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        TutorialPreviewThumb(
                            steps = canvasState.guideSteps,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            PracticeDrawingCanvas(
                strokes = canvasState.strokes,
                activeColorArgb = canvasState.activeColorArgb,
                activeBrushSize = canvasState.brushSize,
                activeTool = canvasState.tool,
                panMode = canvasState.panMode,
                zoomScale = canvasState.zoomScale,
                panOffset = canvasState.panOffset,
                onPanChange = onPanChange,
                onStrokeCompleted = onStrokeCompleted,
                guideSteps = canvasState.guideSteps,
                referenceBitmap = if (canvasState.compareSideBySide) null else canvasState.referenceBitmap,
                guideOpacity = canvasState.guideOpacity,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Bottom Drawing Tool Dock
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                // Tool Selector + Zoom Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ToolChip(
                        selected = !canvasState.panMode && canvasState.tool == DrawingTool.PENCIL,
                        icon = Icons.Rounded.Edit,
                        label = AppStrings.text(language, "पेंसिल", "Pencil"),
                        tag = "tool_pencil_button",
                        onClick = { onSelectTool(DrawingTool.PENCIL) }
                    )
                    ToolChip(
                        selected = !canvasState.panMode && canvasState.tool == DrawingTool.BRUSH,
                        icon = Icons.Rounded.Brush,
                        label = AppStrings.text(language, "ब्रश", "Brush"),
                        tag = "tool_brush_button",
                        onClick = { onSelectTool(DrawingTool.BRUSH) }
                    )
                    ToolChip(
                        selected = !canvasState.panMode && canvasState.tool == DrawingTool.ERASER,
                        icon = Icons.Rounded.AutoFixHigh,
                        label = AppStrings.text(language, "इरेज़र", "Eraser"),
                        tag = "tool_eraser_button",
                        onClick = { onSelectTool(DrawingTool.ERASER) }
                    )
                    ToolChip(
                        selected = canvasState.panMode,
                        icon = Icons.Rounded.PanTool,
                        label = AppStrings.text(language, "मूव", "Move"),
                        tag = "tool_pan_button",
                        onClick = { onTogglePanMode(!canvasState.panMode) }
                    )

                    IconButton(onClick = { onZoomBy(0.25f) }) {
                        Icon(Icons.Rounded.ZoomIn, contentDescription = "Zoom in", tint = M7DeepNavy)
                    }
                    IconButton(onClick = { onZoomBy(-0.25f) }) {
                        Icon(Icons.Rounded.ZoomOut, contentDescription = "Zoom out", tint = M7DeepNavy)
                    }
                    IconButton(onClick = onResetView) {
                        Icon(Icons.Rounded.CenterFocusStrong, contentDescription = "Reset view", tint = M7RoyalBlue)
                    }
                }

                // Brush Size + Color Swatches
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "${canvasState.brushSize.toInt()}px",
                        style = MaterialTheme.typography.labelMedium,
                        color = M7DeepNavy,
                        fontWeight = FontWeight.Bold
                    )
                    Slider(
                        value = canvasState.brushSize,
                        onValueChange = onBrushSizeChange,
                        valueRange = 2f..36f,
                        colors = SliderDefaults.colors(
                            thumbColor = M7RoyalBlue,
                            activeTrackColor = M7RoyalBlue
                        ),
                        modifier = Modifier.width(120.dp)
                    )

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        M7_COLOR_PALETTE.forEach { argb ->
                            val selected = canvasState.activeColorArgb == argb &&
                                canvasState.tool != DrawingTool.ERASER
                            Box(
                                modifier = Modifier
                                    .size(if (selected) 32.dp else 26.dp)
                                    .clip(CircleShape)
                                    .background(Color(argb.toInt()))
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) M7RoyalBlue else M7CardBorder,
                                        shape = CircleShape
                                    )
                                    .clickable { onSelectColor(argb) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        var tempTitle by remember(canvasState.title) { mutableStateOf(canvasState.title) }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = {
                Text(AppStrings.text(language, "चित्र क्लाउड में सेव करें", "Save Drawing to Account"))
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = tempTitle,
                        onValueChange = { tempTitle = it },
                        label = { Text(AppStrings.text(language, "चित्र का नाम", "Drawing Title")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = AppStrings.text(
                            language,
                            "आप इसे अधूरा सेव करके बाद में जारी रख सकते हैं या पूरा मार्क कर सकते हैं।",
                            "Save as In Progress to edit later or mark Completed."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onTitleChange(tempTitle)
                        onSaveToCloud(true)
                        showSaveDialog = false
                    }
                ) {
                    Text(AppStrings.text(language, "पूरा सेव करें", "Save Completed"))
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = { showSaveDialog = false }) {
                        Text(AppStrings.text(language, "रद्द करें", "Cancel"))
                    }
                    OutlinedButton(
                        onClick = {
                            onTitleChange(tempTitle)
                            onSaveToCloud(false)
                            showSaveDialog = false
                        }
                    ) {
                        Text(AppStrings.text(language, "ड्राफ्ट सेव", "Save Draft"))
                    }
                }
            }
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(AppStrings.text(language, "कैनवास साफ़ करें?", "Clear Canvas?")) },
            text = {
                Text(
                    AppStrings.text(
                        language,
                        "क्या आप वर्तमान सभी स्ट्रोक्स हटाना चाहते हैं?",
                        "This removes all current strokes from the canvas."
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClear()
                        showClearDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(AppStrings.text(language, "साफ़ करें", "Clear"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(AppStrings.text(language, "नहीं", "Cancel"))
                }
            }
        )
    }
}

@Composable
private fun ToolChip(
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tag: String,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        leadingIcon = {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
        },
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = M7RoyalBlue,
            selectedLabelColor = Color.White,
            selectedLeadingIconColor = Color.White,
            containerColor = M7SkyTint,
            labelColor = M7DeepNavy
        ),
        border = null,
        modifier = Modifier.testTag(tag)
    )
}
