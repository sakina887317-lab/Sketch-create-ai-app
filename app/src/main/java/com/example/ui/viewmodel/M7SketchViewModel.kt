package com.example.ui.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AppLanguage
import com.example.core.LanguagePreferenceManager
import com.example.data.ai.AiSketchRepository
import com.example.data.catalog.CuratedCatalog
import com.example.data.firebase.CatalogRepository
import com.example.data.firebase.DrawingsRepository
import com.example.data.firebase.UserRepository
import com.example.data.model.AdminTutorialDoc
import com.example.data.model.AppSettings
import com.example.data.model.CanvasStroke
import com.example.data.model.CategoryItem
import com.example.data.model.ContentReport
import com.example.data.model.DifficultyLevel
import com.example.data.model.DrawingTool
import com.example.data.model.SavedDrawing
import com.example.data.model.SketchJsonCodec
import com.example.data.model.SketchTutorial
import com.example.data.model.TutorialProgress
import com.example.data.model.TutorialStep
import com.example.data.model.UserProfile
import com.example.util.ImageUtils
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiTutorialUiState {
    data object Idle : AiTutorialUiState
    data object Analyzing : AiTutorialUiState
    data class Ready(val tutorial: SketchTutorial, val sourceBitmap: Bitmap) : AiTutorialUiState
    data class Error(val message: String) : AiTutorialUiState
}

sealed interface AiCoachUiState {
    data object Idle : AiCoachUiState
    data object Thinking : AiCoachUiState
    data class Answer(val text: String) : AiCoachUiState
    data class Error(val message: String) : AiCoachUiState
}

