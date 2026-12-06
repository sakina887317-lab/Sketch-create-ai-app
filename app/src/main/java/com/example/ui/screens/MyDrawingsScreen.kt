package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.AppStrings
import com.example.data.model.SavedDrawing
import com.example.data.model.SketchTutorial
import com.example.data.model.TutorialProgress
import com.example.ui.theme.M7Amber
import com.example.ui.theme.M7AmberContainer
import com.example.ui.theme.M7CardBorder
import com.example.ui.theme.M7DeepNavy
import com.example.ui.theme.M7Emerald
import com.example.ui.theme.M7EmeraldContainer
import com.example.ui.theme.M7RoyalBlue
import com.example.ui.theme.M7SkyTint
import com.example.ui.viewmodel.UiState
import com.example.util.ImageUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyDrawingsScreen(
    language: AppLanguage,
    onLanguageToggle: () -> Unit,
    drawingsState: UiState<List<SavedDrawing>>,
    progressState: UiState<List<TutorialProgress>>,
    allTutorials: List<SketchTutorial>,
    onResumeDrawing: (SavedDrawing) -> Unit,
    onDeleteDrawing: (String) -> Unit,
    onOpenTutorial: (SketchTutorial) -> Unit,
    onOpenCanvasFresh: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var pendingDeleteId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        M7BrandHeader(
            language = language,
            onLanguageToggle = onLanguageToggle,
            subtitle = AppStrings.text(language, "मेरे चित्र व प्रगति", "My Drawings & Progress")
        )

        SecondaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White,
            contentColor = M7RoyalBlue
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text(AppStrings.text(language, "सेव किए गए चित्र", "Saved Drawings")) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text(AppStrings.text(language, "सीखने की प्रगति", "Tutorial Progress")) }
            )
        }

        if (selectedTab == 0) {
            when (drawingsState) {
                is UiState.Loading -> LoadingPane()
                is UiState.Error -> ErrorPane(drawingsState.message)
                is UiState.Success -> {
                    val itemsList = drawingsState.data
                    if (itemsList.isEmpty()) {
                        EmptyDrawingsPane(
                            language = language,
                            onStartDrawing = onOpenCanvasFresh
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(itemsList, key = { it.id }) { drawing ->
                                SavedDrawingRowCard(
                                    drawing = drawing,
                                    language = language,
                                    onContinue = { onResumeDrawing(drawing) },
                                    onRequestDelete = { pendingDeleteId = drawing.id }
                                )
                            }
                        }
                    }
                }
            }
        } else {
            when (progressState) {
                is UiState.Loading -> LoadingPane()
                is UiState.Error -> ErrorPane(progressState.message)
                is UiState.Success -> {
                    val progressList = progressState.data
                    if (progressList.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = AppStrings.text(
                                    language,
                                    "अभी तक कोई ट्यूटोरियल शुरू नहीं हुआ है। होम से कोई स्केच चुनें!",
                                    "No tutorials started yet. Pick any sketch from Home or Explore!"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = M7DeepNavy
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(progressList, key = { it.id }) { item ->
                                ProgressRowCard(
                                    item = item,
                                    language = language,
                                    onResume = {
                                        val match = allTutorials.firstOrNull { it.id == item.tutorialId }
                                        if (match != null) onOpenTutorial(match)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val deleteId = pendingDeleteId
    if (deleteId != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            title = { Text(AppStrings.text(language, "चित्र हटाएं?", "Delete Drawing?")) },
            text = {
                Text(
                    AppStrings.text(
                        language,
                        "क्या आप वाकई यह सेव किया हुआ चित्र हटाना चाहते हैं?",
                        "Are you sure you want to permanently delete this drawing?"
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteDrawing(deleteId)
                        pendingDeleteId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(AppStrings.text(language, "हटाएं", "Delete"))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteId = null }) {
                    Text(AppStrings.text(language, "रद्द करें", "Cancel"))
                }
            }
        )
    }
}

@Composable
private fun SavedDrawingRowCard(
    drawing: SavedDrawing,
    language: AppLanguage,
    onContinue: () -> Unit,
    onRequestDelete: () -> Unit
) {
    val thumb = remember(drawing.thumbnailBase64) {
        ImageUtils.decodeBase64Bitmap(drawing.thumbnailBase64)
    }
    val isCompleted = drawing.status == "completed"

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF8FAFF))
                    .border(1.dp, M7CardBorder, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (thumb != null) {
                    Image(
                        bitmap = thumb.asImageBitmap(),
                        contentDescription = drawing.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(Icons.Rounded.Brush, contentDescription = null, tint = M7RoyalBlue)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = drawing.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = M7DeepNavy,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isCompleted) M7EmeraldContainer else M7AmberContainer
                ) {
                    Text(
                        text = if (isCompleted) {
                            AppStrings.text(language, "पूर्ण", "Completed")
                        } else {
                            AppStrings.text(language, "अधूरा (ड्राफ्ट)", "In Progress")
                        },
                        color = if (isCompleted) M7Emerald else M7Amber,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onContinue,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = M7RoyalBlue),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("continue_drawing_${drawing.id}")
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = AppStrings.text(language, "जारी रखें", "Continue"),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    IconButton(
                        onClick = onRequestDelete,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete drawing",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressRowCard(
    item: TutorialProgress,
    language: AppLanguage,
    onResume: () -> Unit
) {
    val ratio = (item.currentStep.toFloat() / item.totalSteps.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.tutorialTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = M7DeepNavy,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${AppStrings.categoryLabel(language, item.category)} • ${AppStrings.difficultyLabel(language, item.difficulty)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (item.completed) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Completed",
                        tint = M7Emerald
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { ratio },
                color = if (item.completed) M7Emerald else M7RoyalBlue,
                trackColor = M7SkyTint,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(50))
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${item.currentStep} / ${item.totalSteps} ${AppStrings.text(language, "चरण", "steps")}",
                    style = MaterialTheme.typography.labelMedium,
                    color = M7RoyalBlue
                )
                TextButton(onClick = onResume) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(AppStrings.text(language, "खोलें", "Open"))
                }
            }
        }
    }
}

@Composable
private fun EmptyDrawingsPane(
    language: AppLanguage,
    onStartDrawing: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Brush,
            contentDescription = null,
            tint = M7RoyalBlue.copy(alpha = 0.6f),
            modifier = Modifier.size(58.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = AppStrings.text(
                language,
                "अभी कोई सेव किया गया चित्र नहीं है",
                "No saved drawings yet"
            ),
            style = MaterialTheme.typography.titleLarge,
            color = M7DeepNavy,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = AppStrings.text(
                language,
                "प्रैक्टिस कैनवास पर कुछ बनाएं और अपने खाते में सेव करें।",
                "Create your first sketch on the Practice Canvas and save it to your cloud library."
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onStartDrawing,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = M7RoyalBlue)
        ) {
            Text(AppStrings.text(language, "चित्र बनाना शुरू करें", "Start Drawing"))
        }
    }
}

@Composable
private fun LoadingPane() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = M7RoyalBlue)
    }
}

@Composable
private fun ErrorPane(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = message, color = MaterialTheme.colorScheme.error)
    }
}
