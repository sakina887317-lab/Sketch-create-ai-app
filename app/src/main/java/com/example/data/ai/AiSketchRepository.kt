package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.core.AppLanguage
import com.example.data.model.DifficultyLevel
import com.example.data.model.SketchPoint
import com.example.data.model.SketchStroke
import com.example.data.model.SketchTutorial
import com.example.data.model.TutorialStep
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiSketchRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class AiSketchRepository {

    private val pointSchema = Schema.obj(
        properties = mapOf(
            "x" to Schema.integer(description = "Normalized X coordinate from 0 to 1000"),
            "y" to Schema.integer(description = "Normalized Y coordinate from 0 to 1000")
        )
    )

    private val strokeSchema = Schema.obj(
        properties = mapOf(
            "points" to Schema.array(
                items = pointSchema,
                description = "Ordered polyline coordinates (2 to 18 points) tracing this contour in 0..1000 canvas space"
            ),
            "closed" to Schema.boolean(description = "True if the shape closes back to the first point"),
            "dashed" to Schema.boolean(description = "True only for light construction/axis guide lines"),
            "strokeWidth" to Schema.integer(description = "Line thickness between 2 and 7")
        )
    )

    private val stepSchema = Schema.obj(
        properties = mapOf(
            "stepNumber" to Schema.integer(description = "1-based sequential step number"),
            "titleHi" to Schema.string(description = "Short step title in simple Hindi"),
            "titleEn" to Schema.string(description = "Short step title in English"),
            "instructionHi" to Schema.string(description = "Clear step-by-step drawing instruction in simple Hindi"),
            "instructionEn" to Schema.string(description = "Clear step-by-step drawing instruction in English"),
            "tipHi" to Schema.string(description = "Helpful drawing tip in simple Hindi"),
            "tipEn" to Schema.string(description = "Helpful drawing tip in English"),
            "strokes" to Schema.array(
                items = strokeSchema,
                description = "ONLY the NEW strokes added in this step (previous steps are shown automatically in light grey)"
            )
        )
    )

    private val tutorialSchema = Schema.obj(
        properties = mapOf(
            "subjectTitleHi" to Schema.string(description = "Identified subject title in Hindi"),
            "subjectTitleEn" to Schema.string(description = "Identified subject title in English"),
            "category" to Schema.string(description = "Best matching category such as Portrait, Cricket, Football, Anime, Animal, Nature, or Object"),
            "summaryHi" to Schema.string(description = "Brief 1-sentence Hindi analysis of shapes and proportions detected in the photo"),
            "summaryEn" to Schema.string(description = "Brief 1-sentence English analysis of shapes and proportions detected in the photo"),
            "steps" to Schema.array(
                items = stepSchema,
                description = "Progressive drawing steps from basic outline to main shapes, features, shading, and final details"
            )
        )
    )

    private fun tutorialGenerationConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = tutorialSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun coachGenerationConfig(level: ThinkingLevel) = generationConfig {
        maxOutputTokens = 2048
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryTutorialModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = tutorialGenerationConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackTutorialModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = tutorialGenerationConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val primaryCoachModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = coachGenerationConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackCoachModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = coachGenerationConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun generateProgressiveTutorialFromImage(
        bitmap: Bitmap,
        difficulty: DifficultyLevel,
        previewBase64: String?
    ): SketchTutorial {
        val targetSteps = when (difficulty) {
            DifficultyLevel.BEGINNER -> 5
            DifficultyLevel.INTERMEDIATE -> 7
            DifficultyLevel.ADVANCED -> 9
        }

        val promptText = """
            You are an expert M7 Sketch art teacher. Analyze the uploaded image carefully—identify the exact subject (person/face, anime/cartoon character, animal, object, or landscape), its spatial proportions, silhouette, and key landmarks in normalized [0..1000] canvas coordinates (x=0 left to 1000 right, y=0 top to 1000 bottom).

            Generate a genuine, progressive $targetSteps-step drawing tutorial for ${difficulty.key} level.
            CRITICAL RULES FOR PROGRESSIVE STEPS:
            1. Do NOT repeat the full drawing in every step. Each step must contain ONLY the NEW strokes added in that step!
            2. Step 1: Basic outline & dashed construction guidelines (head oval/circle, center vertical & horizontal proportion axes, or main bounding shape) with dashed=true for helper axes.
            3. Step 2: Main structural shapes & outer silhouette (jawline/body/petals/roof).
            4. Middle Steps: Progressive details based on the image (eyes/brows/nose/lips/ears, hair/hat/collar, or petals/limbs/wheels).
            5. Late Steps: Fine contours, textures, and directional shading/hatching lines.
            6. Coordinates must accurately trace the subject's actual position and silhouette in the provided image so the progressive blue lines build a recognizable sketch of THIS specific photo!
            7. Write clear, encouraging, beginner-friendly Hindi instructions (titleHi, instructionHi, tipHi) AND English instructions (titleEn, instructionEn, tipEn).
        """.trimIndent()

        val multimodalPrompt = content {
            image(bitmap)
            text(promptText)
        }

        val jsonString = runWithFallback(primaryTutorialModel, fallbackTutorialModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(multimodalPrompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI returned an empty response. Please try again.")
        }

        val root = JSONObject(jsonString)
        val titleHi = root.optString("subjectTitleHi", "AI स्केच ट्यूटोरियल").ifBlank { "AI स्केच ट्यूटोरियल" }
        val titleEn = root.optString("subjectTitleEn", "AI Sketch Tutorial").ifBlank { "AI Sketch Tutorial" }
        val category = root.optString("category", "AI Custom").ifBlank { "AI Custom" }
        val summaryHi = root.optString("summaryHi", "")
        val summaryEn = root.optString("summaryEn", "")

        val stepsArray = root.optJSONArray("steps")
            ?: throw IllegalStateException("AI response missing drawing steps.")

        val parsedSteps = (0 until stepsArray.length()).map { idx ->
            val stepObj = stepsArray.getJSONObject(idx)
            val strokesArr = stepObj.optJSONArray("strokes")
            val strokes = if (strokesArr != null) {
                (0 until strokesArr.length()).mapNotNull { sIdx ->
                    val sObj = strokesArr.getJSONObject(sIdx)
                    val ptsArr = sObj.optJSONArray("points") ?: return@mapNotNull null
                    val pts = (0 until ptsArr.length()).map { pIdx ->
                        val pObj = ptsArr.getJSONObject(pIdx)
                        SketchPoint(
                            x = pObj.optDouble("x", 500.0).toFloat().coerceIn(20f, 980f),
                            y = pObj.optDouble("y", 500.0).toFloat().coerceIn(20f, 980f)
                        )
                    }
                    if (pts.size < 2) return@mapNotNull null
                    SketchStroke(
                        points = pts,
                        closed = sObj.optBoolean("closed", false),
                        dashed = sObj.optBoolean("dashed", false),
                        strokeWidth = sObj.optDouble("strokeWidth", 4.0).toFloat().coerceIn(2f, 8f)
                    )
                }
            } else {
                emptyList()
            }

            TutorialStep(
                stepNumber = stepObj.optInt("stepNumber", idx + 1),
                titleHi = stepObj.optString("titleHi", "चरण ${idx + 1}"),
                titleEn = stepObj.optString("titleEn", "Step ${idx + 1}"),
                instructionHi = stepObj.optString("instructionHi", ""),
                instructionEn = stepObj.optString("instructionEn", ""),
                tipHi = stepObj.optString("tipHi", ""),
                tipEn = stepObj.optString("tipEn", ""),
                strokes = strokes
            )
        }.filter { it.titleHi.isNotBlank() || it.titleEn.isNotBlank() }

        if (parsedSteps.isEmpty()) {
            throw IllegalStateException("Could not parse drawing steps from AI response.")
        }

        val id = "ai_${System.currentTimeMillis()}"
        return SketchTutorial(
            id = id,
            titleEn = titleEn,
            titleHi = titleHi,
            category = category,
            difficulty = difficulty,
            accentHex = 0xFF1565C0,
            stepsBeginner = if (difficulty == DifficultyLevel.BEGINNER) parsedSteps else parsedSteps.take(5),
            stepsIntermediate = if (difficulty == DifficultyLevel.INTERMEDIATE) parsedSteps else parsedSteps.take(7),
            stepsAdvanced = parsedSteps,
            previewImageBase64 = previewBase64,
            summaryHi = summaryHi,
            summaryEn = summaryEn,
            fromAdmin = false,
            published = false
        )
    }

    fun askDrawingTutorStream(
        question: String,
        tutorialTitle: String,
        stepContext: String,
        language: AppLanguage
    ): Flow<String> = flow {
        val langInstruction = if (language == AppLanguage.HINDI) {
            "Reply in simple, encouraging Hindi (Devanagari script) with practical beginner-friendly drawing tips."
        } else {
            "Reply in clear, encouraging English with practical beginner-friendly drawing tips."
        }
        val prompt = """
            You are M7 Sketch's friendly drawing mentor.
            Current sketch tutorial: $tutorialTitle
            Current step context: $stepContext
            User question: $question
            $langInstruction
            Keep your answer concise (3-5 sentences) and actionable.
        """.trimIndent()

        val result = runWithFallback(primaryCoachModel, fallbackCoachModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    sb.append(delta)
                }
            }
            sb.toString()
        }
        emit(result)
    }
}
