package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.data.catalog.CuratedCatalog
import com.example.data.model.AdminTutorialDoc
import com.example.data.model.AppSettings
import com.example.data.model.CategoryItem
import com.example.data.model.ContentReport
import com.example.data.model.DifficultyLevel
import com.example.data.model.SketchJsonCodec
import com.example.data.model.TutorialStep
import com.example.data.model.UserProfile
import com.example.ui.theme.M7DeepNavy
import com.example.ui.theme.M7Emerald
import com.example.ui.theme.M7RoyalBlue
import com.example.ui.viewmodel.UiState
import com.example.util.ImageUtils
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    isAdmin: Boolean,
    language: AppLanguage,
    tutorialsState: UiState<List<AdminTutorialDoc>>,
    categories: List<CategoryItem>,
    usersState: UiState<List<UserProfile>>,
    reportsState: UiState<List<ContentReport>>,
    appSettings: AppSettings?,
    onGenerateAiSteps: suspend (Bitmap, DifficultyLevel) -> Result<List<TutorialStep>>,
    onSaveTutorial: (
        existingId: String?,
        titleEn: String,
        titleHi: String,
        category: String,
        difficulty: DifficultyLevel,
        published: Boolean,
        steps: List<TutorialStep>,
        previewBase64: String?
    ) -> Unit,
    onDeleteTutorial: (String) -> Unit,
    onSaveCategory: (existingId: String?, nameEn: String, nameHi: String, sortOrder: Long) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onSetUserBlocked: (userId: String, blocked: Boolean) -> Unit,
    onGrantAdmin: (uid: String, email: String) -> Unit,
    onResolveReport: (reportId: String, status: String, note: String) -> Unit,
    onSaveSettings: (announcementEn: String, announcementHi: String, defaultDifficulty: DifficultyLevel) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    if (!isAdmin) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                Text(
                    text = "Owner Admin Access Required",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onBack) { Text("Return") }
            }
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Surface(color = M7DeepNavy, contentColor = Color.White) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column {
                    Text(
                        text = "M7 Sketch Owner Admin",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Manage Tutorials, Categories, Users & Reports",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }

        PrimaryScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White,
            contentColor = M7RoyalBlue
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Tutorials") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Categories") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Users & Reports") })
            Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text("App Settings") })
        }

        when (selectedTab) {
            0 -> AdminTutorialsTab(
                tutorialsState = tutorialsState,
                onGenerateAiSteps = onGenerateAiSteps,
                onSaveTutorial = onSaveTutorial,
                onDeleteTutorial = onDeleteTutorial
            )
            1 -> AdminCategoriesTab(
                categories = categories,
                onSaveCategory = onSaveCategory,
                onDeleteCategory = onDeleteCategory
            )
            2 -> AdminUsersAndReportsTab(
                usersState = usersState,
                reportsState = reportsState,
                onSetUserBlocked = onSetUserBlocked,
                onGrantAdmin = onGrantAdmin,
                onResolveReport = onResolveReport
            )
            else -> AdminSettingsTab(
                appSettings = appSettings,
                onSaveSettings = onSaveSettings
            )
        }
    }
}