data class CanvasSessionState(
    val editingDrawingId: String? = null,
    val title: String = "My M7 Sketch",
    val linkedTutorialId: String? = null,
    val linkedTutorialTitle: String? = null,
    val strokes: List<CanvasStroke> = emptyList(),
    val redoStack: List<CanvasStroke> = emptyList(),
    val activeColorArgb: Long = 0xFF0F1E36,
    val brushSize: Float = 6f,
    val tool: DrawingTool = DrawingTool.PENCIL,
    val panMode: Boolean = false,
    val zoomScale: Float = 1f,
    val panOffset: Offset = Offset.Zero,
    val guideSteps: List<TutorialStep> = emptyList(),
    val referenceBitmap: Bitmap? = null,
    val guideOpacity: Float = 0.25f,
    val compareSideBySide: Boolean = false,
    val isSaving: Boolean = false,
    val statusMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class M7SketchViewModel(
    private val userRepository: UserRepository,
    private val drawingsRepository: DrawingsRepository,
    private val catalogRepository: CatalogRepository,
    private val aiSketchRepository: AiSketchRepository,
    private val languagePrefs: LanguagePreferenceManager,
    private val currentUserId: String
) : ViewModel() {

    private companion object {
        const val TAG = "M7SketchVM"
        const val STOP_TIMEOUT_MS = 5000L
    }

    val language: StateFlow<AppLanguage> = languagePrefs.languageFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppLanguage.HINDI)

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    val userProfileState: StateFlow<UiState<UserProfile?>> =
        wrapStream(userRepository.observeProfile(currentUserId), "Failed to load profile")

    val drawingsState: StateFlow<UiState<List<SavedDrawing>>> =
        wrapStream(drawingsRepository.observeDrawings(currentUserId), "Failed to load drawings")

    val progressState: StateFlow<UiState<List<TutorialProgress>>> =
        wrapStream(drawingsRepository.observeProgress(currentUserId), "Failed to load progress")

    val categoriesState: StateFlow<List<CategoryItem>> = catalogRepository.observeActiveCategories()
        .catch { error ->
            val firestoreError = unwrapFirestoreError(error)
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Category stream error", firestoreError ?: error)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val appSettingsState: StateFlow<AppSettings?> = catalogRepository.observePublicAppSettings()
        .catch { error ->
            val firestoreError = unwrapFirestoreError(error)
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "App settings stream error", firestoreError ?: error)
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    val allTutorials: StateFlow<List<SketchTutorial>> = catalogRepository.observePublishedTutorials()
        .map { remoteDocs ->
            val remoteConverted = remoteDocs.map { it.toSketchTutorial() }
            remoteConverted + CuratedCatalog.allTutorials
        }
        .catch { error ->
            val firestoreError = unwrapFirestoreError(error)
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Published tutorials stream error; falling back to built-in catalog", firestoreError ?: error)
            emit(CuratedCatalog.allTutorials)
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            CuratedCatalog.allTutorials
        )

    // Admin-only streams gated behind verified admin status
    val adminUsersState: StateFlow<UiState<List<UserProfile>>> = _isAdmin
        .flatMapLatest { admin ->
            if (!admin) flowOf(UiState.Success(emptyList()))
            else wrapFlow(userRepository.observeAllUsersForAdmin(), "Failed to load users")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val adminTutorialsState: StateFlow<UiState<List<AdminTutorialDoc>>> = _isAdmin
        .flatMapLatest { admin ->
            if (!admin) flowOf(UiState.Success(emptyList()))
            else wrapFlow(catalogRepository.observeAllTutorialsForAdmin(), "Failed to load admin tutorials")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val adminReportsState: StateFlow<UiState<List<ContentReport>>> = _isAdmin
        .flatMapLatest { admin ->
            if (!admin) flowOf(UiState.Success(emptyList()))
            else wrapFlow(catalogRepository.observeReportsForAdmin(), "Failed to load reports")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    private val _aiTutorialState = MutableStateFlow<AiTutorialUiState>(AiTutorialUiState.Idle)
    val aiTutorialState: StateFlow<AiTutorialUiState> = _aiTutorialState.asStateFlow()

    private val _aiCoachState = MutableStateFlow<AiCoachUiState>(AiCoachUiState.Idle)
    val aiCoachState: StateFlow<AiCoachUiState> = _aiCoachState.asStateFlow()

    private val _activeTutorial = MutableStateFlow<SketchTutorial?>(null)
    val activeTutorial: StateFlow<SketchTutorial?> = _activeTutorial.asStateFlow()

    private val _activeTutorialBitmap = MutableStateFlow<Bitmap?>(null)
    val activeTutorialBitmap: StateFlow<Bitmap?> = _activeTutorialBitmap.asStateFlow()

    private val _canvasState = MutableStateFlow(CanvasSessionState())
    val canvasState: StateFlow<CanvasSessionState> = _canvasState.asStateFlow()

    private val _bannerFeedback = MutableStateFlow<String?>(null)
    val bannerFeedback: StateFlow<String?> = _bannerFeedback.asStateFlow()

    init {
        viewModelScope.launch {
            val langCode = language.value.code
            userRepository.ensureUserProfile(langCode)
            _isAdmin.value = userRepository.checkIsAdmin()
        }
    }

    private fun unwrapFirestoreError(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    private fun <T> wrapFlow(source: Flow<T>, fallbackMsg: String): Flow<UiState<T>> =
        source.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = unwrapFirestoreError(error)
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, fallbackMsg, root)
                emit(UiState.Error(root.message ?: fallbackMsg))
            }

    private fun <T> wrapStream(source: Flow<T>, fallbackMsg: String): StateFlow<UiState<T>> =
        wrapFlow(source, fallbackMsg)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    fun clearBannerFeedback() {
        _bannerFeedback.value = null
    }

    fun setLanguage(newLanguage: AppLanguage) {
        viewModelScope.launch {
            languagePrefs.setLanguage(newLanguage)
            userRepository.updatePreferredLanguage(newLanguage.code)
        }
    }

    fun openTutorial(tutorial: SketchTutorial, referenceBitmap: Bitmap? = null) {
        _activeTutorial.value = tutorial
        _activeTutorialBitmap.value = referenceBitmap
        _aiCoachState.value = AiCoachUiState.Idle
    }

    fun clearAiTutorialState() {
        _aiTutorialState.value = AiTutorialUiState.Idle
    }

    fun generateAiTutorialFromPhoto(bitmap: Bitmap, difficulty: DifficultyLevel) {
        viewModelScope.launch {
            _aiTutorialState.value = AiTutorialUiState.Analyzing
            try {
                val thumbBase64 = ImageUtils.bitmapToCompactBase64(bitmap, maxDimension = 320, quality = 70)
                val tutorial = aiSketchRepository.generateProgressiveTutorialFromImage(
                    bitmap = bitmap,
                    difficulty = difficulty,
                    previewBase64 = thumbBase64
                )
                _activeTutorial.value = tutorial
                _activeTutorialBitmap.value = bitmap
                _aiCoachState.value = AiCoachUiState.Idle
                _aiTutorialState.value = AiTutorialUiState.Ready(tutorial, bitmap)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI tutorial generation failed", e)
                _aiTutorialState.value = AiTutorialUiState.Error(
                    e.localizedMessage ?: "AI sketch analysis failed. Please try again."
                )
            }
        }
    }

    fun askDrawingTutor(question: String, tutorialTitle: String, stepContext: String) {
        if (question.isBlank()) return
        viewModelScope.launch {
            _aiCoachState.value = AiCoachUiState.Thinking
            try {
                aiSketchRepository.askDrawingTutorStream(
                    question = question,
                    tutorialTitle = tutorialTitle,
                    stepContext = stepContext,
                    language = language.value
                ).collect { reply ->
                    _aiCoachState.value = if (reply.isNotBlank()) {
                        AiCoachUiState.Answer(reply)
                    } else {
                        AiCoachUiState.Error("No reply received from AI coach.")
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI coach failed", e)
                _aiCoachState.value = AiCoachUiState.Error(
                    e.localizedMessage ?: "Unable to reach AI Coach."
                )
            }
        }
    }

    fun recordTutorialProgress(
        tutorial: SketchTutorial,
        difficulty: DifficultyLevel,
        currentStep: Int,
        totalSteps: Int,
        completed: Boolean
    ) {
        viewModelScope.launch {
            val res = drawingsRepository.upsertProgress(
                tutorialId = tutorial.id,
                tutorialTitle = tutorial.titleEn.ifBlank { tutorial.titleHi },
                category = tutorial.category,
                difficulty = difficulty.key,
                currentStep = currentStep,
                totalSteps = totalSteps,
                completed = completed
            )
            if (res.getOrNull() == true) {
                userRepository.incrementUserStats(tutorialsDelta = 1L, xpDelta = 50L)
            }
        }
    }

    // --- CANVAS ACTIONS ---
    fun addCanvasStroke(stroke: CanvasStroke) {
        val current = _canvasState.value
        _canvasState.value = current.copy(
            strokes = current.strokes + stroke,
            redoStack = emptyList(),
            statusMessage = null
        )
    }

    fun undoCanvasStroke() {
        val current = _canvasState.value
        if (current.strokes.isEmpty()) return
        val removed = current.strokes.last()
        _canvasState.value = current.copy(
            strokes = current.strokes.dropLast(1),
            redoStack = current.redoStack + removed
        )
    }

    fun redoCanvasStroke() {
        val current = _canvasState.value
        if (current.redoStack.isEmpty()) return
        val restored = current.redoStack.last()
        _canvasState.value = current.copy(
            strokes = current.strokes + restored,
            redoStack = current.redoStack.dropLast(1)
        )
    }

    fun clearCanvas() {
        _canvasState.value = _canvasState.value.copy(
            strokes = emptyList(),
            redoStack = emptyList(),
            statusMessage = null
        )
    }

    fun setCanvasTool(tool: DrawingTool) {
        _canvasState.value = _canvasState.value.copy(tool = tool, panMode = false)
    }

    fun setCanvasColor(colorArgb: Long) {
        _canvasState.value = _canvasState.value.copy(activeColorArgb = colorArgb, panMode = false)
    }

    fun setCanvasBrushSize(size: Float) {
        _canvasState.value = _canvasState.value.copy(brushSize = size.coerceIn(2f, 40f))
    }

    fun togglePanMode(enabled: Boolean) {
        _canvasState.value = _canvasState.value.copy(panMode = enabled)
    }

    fun zoomCanvasBy(delta: Float) {
        val next = (_canvasState.value.zoomScale + delta).coerceIn(0.6f, 3.0f)
        _canvasState.value = _canvasState.value.copy(zoomScale = next)
    }

    fun resetCanvasViewport() {
        _canvasState.value = _canvasState.value.copy(zoomScale = 1f, panOffset = Offset.Zero, panMode = false)
    }

    fun updateCanvasPan(offset: Offset) {
        _canvasState.value = _canvasState.value.copy(panOffset = offset)
    }

    fun setCanvasTitle(title: String) {
        _canvasState.value = _canvasState.value.copy(title = title)
    }

    fun setCanvasReferenceBitmap(bitmap: Bitmap?) {
        _canvasState.value = _canvasState.value.copy(referenceBitmap = bitmap)
    }

    fun setCanvasGuideOpacity(opacity: Float) {
        _canvasState.value = _canvasState.value.copy(guideOpacity = opacity.coerceIn(0f, 0.9f))
    }

    fun toggleCompareSideBySide() {
        _canvasState.value = _canvasState.value.copy(
            compareSideBySide = !_canvasState.value.compareSideBySide
        )
    }

    fun startFreshCanvas() {
        _canvasState.value = CanvasSessionState()
    }

    fun openTutorialInCanvas(
        tutorial: SketchTutorial,
        stepsUpToCurrent: List<TutorialStep>,
        referenceBitmap: Bitmap?
    ) {
        val title = if (language.value == AppLanguage.HINDI) tutorial.titleHi else tutorial.titleEn
        _canvasState.value = CanvasSessionState(
            title = title,
            linkedTutorialId = tutorial.id,
            linkedTutorialTitle = tutorial.titleEn,
            guideSteps = stepsUpToCurrent,
            referenceBitmap = referenceBitmap ?: ImageUtils.decodeBase64Bitmap(tutorial.previewImageBase64),
            guideOpacity = 0.28f
        )
    }

    fun loadSavedDrawingIntoCanvas(drawing: SavedDrawing) {
        val decodedStrokes = SketchJsonCodec.decodeCanvasStrokes(drawing.strokesJson)
        _canvasState.value = CanvasSessionState(
            editingDrawingId = drawing.id,
            title = drawing.title,
            linkedTutorialId = drawing.tutorialId,
            linkedTutorialTitle = drawing.tutorialTitle,
            strokes = decodedStrokes
        )
    }

    fun saveCurrentDrawingToCloud(markCompleted: Boolean) {
        val session = _canvasState.value
        if (session.strokes.isEmpty()) {
            _bannerFeedback.value = if (language.value == AppLanguage.HINDI) {
                "कृपया सेव करने से पहले कुछ बनाएं।"
            } else {
                "Please draw something before saving."
            }
            return
        }
        viewModelScope.launch {
            _canvasState.value = session.copy(isSaving = true)
            val strokesJson = SketchJsonCodec.encodeCanvasStrokes(session.strokes)
            val thumbBitmap = ImageUtils.renderStrokesToBitmap(session.strokes, 320, 320)
            val thumbBase64 = ImageUtils.bitmapToCompactBase64(thumbBitmap, 320, 72)
            val status = if (markCompleted) "completed" else "in_progress"
            val result = drawingsRepository.saveOrUpdateDrawing(
                existingDrawingId = session.editingDrawingId,
                title = session.title,
                tutorialId = session.linkedTutorialId,
                tutorialTitle = session.linkedTutorialTitle,
                status = status,
                strokesJson = strokesJson,
                thumbnailBase64 = thumbBase64,
                strokeCount = session.strokes.size.toLong()
            )
            result.onSuccess { newId ->
                if (session.editingDrawingId == null) {
                    userRepository.incrementUserStats(drawingsDelta = 1L, xpDelta = 25L)
                } else if (markCompleted) {
                    userRepository.incrementUserStats(xpDelta = 15L)
                }
                _canvasState.value = _canvasState.value.copy(
                    editingDrawingId = newId,
                    isSaving = false
                )
                _bannerFeedback.value = if (language.value == AppLanguage.HINDI) {
                    "चित्र सफलतापूर्वक सेव हो गया!"
                } else {
                    "Drawing saved to your account!"
                }
            }.onFailure { err ->
                _canvasState.value = _canvasState.value.copy(isSaving = false)
                _bannerFeedback.value = err.localizedMessage ?: "Failed to save drawing"
            }
        }
    }

    fun deleteSavedDrawing(drawingId: String) {
        viewModelScope.launch {
            drawingsRepository.deleteDrawing(drawingId).onSuccess {
                _bannerFeedback.value = if (language.value == AppLanguage.HINDI) {
                    "चित्र हटा दिया गया।"
                } else {
                    "Drawing deleted."
                }
            }.onFailure { err ->
                _bannerFeedback.value = err.localizedMessage ?: "Failed to delete drawing"
            }
        }
    }

    fun submitReport(targetType: String, targetId: String, reason: String) {
        viewModelScope.launch {
            catalogRepository.submitReport(targetType, targetId, reason).onSuccess {
                _bannerFeedback.value = if (language.value == AppLanguage.HINDI) {
                    "रिपोर्ट भेज दी गई है। धन्यवाद!"
                } else {
                    "Report submitted for review. Thank you!"
                }
            }.onFailure { err ->
                _bannerFeedback.value = err.localizedMessage ?: "Failed to submit report"
            }
        }
    }

    // --- ADMIN ACTIONS ---
    suspend fun generateStepsForAdmin(bitmap: Bitmap, difficulty: DifficultyLevel): Result<List<TutorialStep>> {
        return try {
            val tutorial = aiSketchRepository.generateProgressiveTutorialFromImage(bitmap, difficulty, null)
            Result.success(tutorial.stepsFor(difficulty))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun adminSaveTutorial(
        existingId: String?,
        titleEn: String,
        titleHi: String,
        category: String,
        difficulty: DifficultyLevel,
        published: Boolean,
        steps: List<TutorialStep>,
        previewBase64: String?
    ) {
        viewModelScope.launch {
            val stepsJson = SketchJsonCodec.encodeTutorialSteps(steps)
            catalogRepository.saveAdminTutorial(
                existingId = existingId,
                titleEn = titleEn,
                titleHi = titleHi,
                category = category,
                difficulty = difficulty.key,
                published = published,
                stepsJson = stepsJson,
                previewImageBase64 = previewBase64
            ).onSuccess {
                _bannerFeedback.value = "Tutorial saved & synced!"
            }.onFailure { err ->
                _bannerFeedback.value = err.localizedMessage ?: "Failed to save tutorial"
            }
        }
    }

    fun adminDeleteTutorial(tutorialId: String) {
        viewModelScope.launch {
            catalogRepository.deleteAdminTutorial(tutorialId).onSuccess {
                _bannerFeedback.value = "Tutorial deleted."
            }.onFailure { err ->
                _bannerFeedback.value = err.localizedMessage ?: "Delete failed"
            }
        }
    }

    fun adminSaveCategory(existingId: String?, nameEn: String, nameHi: String, sortOrder: Long) {
        viewModelScope.launch {
            catalogRepository.saveAdminCategory(existingId, nameEn, nameHi, active = true, sortOrder = sortOrder)
                .onSuccess { _bannerFeedback.value = "Category saved!" }
                .onFailure { _bannerFeedback.value = it.localizedMessage ?: "Category save failed" }
        }
    }

    fun adminDeleteCategory(categoryId: String) {
        viewModelScope.launch {
            catalogRepository.deleteAdminCategory(categoryId)
                .onSuccess { _bannerFeedback.value = "Category removed." }
                .onFailure { _bannerFeedback.value = it.localizedMessage ?: "Delete failed" }
        }
    }

    fun adminSetUserBlocked(targetUserId: String, blocked: Boolean) {
        viewModelScope.launch {
            userRepository.setUserBlocked(targetUserId, blocked)
                .onSuccess { _bannerFeedback.value = if (blocked) "User blocked." else "User unblocked." }
                .onFailure { _bannerFeedback.value = it.localizedMessage ?: "Action failed" }
        }
    }

    fun adminGrantAdminAccess(targetUid: String, targetEmail: String) {
        viewModelScope.launch {
            userRepository.grantAdminAccess(targetUid, targetEmail)
                .onSuccess { _bannerFeedback.value = "Admin privilege granted to $targetEmail" }
                .onFailure { _bannerFeedback.value = it.localizedMessage ?: "Failed to grant admin" }
        }
    }

    fun adminResolveReport(reportId: String, status: String, note: String) {
        viewModelScope.launch {
            catalogRepository.resolveReport(reportId, status, note)
                .onSuccess { _bannerFeedback.value = "Report updated ($status)." }
                .onFailure { _bannerFeedback.value = it.localizedMessage ?: "Update failed" }
        }
    }

    fun adminSaveAppSettings(announcementEn: String, announcementHi: String, defaultDifficulty: DifficultyLevel) {
        viewModelScope.launch {
            catalogRepository.saveAppSettings(announcementEn, announcementHi, defaultDifficulty.key)
                .onSuccess { _bannerFeedback.value = "App settings published!" }
                .onFailure { _bannerFeedback.value = it.localizedMessage ?: "Settings update failed" }
        }
    }
}
