package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.core.AppLanguage
import com.example.core.AppStrings
import com.example.data.model.AppSettings
import com.example.data.model.DifficultyLevel
import com.example.data.model.SavedDrawing
import com.example.data.model.SketchTutorial
import com.example.data.model.TutorialProgress
import com.example.data.model.UserProfile
import com.example.ui.theme.M7CardBorder
import com.example.ui.theme.M7DeepNavy
import com.example.ui.theme.M7RoyalBlue
import com.example.ui.theme.M7SkyTint
import com.example.ui.theme.M7VibrantCobalt
import com.example.ui.viewmodel.AiTutorialUiState
import com.example.ui.viewmodel.UiState
import com.example.util.ImageUtils
import kotlinx.coroutines.launch

@Composable
fun HomeDashboardScreen(
    language: AppLanguage,
    onLanguageToggle: () -> Unit,
    userProfileState: UiState<UserProfile?>,
    drawingsState: UiState<List<SavedDrawing>>,
    progressState: UiState<List<TutorialProgress>>,
    tutorials: List<SketchTutorial>,
    appSettings: AppSettings?,
    aiTutorialState: AiTutorialUiState,
    onClearAiState: () -> Unit,
    onGenerateAiTutorial: (Bitmap, DifficultyLevel) -> Unit,
    onOpenTutorial: (SketchTutorial) -> Unit,
    onOpenExplore: (String?) -> Unit,
    onOpenDrawCanvas: () -> Unit,
    onOpenMyDrawings: () -> Unit,
    onOpenProfile: () -> Unit,
    onResumeDrawing: (SavedDrawing) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedAiDifficulty by remember(appSettings?.defaultDifficulty) {
        mutableStateOf(DifficultyLevel.fromKey(appSettings?.defaultDifficulty))
    }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var mediaError by remember { mutableStateOf<String?>(null) }

    val handleBitmapUri: (Uri) -> Unit = { uri ->
        scope.launch {
            mediaError = null
            val bitmap = ImageUtils.decodeScaledBitmapFromUri(context, uri, 896)
            if (bitmap != null) {
                onGenerateAiTutorial(bitmap, selectedAiDifficulty)
            } else {
                mediaError = AppStrings.text(
                    language,
                    "छवि लोड करने में समस्या आई। कृपया दूसरी फोटो चुनें।",
                    "Could not load that image. Please try another photo."
                )
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            handleBitmapUri(uri)
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            handleBitmapUri(uri)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = ImageUtils.createCameraImageUri(context)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            mediaError = AppStrings.text(
                language,
                "फोटो खींचने के लिए कैमरा अनुमति आवश्यक है।",
                "Camera permission is needed to take a photo."
            )
        }
    }

    LaunchedEffect(aiTutorialState) {
        if (aiTutorialState is AiTutorialUiState.Ready) {
            onOpenTutorial(aiTutorialState.tutorial)
            onClearAiState()
        }
    }

    val profile = (userProfileState as? UiState.Success)?.data
    val userName = profile?.displayName?.ifBlank { "Artist" } ?: "Artist"
    val drawings = (drawingsState as? UiState.Success)?.data.orEmpty()
    val progressList = (progressState as? UiState.Success)?.data.orEmpty()
    val completedCount = progressList.count { it.completed }
    val totalCount = tutorials.size.coerceAtLeast(1)

    val cricketTutorials = remember(tutorials) { tutorials.filter { it.category == "Indian Cricket" } }
    val footballTutorials = remember(tutorials) { tutorials.filter { it.category == "Football" } }
    val bollywoodTutorials = remember(tutorials) { tutorials.filter { it.category == "Bollywood" } }
    val animeTutorials = remember(tutorials) { tutorials.filter { it.category == "Anime & Cartoon" } }
    val popularTutorials = remember(tutorials) { tutorials.take(8) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            M7BrandHeader(
                language = language,
                onLanguageToggle = onLanguageToggle,
                subtitle = AppStrings.text(language, "नमस्ते, $userName!", "Welcome, $userName!")
            )
        }

        // Optional admin announcement banner
        val announcement = if (language == AppLanguage.HINDI) {
            appSettings?.announcementHi.orEmpty()
        } else {
            appSettings?.announcementEn.orEmpty()
        }
        if (announcement.isNotBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = M7SkyTint,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .border(1.dp, M7CardBorder, RoundedCornerShape(14.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Campaign,
                            contentDescription = null,
                            tint = M7RoyalBlue
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = announcement,
                            style = MaterialTheme.typography.bodyMedium,
                            color = M7DeepNavy
                        )
                    }
                }
            }
        }

        // Quick Search Bar Shortcut
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .border(1.dp, M7CardBorder, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onOpenExplore(null) }
                    .testTag("dashboard_search_bar")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = M7RoyalBlue
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = AppStrings.text(
                            language,
                            "धोनी, विराट, रोनाल्डो, नारुतो, गुलाब खोजें...",
                            "Search Dhoni, Kohli, Ronaldo, Naruto, Rose..."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // AI Photo to Sketch Hero Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(M7DeepNavy, M7RoyalBlue, M7VibrantCobalt)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFFFDE047),
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = AppStrings.text(
                                    language,
                                    "AI फोटो से स्केच सीखें",
                                    "AI Photo to Step-by-Step Sketch"
                                ),
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = AppStrings.text(
                                language,
                                "कोई भी फोटो अपलोड करें या कैमरा से खींचें — AI आपको नीली व ग्रे गाइड के साथ कदम-दर-कदम बनाना सिखाएगा।",
                                "Upload any photo or snap with camera — Gemini AI builds a progressive step-by-step tutorial with blue & grey guide lines."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Difficulty Chips
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            DifficultyLevel.entries.forEach { level ->
                                val selected = selectedAiDifficulty == level
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedAiDifficulty = level },
                                    label = {
                                        Text(
                                            text = when (level) {
                                                DifficultyLevel.BEGINNER -> AppStrings.text(language, "शुरुआती", "Beginner")
                                                DifficultyLevel.INTERMEDIATE -> AppStrings.text(language, "मध्यम", "Medium")
                                                DifficultyLevel.ADVANCED -> AppStrings.text(language, "उन्नत", "Advanced")
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color.White,
                                        selectedLabelColor = M7DeepNavy,
                                        containerColor = Color.White.copy(alpha = 0.16f),
                                        labelColor = Color.White
                                    ),
                                    border = null
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (aiTutorialState is AiTutorialUiState.Analyzing) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.15f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        modifier = Modifier.size(22.dp),
                                        strokeWidth = 2.5.dp
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = AppStrings.text(
                                            language,
                                            "AI आपकी फोटो का विश्लेषण कर रहा है और कदम-दर-कदम स्केच बना रहा है...",
                                            "AI is analyzing your photo and generating progressive drawing steps..."
                                        ),
                                        color = Color.White,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = M7DeepNavy
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("upload_image_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PhotoLibrary,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = AppStrings.text(language, "फोटो चुनें", "Upload Image"),
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.CAMERA
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) {
                                            val uri = ImageUtils.createCameraImageUri(context)
                                            pendingCameraUri = uri
                                            takePictureLauncher.launch(uri)
                                        } else {
                                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = Color.White
                                    ),
                                    border = androidx.compose.foundation.BorderStroke(1.5.dp, Color.White.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("take_photo_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CameraAlt,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = AppStrings.text(language, "फोटो खींचें", "Take Photo"),
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        val errText = mediaError ?: (aiTutorialState as? AiTutorialUiState.Error)?.message
                        if (!errText.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFF7F1D1D)
                            ) {
                                Text(
                                    text = errText,
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Action Row: Start Drawing + My Progress Card
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onOpenDrawCanvas() }
                        .testTag("start_drawing_cta"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(M7SkyTint),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Brush,
                                contentDescription = null,
                                tint = M7RoyalBlue
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = AppStrings.text(language, "चित्र बनाना शुरू करें", "Start Drawing"),
                                style = MaterialTheme.typography.titleMedium,
                                color = M7DeepNavy,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = AppStrings.text(language, "फ्री प्रैक्टिस कैनवास", "Free Practice Canvas"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onOpenProfile() },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = AppStrings.text(language, "मेरी प्रगति", "My Progress"),
                            style = MaterialTheme.typography.labelLarge,
                            color = M7DeepNavy,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$completedCount / $totalCount ${AppStrings.text(language, "पूरे हुए", "done")} • ${drawings.size} ${AppStrings.text(language, "चित्र", "art")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = M7RoyalBlue
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (completedCount.toFloat() / totalCount.toFloat()).coerceIn(0.05f, 1f) },
                            color = M7RoyalBlue,
                            trackColor = M7SkyTint,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    }
                }
            }
        }

        // Popular Sketches
        item {
            SectionCarousel(
                title = AppStrings.text(language, "लोकप्रिय स्केच (Learn Sketching)", "Popular Sketches"),
                tutorials = popularTutorials,
                language = language,
                onSeeAll = { onOpenExplore(null) },
                onTutorialClick = onOpenTutorial
            )
        }

        // Indian Cricket
        item {
            SectionCarousel(
                title = AppStrings.text(language, "भारतीय क्रिकेट सितारे", "Indian Cricket Stars"),
                tutorials = cricketTutorials,
                language = language,
                onSeeAll = { onOpenExplore("Indian Cricket") },
                onTutorialClick = onOpenTutorial
            )
        }

        // Football
        item {
            SectionCarousel(
                title = AppStrings.text(language, "फुटबॉल सुपरस्टार्स", "Football Superstars"),
                tutorials = footballTutorials,
                language = language,
                onSeeAll = { onOpenExplore("Football") },
                onTutorialClick = onOpenTutorial
            )
        }

        // Bollywood
        item {
            SectionCarousel(
                title = AppStrings.text(language, "बॉलीवुड सेलिब्रिटीज़", "Bollywood Celebrities"),
                tutorials = bollywoodTutorials,
                language = language,
                onSeeAll = { onOpenExplore("Bollywood") },
                onTutorialClick = onOpenTutorial
            )
        }

        // Anime & Cartoon
        item {
            SectionCarousel(
                title = AppStrings.text(language, "एनीमे और कार्टून", "Anime & Cartoon"),
                tutorials = animeTutorials,
                language = language,
                onSeeAll = { onOpenExplore("Anime & Cartoon") },
                onTutorialClick = onOpenTutorial
            )
        }

        // My Saved Drawings Preview
        if (drawings.isNotEmpty()) {
            item {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = AppStrings.text(language, "मेरे सेव किए गए चित्र", "My Saved Drawings"),
                            style = MaterialTheme.typography.titleLarge,
                            color = M7DeepNavy,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = onOpenMyDrawings) {
                            Text(
                                text = AppStrings.text(language, "सभी देखें", "See All"),
                                color = M7RoyalBlue
                            )
                        }
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(drawings.take(5), key = { it.id }) { drawing ->
                            val thumb = remember(drawing.thumbnailBase64) {
                                ImageUtils.decodeBase64Bitmap(drawing.thumbnailBase64)
                            }
                            Card(
                                modifier = Modifier
                                    .width(140.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onResumeDrawing(drawing) },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(92.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color(0xFFF8FAFF))
                                            .border(1.dp, M7CardBorder, RoundedCornerShape(12.dp)),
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
                                            Icon(
                                                imageVector = Icons.Rounded.Brush,
                                                contentDescription = null,
                                                tint = M7RoyalBlue
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = drawing.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = M7DeepNavy,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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

@Composable
private fun SectionCarousel(
    title: String,
    tutorials: List<SketchTutorial>,
    language: AppLanguage,
    onSeeAll: () -> Unit,
    onTutorialClick: (SketchTutorial) -> Unit
) {
    if (tutorials.isEmpty()) return
    Column(modifier = Modifier.padding(top = 14.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = M7DeepNavy,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onSeeAll) {
                Text(
                    text = AppStrings.text(language, "सभी देखें", "See All"),
                    color = M7RoyalBlue,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(tutorials, key = { it.id }) { tutorial ->
                TutorialCard(
                    tutorial = tutorial,
                    language = language,
                    onClick = { onTutorialClick(tutorial) },
                    modifier = Modifier.width(172.dp)
                )
            }
        }
    }
}
