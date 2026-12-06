package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val preferredLanguage: String = "hi",
    val drawingsCount: Long = 0L,
    val tutorialsCompletedCount: Long = 0L,
    val totalXp: Long = 0L,
    val blocked: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedDrawing(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val tutorialId: String? = null,
    val tutorialTitle: String? = null,
    val status: String = "in_progress",
    val strokesJson: String = "[]",
    val thumbnailBase64: String? = null,
    val strokeCount: Long = 0L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TutorialProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val tutorialId: String = "",
    val tutorialTitle: String = "",
    val category: String = "",
    val difficulty: String = "beginner",
    val currentStep: Long = 1L,
    val totalSteps: Long = 1L,
    val completed: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminTutorialDoc(
    @DocumentId val id: String = "",
    val titleEn: String = "",
    val titleHi: String = "",
    val category: String = "",
    val difficulty: String = "beginner",
    val published: Boolean = true,
    val stepsJson: String = "[]",
    val previewImageBase64: String? = null,
    val createdBy: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toSketchTutorial(): SketchTutorial {
        val steps = SketchJsonCodec.decodeTutorialSteps(stepsJson)
        return SketchTutorial(
            id = id,
            titleEn = titleEn,
            titleHi = titleHi,
            category = category,
            difficulty = DifficultyLevel.fromKey(difficulty),
            accentHex = 0xFF1565C0,
            stepsBeginner = steps,
            stepsIntermediate = steps,
            stepsAdvanced = steps,
            previewImageBase64 = previewImageBase64,
            fromAdmin = true,
            published = published
        )
    }
}

@Keep
@IgnoreExtraProperties
data class CategoryItem(
    @DocumentId val id: String = "",
    val nameEn: String = "",
    val nameHi: String = "",
    val active: Boolean = true,
    val sortOrder: Long = 0L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ContentReport(
    @DocumentId val id: String = "",
    val reporterUid: String = "",
    val targetType: String = "tutorial",
    val targetId: String = "",
    val reason: String = "",
    val status: String = "open",
    val adminNote: String? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppSettings(
    @DocumentId val id: String = "",
    val announcementEn: String = "",
    val announcementHi: String = "",
    val defaultDifficulty: String = "beginner",
    val publicEnabled: Boolean = true,
    val updatedBy: String = "",
    val updatedAt: Timestamp? = null
)
