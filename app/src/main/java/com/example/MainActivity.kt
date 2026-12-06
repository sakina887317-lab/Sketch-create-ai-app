package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.AppLanguage
import com.example.core.AppStrings
import com.example.core.LanguagePreferenceManager
import com.example.core.configureAppCheck
import com.example.data.ai.AiSketchRepository
import com.example.data.firebase.CatalogRepository
import com.example.data.firebase.DrawingsRepository
import com.example.data.firebase.UserRepository
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.authStateFlow
import com.example.data.firebase.signOut
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.MyDrawingsScreen
import com.example.ui.screens.PracticeCanvasScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.TutorialPlayerScreen
import com.example.ui.theme.M7DeepNavy
import com.example.ui.theme.M7RoyalBlue
import com.example.ui.theme.M7SketchTheme
import com.example.ui.theme.M7SkyTint
import com.example.ui.viewmodel.M7SketchViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

private enum class M7Tab(
    val icon: ImageVector,
    val tag: String
) {
    HOME(Icons.Rounded.Home, "nav_home"),
    EXPLORE(Icons.Rounded.Explore, "nav_explore"),
    DRAW(Icons.Rounded.Brush, "nav_draw"),
    MY_DRAWINGS(Icons.Rounded.CollectionsBookmark, "nav_my_drawings"),
    PROFILE(Icons.Rounded.Person, "nav_profile")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // App Check MUST be configured before Firebase AI / Firestore / setContent
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val languageManager = remember { LanguagePreferenceManager(context.applicationContext) }
            val credentialManager = remember { CredentialManager.create(context) }

            val appLanguage by languageManager.languageFlow.collectAsStateWithLifecycle(
                initialValue = AppLanguage.HINDI
            )
            val currentUser by remember { Firebase.auth.authStateFlow() }
                .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

            var checkingSession by remember { mutableStateOf(Firebase.auth.currentUser == null) }

            LaunchedEffect(Unit) {
                if (Firebase.auth.currentUser != null) {
                    checkingSession = false
                } else {
                    attemptAutoSignIn(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = { checkingSession = false },
                        onUnauthenticated = { checkingSession = false },
                        scope = scope
                    )
                }
            }

            M7SketchTheme(isHindi = appLanguage == AppLanguage.HINDI) {
                when {
                    checkingSession -> BrandedSplashScreen(language = appLanguage)
                    currentUser == null -> AuthScreen(
                        language = appLanguage,
                        onLanguageChange = { newLang ->
                            scope.launch { languageManager.setLanguage(newLang) }
                        },
                        onAuthSuccess = { checkingSession = false }
                    )
                    else -> {
                        val uid = currentUser!!.uid
                        androidx.compose.runtime.key(uid) {
                            AuthenticatedM7Studio(
                                uid = uid,
                                languageManager = languageManager,
                                credentialManager = credentialManager
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BrandedSplashScreen(language: AppLanguage) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(colors = listOf(M7DeepNavy, M7RoyalBlue))
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(136.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(4.dp, Color.White, CircleShape)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.m7_sketch_logo),
                    contentDescription = "M7 Sketch Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "M7 Sketch",
                style = MaterialTheme.typography.displaySmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = AppStrings.tagline(language),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.88f)
            )
            Spacer(modifier = Modifier.height(24.dp))
            CircularProgressIndicator(color = Color.White, strokeWidth = 3.dp)
        }
    }
}

@Composable
private fun AuthenticatedM7Studio(
    uid: String,
    languageManager: LanguagePreferenceManager,
    credentialManager: CredentialManager
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val viewModel: M7SketchViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                val appCtx = context.applicationContext
                M7SketchViewModel(
                    userRepository = UserRepository(appCtx),
                    drawingsRepository = DrawingsRepository(appCtx),
                    catalogRepository = CatalogRepository(appCtx),
                    aiSketchRepository = AiSketchRepository(),
                    languagePrefs = languageManager,
                    currentUserId = uid
                )
            }
        }
    )

    val language by viewModel.language.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val userProfileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val drawingsState by viewModel.drawingsState.collectAsStateWithLifecycle()
    val progressState by viewModel.progressState.collectAsStateWithLifecycle()
    val categoriesState by viewModel.categoriesState.collectAsStateWithLifecycle()
    val appSettingsState by viewModel.appSettingsState.collectAsStateWithLifecycle()
    val allTutorials by viewModel.allTutorials.collectAsStateWithLifecycle()
    val aiTutorialState by viewModel.aiTutorialState.collectAsStateWithLifecycle()
    val aiCoachState by viewModel.aiCoachState.collectAsStateWithLifecycle()
    val activeTutorial by viewModel.activeTutorial.collectAsStateWithLifecycle()
    val activeTutorialBitmap by viewModel.activeTutorialBitmap.collectAsStateWithLifecycle()
    val canvasState by viewModel.canvasState.collectAsStateWithLifecycle()
    val bannerFeedback by viewModel.bannerFeedback.collectAsStateWithLifecycle()

    val adminUsersState by viewModel.adminUsersState.collectAsStateWithLifecycle()
    val adminTutorialsState by viewModel.adminTutorialsState.collectAsStateWithLifecycle()
    val adminReportsState by viewModel.adminReportsState.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(M7Tab.HOME) }
    var exploreInitialCategory by remember { mutableStateOf<String?>(null) }
    var showTutorialPlayer by remember { mutableStateOf(false) }
    var showAdminPanel by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(bannerFeedback) {
        val msg = bannerFeedback
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBannerFeedback()
        }
    }

    val toggleLang: () -> Unit = {
        val next = if (language == AppLanguage.HINDI) AppLanguage.ENGLISH else AppLanguage.HINDI
        viewModel.setLanguage(next)
    }

    val openTutorialPlayer: (com.example.data.model.SketchTutorial) -> Unit = { tutorial ->
        if (activeTutorial?.id != tutorial.id) {
            viewModel.openTutorial(tutorial, null)
        }
        showTutorialPlayer = true
    }

    if (showAdminPanel && isAdmin) {
        AdminPanelScreen(
            isAdmin = isAdmin,
            language = language,
            tutorialsState = adminTutorialsState,
            categories = categoriesState,
            usersState = adminUsersState,
            reportsState = adminReportsState,
            appSettings = appSettingsState,
            onGenerateAiSteps = { bmp, diff -> viewModel.generateStepsForAdmin(bmp, diff) },
            onSaveTutorial = { id, en, hi, cat, diff, pub, steps, b64 ->
                viewModel.adminSaveTutorial(id, en, hi, cat, diff, pub, steps, b64)
            },
            onDeleteTutorial = { viewModel.adminDeleteTutorial(it) },
            onSaveCategory = { id, en, hi, sort -> viewModel.adminSaveCategory(id, en, hi, sort) },
            onDeleteCategory = { viewModel.adminDeleteCategory(it) },
            onSetUserBlocked = { targetId, blocked -> viewModel.adminSetUserBlocked(targetId, blocked) },
            onGrantAdmin = { targetUid, targetEmail -> viewModel.adminGrantAdminAccess(targetUid, targetEmail) },
            onResolveReport = { reportId, status, note -> viewModel.adminResolveReport(reportId, status, note) },
            onSaveSettings = { en, hi, diff -> viewModel.adminSaveAppSettings(en, hi, diff) },
            onBack = { showAdminPanel = false }
        )
        return
    }

    val currentActiveTutorial = activeTutorial
    if (showTutorialPlayer && currentActiveTutorial != null) {
        TutorialPlayerScreen(
            tutorial = currentActiveTutorial,
            referenceBitmap = activeTutorialBitmap,
            language = language,
            onLanguageToggle = toggleLang,
            aiCoachState = aiCoachState,
            onAskCoach = { q, t, s -> viewModel.askDrawingTutor(q, t, s) },
            onRecordProgress = { diff, step, total, done ->
                viewModel.recordTutorialProgress(currentActiveTutorial, diff, step, total, done)
            },
            onPracticeOnCanvas = { stepsUpToCurrent, bmp ->
                viewModel.openTutorialInCanvas(currentActiveTutorial, stepsUpToCurrent, bmp)
                showTutorialPlayer = false
                currentTab = M7Tab.DRAW
            },
            onSubmitReport = { type, id, reason -> viewModel.submitReport(type, id, reason) },
            onBack = { showTutorialPlayer = false }
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 840.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = Color.White) {
                        M7Tab.entries.forEach { tab ->
                            val label = tabLabel(tab, language)
                            NavigationBarItem(
                                selected = currentTab == tab,
                                onClick = { currentTab = tab },
                                icon = { Icon(tab.icon, contentDescription = label) },
                                label = { Text(label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = M7RoyalBlue,
                                    selectedTextColor = M7RoyalBlue,
                                    indicatorColor = M7SkyTint
                                ),
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = Color.White,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        M7Tab.entries.forEach { tab ->
                            val label = tabLabel(tab, language)
                            NavigationRailItem(
                                selected = currentTab == tab,
                                onClick = { currentTab = tab },
                                icon = { Icon(tab.icon, contentDescription = label) },
                                label = { Text(label, maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = M7RoyalBlue,
                                    selectedTextColor = M7RoyalBlue,
                                    indicatorColor = M7SkyTint
                                ),
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (currentTab) {
                        M7Tab.HOME -> HomeDashboardScreen(
                            language = language,
                            onLanguageToggle = toggleLang,
                            userProfileState = userProfileState,
                            drawingsState = drawingsState,
                            progressState = progressState,
                            tutorials = allTutorials,
                            appSettings = appSettingsState,
                            aiTutorialState = aiTutorialState,
                            onClearAiState = { viewModel.clearAiTutorialState() },
                            onGenerateAiTutorial = { bmp, diff ->
                                viewModel.generateAiTutorialFromPhoto(bmp, diff)
                            },
                            onOpenTutorial = openTutorialPlayer,
                            onOpenExplore = { category ->
                                exploreInitialCategory = category
                                currentTab = M7Tab.EXPLORE
                            },
                            onOpenDrawCanvas = {
                                viewModel.startFreshCanvas()
                                currentTab = M7Tab.DRAW
                            },
                            onOpenMyDrawings = { currentTab = M7Tab.MY_DRAWINGS },
                            onOpenProfile = { currentTab = M7Tab.PROFILE },
                            onResumeDrawing = { drawing ->
                                viewModel.loadSavedDrawingIntoCanvas(drawing)
                                currentTab = M7Tab.DRAW
                            }
                        )

                        M7Tab.EXPLORE -> ExploreScreen(
                            language = language,
                            onLanguageToggle = toggleLang,
                            tutorials = allTutorials,
                            remoteCategories = categoriesState,
                            initialCategory = exploreInitialCategory,
                            onOpenTutorial = openTutorialPlayer
                        )

                        M7Tab.DRAW -> PracticeCanvasScreen(
                            language = language,
                            canvasState = canvasState,
                            onStrokeCompleted = { viewModel.addCanvasStroke(it) },
                            onUndo = { viewModel.undoCanvasStroke() },
                            onRedo = { viewModel.redoCanvasStroke() },
                            onClear = { viewModel.clearCanvas() },
                            onSelectTool = { viewModel.setCanvasTool(it) },
                            onSelectColor = { viewModel.setCanvasColor(it) },
                            onBrushSizeChange = { viewModel.setCanvasBrushSize(it) },
                            onTogglePanMode = { viewModel.togglePanMode(it) },
                            onZoomBy = { viewModel.zoomCanvasBy(it) },
                            onResetView = { viewModel.resetCanvasViewport() },
                            onPanChange = { viewModel.updateCanvasPan(it) },
                            onTitleChange = { viewModel.setCanvasTitle(it) },
                            onReferenceBitmapChange = { viewModel.setCanvasReferenceBitmap(it) },
                            onGuideOpacityChange = { viewModel.setCanvasGuideOpacity(it) },
                            onToggleCompare = { viewModel.toggleCompareSideBySide() },
                            onSaveToCloud = { markDone -> viewModel.saveCurrentDrawingToCloud(markDone) },
                            onShowMessage = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        )

                        M7Tab.MY_DRAWINGS -> MyDrawingsScreen(
                            language = language,
                            onLanguageToggle = toggleLang,
                            drawingsState = drawingsState,
                            progressState = progressState,
                            allTutorials = allTutorials,
                            onResumeDrawing = { drawing ->
                                viewModel.loadSavedDrawingIntoCanvas(drawing)
                                currentTab = M7Tab.DRAW
                            },
                            onDeleteDrawing = { viewModel.deleteSavedDrawing(it) },
                            onOpenTutorial = openTutorialPlayer,
                            onOpenCanvasFresh = {
                                viewModel.startFreshCanvas()
                                currentTab = M7Tab.DRAW
                            }
                        )

                        M7Tab.PROFILE -> ProfileScreen(
                            language = language,
                            onLanguageChange = { viewModel.setLanguage(it) },
                            userProfileState = userProfileState,
                            drawingsState = drawingsState,
                            progressState = progressState,
                            isAdmin = isAdmin,
                            onOpenAdminPanel = { showAdminPanel = true },
                            onLogout = { signOut(credentialManager, scope) }
                        )
                    }
                }
            }
        }
    }
}

private fun tabLabel(tab: M7Tab, language: AppLanguage): String = when (tab) {
    M7Tab.HOME -> AppStrings.navHome(language)
    M7Tab.EXPLORE -> AppStrings.navExplore(language)
    M7Tab.DRAW -> AppStrings.navDraw(language)
    M7Tab.MY_DRAWINGS -> AppStrings.navMyDrawings(language)
    M7Tab.PROFILE -> AppStrings.navProfile(language)
}
