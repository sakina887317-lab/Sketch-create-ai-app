package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.AppStrings
import com.example.data.model.DifficultyLevel
import com.example.data.model.SketchTutorial
import com.example.data.model.TutorialStep
import com.example.ui.components.ProgressiveSketchCanvas
import com.example.ui.theme.M7CardBorder
import com.example.ui.theme.M7DeepNavy
import com.example.ui.theme.M7Emerald
import com.example.ui.theme.M7EmeraldContainer
import com.example.ui.theme.M7GreyLine
import com.example.ui.theme.M7RoyalBlue
import com.example.ui.theme.M7SkyTint
import com.example.ui.viewmodel.AiCoachUiState
import com.example.util.ImageUtils

@Composable
fun TutorialPlayerScreen(
    tutorial: SketchTutorial,
    referenceBitmap: Bitmap?,
    language: AppLanguage,
    onLanguageToggle: () -> Unit,
    aiCoachState: AiCoachUiState,
    onAskCoach: (question: String, tutorialTitle: String, stepContext: String) -> Unit,
    onRecordProgress: (DifficultyLevel, currentStep: Int, totalSteps: Int, completed: Boolean) -> Unit,
    onPracticeOnCanvas: (List<TutorialStep>, Bitmap?) -> Unit,
    onSubmitReport: (targetType: String, targetId: String, reason: String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var selectedDifficulty by remember(tutorial.id) { mutableStateOf(tutorial.difficulty) }
    val steps = remember(tutorial, selectedDifficulty) { tutorial.stepsFor(selectedDifficulty) }
    var currentStepIndex by remember(tutorial.id, selectedDifficulty) { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(true) }
    var replayTrigger by remember { mutableIntStateOf(0) }

    val decodedPreview = remember(tutorial.previewImageBase64, referenceBitmap) {
        referenceBitmap ?: ImageUtils.decodeBase64Bitmap(tutorial.previewImageBase64)
    }
    var referenceOpacity by remember(decodedPreview) {
        mutableFloatStateOf(if (decodedPreview != null) 0.22f else 0f)
    }

    var coachQuestion by remember { mutableStateOf("") }
    var showReportDialog by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("") }

    val safeStepIdx = currentStepIndex.coerceIn(0, (steps.size - 1).coerceAtLeast(0))
    val activeStep = steps.getOrNull(safeStepIdx)

    LaunchedEffect(tutorial.id, selectedDifficulty, safeStepIdx, steps.size) {
        if (steps.isNotEmpty()) {
            onRecordProgress(
                selectedDifficulty,
                safeStepIdx + 1,
                steps.size,
                safeStepIdx == steps.lastIndex
            )
        }
    }

    val title = if (language == AppLanguage.HINDI && tutorial.titleHi.isNotBlank()) {
        tutorial.titleHi
    } else {
        tutorial.titleEn
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Top Header Bar
        Surface(
            color = Color.White,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("tutorial_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = M7DeepNavy
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = M7DeepNavy,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = AppStrings.categoryLabel(language, tutorial.category),
                        style = MaterialTheme.typography.labelSmall,
                        color = M7RoyalBlue
                    )
                }

                IconButton(
                    onClick = { showReportDialog = true },
                    modifier = Modifier.testTag("tutorial_report_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Flag,
                        contentDescription = "Report issue",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = M7SkyTint,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onLanguageToggle() }
                        .padding(end = 4.dp)
                        .testTag("tutorial_language_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = "Switch language",
                            tint = M7RoyalBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (language == AppLanguage.HINDI) "हिं" else "EN",
                            color = M7RoyalBlue,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.widthIn(max = 640.dp)) {
                // Difficulty Selector Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DifficultyLevel.entries.forEach { level ->
                        FilterChip(
                            selected = selectedDifficulty == level,
                            onClick = {
                                selectedDifficulty = level
                                currentStepIndex = 0
                                isPlaying = true
                                replayTrigger++
                            },
                            label = {
                                Text(
                                    text = AppStrings.difficultyLabel(language, level.key),
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = M7RoyalBlue,
                                selectedLabelColor = Color.White,
                                containerColor = Color.White,
                                labelColor = M7DeepNavy
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Step progress header + Legend
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val stepDisplay = if (steps.isEmpty()) "0 / 0" else "${safeStepIdx + 1} / ${steps.size}"
                    Text(
                        text = "${AppStrings.text(language, "चरण", "Step")} $stepDisplay",
                        style = MaterialTheme.typography.titleMedium,
                        color = M7DeepNavy,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LegendDot(color = M7RoyalBlue, label = AppStrings.text(language, "नया हिस्सा", "New lines"))
                        LegendDot(color = M7GreyLine, label = AppStrings.text(language, "पिछला हिस्सा", "Previous"))
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                val fraction = if (steps.isEmpty()) 0f else (safeStepIdx + 1).toFloat() / steps.size.toFloat()
                LinearProgressIndicator(
                    progress = { fraction },
                    color = M7RoyalBlue,
                    trackColor = M7SkyTint,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Main Progressive Drawing Canvas
                ProgressiveSketchCanvas(
                    steps = steps,
                    currentStepIndex = safeStepIdx,
                    isPlaying = isPlaying,
                    replayTrigger = replayTrigger,
                    referenceBitmap = decodedPreview,
                    referenceOpacity = referenceOpacity,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                )

                if (decodedPreview != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = AppStrings.text(language, "रेफ़रेंस फ़ोटो पारदर्शिता", "Reference overlay"),
                            style = MaterialTheme.typography.labelMedium,
                            color = M7DeepNavy
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Slider(
                            value = referenceOpacity,
                            onValueChange = { referenceOpacity = it },
                            valueRange = 0f..0.7f,
                            colors = SliderDefaults.colors(
                                thumbColor = M7RoyalBlue,
                                activeTrackColor = M7RoyalBlue
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Playback & Step Navigation Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            if (safeStepIdx > 0) {
                                currentStepIndex = safeStepIdx - 1
                                isPlaying = true
                                replayTrigger++
                            }
                        },
                        enabled = safeStepIdx > 0,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("previous_step_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(AppStrings.text(language, "पिछला", "Previous"))
                    }

                    FilledTonalButton(
                        onClick = { isPlaying = !isPlaying },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("play_pause_step_button")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Resume"
                        )
                    }

                    FilledTonalButton(
                        onClick = {
                            isPlaying = true
                            replayTrigger++
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("replay_step_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = "Replay step"
                        )
                    }

                    Button(
                        onClick = {
                            if (safeStepIdx < steps.lastIndex) {
                                currentStepIndex = safeStepIdx + 1
                                isPlaying = true
                                replayTrigger++
                            }
                        },
                        enabled = safeStepIdx < steps.lastIndex,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = M7RoyalBlue),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("next_step_button")
                    ) {
                        Text(AppStrings.text(language, "अगला", "Next"))
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (steps.isNotEmpty() && safeStepIdx == steps.lastIndex) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = M7EmeraldContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = M7Emerald
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = AppStrings.text(
                                    language,
                                    "शाबाश! सभी चरण पूरे हुए — अब प्रैक्टिस कैनवास पर हाथ से बनाएं।",
                                    "Completed all steps! Try drawing it freehand on the Practice Canvas."
                                ),
                                color = Color(0xFF065F46),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Current Step Instruction Card
                if (activeStep != null) {
                    val stepTitle = if (language == AppLanguage.HINDI && activeStep.titleHi.isNotBlank()) {
                        activeStep.titleHi
                    } else {
                        activeStep.titleEn
                    }
                    val stepInst = if (language == AppLanguage.HINDI && activeStep.instructionHi.isNotBlank()) {
                        activeStep.instructionHi
                    } else {
                        activeStep.instructionEn
                    }
                    val stepTip = if (language == AppLanguage.HINDI && activeStep.tipHi.isNotBlank()) {
                        activeStep.tipHi
                    } else {
                        activeStep.tipEn
                    }

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = stepTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = M7DeepNavy,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stepInst,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (stepTip.isNotBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = M7SkyTint,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lightbulb,
                                            contentDescription = null,
                                            tint = M7RoyalBlue,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = stepTip,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = M7DeepNavy
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Practice on Canvas Button
                Button(
                    onClick = {
                        val upToCurrent = steps.take(safeStepIdx + 1)
                        onPracticeOnCanvas(upToCurrent, decodedPreview)
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = M7DeepNavy),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("practice_on_canvas_button")
                ) {
                    Icon(Icons.Rounded.Brush, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = AppStrings.text(
                            language,
                            "कैनवास पर अभी अभ्यास करें",
                            "Practice This Step on Canvas"
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // AI Drawing Coach Q&A Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = M7RoyalBlue
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = AppStrings.text(
                                    language,
                                    "AI ड्राइंग कोच से पूछें",
                                    "Ask AI Drawing Coach"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = M7DeepNavy,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = coachQuestion,
                                onValueChange = { coachQuestion = it },
                                placeholder = {
                                    Text(
                                        AppStrings.text(
                                            language,
                                            "जैसे: आँखें या शेडिंग कैसे सुधारें?",
                                            "e.g., How do I get the proportions right?"
                                        )
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ai_coach_input")
                            )
                            Button(
                                onClick = {
                                    val stepCtx = activeStep?.let {
                                        "Step ${it.stepNumber}: ${it.titleEn} - ${it.instructionEn}"
                                    }.orEmpty()
                                    onAskCoach(coachQuestion.trim(), tutorial.titleEn, stepCtx)
                                    coachQuestion = ""
                                },
                                enabled = coachQuestion.isNotBlank() && aiCoachState !is AiCoachUiState.Thinking,
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(12.dp),
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("ai_coach_send_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Ask AI Coach")
                            }
                        }

                        when (aiCoachState) {
                            is AiCoachUiState.Thinking -> {
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = AppStrings.text(language, "कोच सोच रहा है...", "AI Coach is writing tips..."),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = M7RoyalBlue
                                    )
                                }
                            }
                            is AiCoachUiState.Answer -> {
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = M7SkyTint,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, M7CardBorder, RoundedCornerShape(14.dp))
                                ) {
                                    Text(
                                        text = aiCoachState.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = M7DeepNavy,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                            is AiCoachUiState.Error -> {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = aiCoachState.message,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            else -> Unit
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = {
                Text(AppStrings.text(language, "ट्यूटोरियल रिपोर्ट करें", "Report Tutorial Issue"))
            },
            text = {
                OutlinedTextField(
                    value = reportReason,
                    onValueChange = { reportReason = it },
                    label = { Text(AppStrings.text(language, "समस्या लिखें", "Describe the issue")) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val targetType = if (tutorial.fromAdmin) "tutorial" else "ai_output"
                        onSubmitReport(targetType, tutorial.id, reportReason)
                        reportReason = ""
                        showReportDialog = false
                    },
                    enabled = reportReason.trim().length >= 3
                ) {
                    Text(AppStrings.text(language, "भेजें", "Submit"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) {
                    Text(AppStrings.text(language, "रद्द करें", "Cancel"))
                }
            }
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