@Composable
private fun AdminTutorialsTab(
    tutorialsState: UiState<List<AdminTutorialDoc>>,
    onGenerateAiSteps: suspend (Bitmap, DifficultyLevel) -> Result<List<TutorialStep>>,
    onSaveTutorial: (String?, String, String, String, DifficultyLevel, Boolean, List<TutorialStep>, String?) -> Unit,
    onDeleteTutorial: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var editingId by remember { mutableStateOf<String?>(null) }
    var titleEn by remember { mutableStateOf("") }
    var titleHi by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Indian Cricket") }
    var difficulty by remember { mutableStateOf(DifficultyLevel.BEGINNER) }
    var published by remember { mutableStateOf(true) }
    var previewBase64 by remember { mutableStateOf<String?>(null) }
    var stepsList by remember { mutableStateOf(CuratedCatalog.allTutorials.first().stepsBeginner) }
    var generatingAi by remember { mutableStateOf(false) }
    var aiStatusMsg by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val bmp = ImageUtils.decodeScaledBitmapFromUri(context, uri, 640)
                if (bmp != null) {
                    previewBase64 = ImageUtils.bitmapToCompactBase64(bmp, 320, 72)
                    generatingAi = true
                    aiStatusMsg = null
                    onGenerateAiSteps(bmp, difficulty)
                        .onSuccess { generated ->
                            stepsList = generated
                            aiStatusMsg = "Generated ${generated.size} AI steps from photo!"
                        }
                        .onFailure { err ->
                            aiStatusMsg = err.localizedMessage ?: "AI step generation failed"
                        }
                    generatingAi = false
                }
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (editingId == null) "Publish New Sketch Tutorial" else "Edit Tutorial",
                        style = MaterialTheme.typography.titleMedium,
                        color = M7DeepNavy,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = titleEn,
                        onValueChange = { titleEn = it },
                        label = { Text("Title (English)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = titleHi,
                        onValueChange = { titleHi = it },
                        label = { Text("Title (Hindi)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Category (e.g. Indian Cricket, Bollywood, Anime & Cartoon)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DifficultyLevel.entries.forEach { lvl ->
                            FilterChip(
                                selected = difficulty == lvl,
                                onClick = { difficulty = lvl },
                                label = { Text(lvl.key) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Published to Users", color = M7DeepNavy)
                        Switch(checked = published, onCheckedChange = { published = it })
                    }

                    OutlinedButton(
                        onClick = {
                            imagePicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !generatingAi,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (generatingAi) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generating AI Progressive Steps...")
                        } else {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Upload Photo & Auto-Generate AI Steps")
                        }
                    }

                    if (!aiStatusMsg.isNullOrBlank()) {
                        Text(
                            text = aiStatusMsg.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = M7RoyalBlue
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                onSaveTutorial(
                                    editingId,
                                    titleEn,
                                    titleHi.ifBlank { titleEn },
                                    category,
                                    difficulty,
                                    published,
                                    stepsList,
                                    previewBase64
                                )
                                editingId = null
                                titleEn = ""
                                titleHi = ""
                                previewBase64 = null
                            },
                            enabled = titleEn.isNotBlank() && stepsList.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(containerColor = M7RoyalBlue),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (editingId == null) "Publish Tutorial" else "Update Tutorial")
                        }
                        if (editingId != null) {
                            TextButton(onClick = {
                                editingId = null
                                titleEn = ""
                                titleHi = ""
                                previewBase64 = null
                            }) { Text("Cancel") }
                        }
                    }
                }
            }
        }

        when (tutorialsState) {
            is UiState.Loading -> item { CircularProgressIndicator() }
            is UiState.Error -> item { Text(tutorialsState.message, color = MaterialTheme.colorScheme.error) }
            is UiState.Success -> {
                items(tutorialsState.data, key = { it.id }) { doc ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(doc.titleEn, fontWeight = FontWeight.Bold, color = M7DeepNavy)
                                Text(
                                    text = "${doc.category} • ${doc.difficulty} • ${if (doc.published) "Published" else "Draft"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(onClick = {
                                editingId = doc.id
                                titleEn = doc.titleEn
                                titleHi = doc.titleHi
                                category = doc.category
                                difficulty = DifficultyLevel.fromKey(doc.difficulty)
                                published = doc.published
                                previewBase64 = doc.previewImageBase64
                                stepsList = SketchJsonCodec.decodeTutorialSteps(doc.stepsJson)
                            }) { Text("Edit") }
                            IconButton(onClick = { onDeleteTutorial(doc.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCategoriesTab(
    categories: List<CategoryItem>,
    onSaveCategory: (String?, String, String, Long) -> Unit,
    onDeleteCategory: (String) -> Unit
) {
    var nameEn by remember { mutableStateOf("") }
    var nameHi by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Add Custom Category", fontWeight = FontWeight.Bold, color = M7DeepNavy)
                    OutlinedTextField(
                        value = nameEn,
                        onValueChange = { nameEn = it },
                        label = { Text("Category Name (English)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = nameHi,
                        onValueChange = { nameHi = it },
                        label = { Text("Category Name (Hindi)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onSaveCategory(null, nameEn, nameHi.ifBlank { nameEn }, (categories.size + 1).toLong())
                            nameEn = ""
                            nameHi = ""
                        },
                        enabled = nameEn.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = M7RoyalBlue),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Category")
                    }
                }
            }
        }

        items(categories, key = { it.id }) { cat ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(cat.nameEn, fontWeight = FontWeight.Bold, color = M7DeepNavy)
                        Text(cat.nameHi, style = MaterialTheme.typography.labelSmall, color = M7RoyalBlue)
                    }
                    IconButton(onClick = { onDeleteCategory(cat.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete category", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminUsersAndReportsTab(
    usersState: UiState<List<UserProfile>>,
    reportsState: UiState<List<ContentReport>>,
    onSetUserBlocked: (String, Boolean) -> Unit,
    onGrantAdmin: (String, String) -> Unit,
    onResolveReport: (String, String, String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = "Registered Users",
                style = MaterialTheme.typography.titleMedium,
                color = M7DeepNavy,
                fontWeight = FontWeight.Bold
            )
        }

        when (usersState) {
            is UiState.Loading -> item { CircularProgressIndicator() }
            is UiState.Error -> item { Text(usersState.message, color = MaterialTheme.colorScheme.error) }
            is UiState.Success -> {
                items(usersState.data, key = { it.id }) { user ->
                    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(user.displayName, fontWeight = FontWeight.Bold, color = M7DeepNavy)
                                Text(user.email, style = MaterialTheme.typography.labelSmall)
                            }
                            IconButton(onClick = { onGrantAdmin(user.userId.ifBlank { user.id }, user.email) }) {
                                Icon(Icons.Rounded.VerifiedUser, contentDescription = "Grant Admin", tint = M7RoyalBlue)
                            }
                            IconButton(onClick = { onSetUserBlocked(user.userId.ifBlank { user.id }, !user.blocked) }) {
                                Icon(
                                    imageVector = if (user.blocked) Icons.Rounded.CheckCircle else Icons.Rounded.Block,
                                    contentDescription = if (user.blocked) "Unblock" else "Block",
                                    tint = if (user.blocked) M7Emerald else MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "User Reports",
                style = MaterialTheme.typography.titleMedium,
                color = M7DeepNavy,
                fontWeight = FontWeight.Bold
            )
        }

        when (reportsState) {
            is UiState.Loading -> item { CircularProgressIndicator() }
            is UiState.Error -> item { Text(reportsState.message, color = MaterialTheme.colorScheme.error) }
            is UiState.Success -> {
                if (reportsState.data.isEmpty()) {
                    item { Text("No open reports.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                } else {
                    items(reportsState.data, key = { it.id }) { report ->
                        Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "${report.targetType}: ${report.targetId} (${report.status})",
                                    fontWeight = FontWeight.Bold,
                                    color = M7DeepNavy
                                )
                                Text(report.reason, style = MaterialTheme.typography.bodyMedium)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onResolveReport(report.id, "resolved", "Reviewed by M7 Sketch Owner") },
                                        colors = ButtonDefaults.buttonColors(containerColor = M7Emerald)
                                    ) { Text("Resolve") }
                                    OutlinedButton(
                                        onClick = { onResolveReport(report.id, "dismissed", "Dismissed") }
                                    ) { Text("Dismiss") }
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
private fun AdminSettingsTab(
    appSettings: AppSettings?,
    onSaveSettings: (String, String, DifficultyLevel) -> Unit
) {
    var announcementEn by remember(appSettings?.announcementEn) {
        mutableStateOf(appSettings?.announcementEn.orEmpty())
    }
    var announcementHi by remember(appSettings?.announcementHi) {
        mutableStateOf(appSettings?.announcementHi.orEmpty())
    }
    var defaultDiff by remember(appSettings?.defaultDifficulty) {
        mutableStateOf(DifficultyLevel.fromKey(appSettings?.defaultDifficulty))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Global Dashboard Announcement & Defaults", fontWeight = FontWeight.Bold, color = M7DeepNavy)
                OutlinedTextField(
                    value = announcementHi,
                    onValueChange = { announcementHi = it },
                    label = { Text("Hindi Banner Announcement") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = announcementEn,
                    onValueChange = { announcementEn = it },
                    label = { Text("English Banner Announcement") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Default AI Sketch Difficulty", style = MaterialTheme.typography.labelLarge, color = M7DeepNavy)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DifficultyLevel.entries.forEach { lvl ->
                        FilterChip(
                            selected = defaultDiff == lvl,
                            onClick = { defaultDiff = lvl },
                            label = { Text(lvl.key) }
                        )
                    }
                }
                Button(
                    onClick = { onSaveSettings(announcementEn, announcementHi, defaultDiff) },
                    colors = ButtonDefaults.buttonColors(containerColor = M7RoyalBlue),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Publish Global Settings")
                }
            }
        }
    }
}
