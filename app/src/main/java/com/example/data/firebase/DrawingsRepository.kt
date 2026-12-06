package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.SavedDrawing
import com.example.data.model.TutorialProgress
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class DrawingsRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing drawings.")

    fun observeDrawings(userId: String): Flow<List<SavedDrawing>> = flow {
        val path = "users/$userId/drawings"
        emitAll(
            db.collection("users").document(userId).collection("drawings")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SavedDrawing::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveOrUpdateDrawing(
        existingDrawingId: String?,
        title: String,
        tutorialId: String?,
        tutorialTitle: String?,
        status: String,
        strokesJson: String,
        thumbnailBase64: String?,
        strokeCount: Long
    ): Result<String> {
        val safeTitle = title.trim().ifBlank { "My Sketch" }.take(120)
        val safeStatus = if (status == "completed") "completed" else "in_progress"
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("User must be signed in."))
        val colRef = db.collection("users").document(uid).collection("drawings")
        val docRef = if (!existingDrawingId.isNullOrBlank()) {
            colRef.document(existingDrawingId)
        } else {
            colRef.document()
        }
        val path = docRef.path
        return try {
            requireUserId()
            require(strokesJson.length <= 600_000) { "Drawing is too large to sync." }
            val safeThumb = thumbnailBase64?.takeIf { it.isNotBlank() && it.length <= 200_000 }

            if (!existingDrawingId.isNullOrBlank()) {
                val updates = mutableMapOf<String, Any>(
                    "title" to safeTitle,
                    "status" to safeStatus,
                    "strokesJson" to strokesJson,
                    "strokeCount" to strokeCount.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!tutorialId.isNullOrBlank()) updates["tutorialId"] = tutorialId.take(128)
                if (!tutorialTitle.isNullOrBlank()) updates["tutorialTitle"] = tutorialTitle.take(120)
                if (safeThumb != null) updates["thumbnailBase64"] = safeThumb
                docRef.update(updates).await()
            } else {
                val payload = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "title" to safeTitle,
                    "tutorialId" to tutorialId?.takeIf { it.isNotBlank() }?.take(128),
                    "tutorialTitle" to tutorialTitle?.takeIf { it.isNotBlank() }?.take(120),
                    "status" to safeStatus,
                    "strokesJson" to strokesJson,
                    "thumbnailBase64" to safeThumb,
                    "strokeCount" to strokeCount.coerceAtLeast(0L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                docRef.set(payload).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDrawing(drawingId: String): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("User must be signed in."))
        val path = "users/$uid/drawings/$drawingId"
        return try {
            require(drawingId.isNotBlank()) { "Drawing ID cannot be blank" }
            db.collection("users").document(uid).collection("drawings").document(drawingId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeProgress(userId: String): Flow<List<TutorialProgress>> = flow {
        val path = "users/$userId/progress"
        emitAll(
            db.collection("users").document(userId).collection("progress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TutorialProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun upsertProgress(
        tutorialId: String,
        tutorialTitle: String,
        category: String,
        difficulty: String,
        currentStep: Int,
        totalSteps: Int,
        completed: Boolean
    ): Result<Boolean> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("User must be signed in."))
        val safeDocId = tutorialId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
            .ifBlank { "tut_progress" }
        val path = "users/$uid/progress/$safeDocId"
        return try {
            val docRef = db.collection("users").document(uid).collection("progress").document(safeDocId)
            val existingSnap = docRef.get().await()
            val safeTotal = totalSteps.coerceIn(1, 50).toLong()
            val safeStep = currentStep.coerceIn(1, 50).toLong()
            val safeDiff = when (difficulty.lowercase()) {
                "intermediate" -> "intermediate"
                "advanced" -> "advanced"
                else -> "beginner"
            }
            val wasAlreadyCompleted = existingSnap.getBoolean("completed") == true
            val finalCompleted = wasAlreadyCompleted || completed

            if (existingSnap.exists()) {
                docRef.update(
                    mapOf(
                        "tutorialTitle" to tutorialTitle.take(120).ifBlank { "Sketch Tutorial" },
                        "category" to category.take(60).ifBlank { "General" },
                        "difficulty" to safeDiff,
                        "currentStep" to safeStep,
                        "totalSteps" to safeTotal,
                        "completed" to finalCompleted,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "tutorialId" to safeDocId,
                        "tutorialTitle" to tutorialTitle.take(120).ifBlank { "Sketch Tutorial" },
                        "category" to category.take(60).ifBlank { "General" },
                        "difficulty" to safeDiff,
                        "currentStep" to safeStep,
                        "totalSteps" to safeTotal,
                        "completed" to finalCompleted,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            val newlyCompleted = !wasAlreadyCompleted && completed
            Result.success(newlyCompleted)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
