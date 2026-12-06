package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.AdminTutorialDoc
import com.example.data.model.AppSettings
import com.example.data.model.CategoryItem
import com.example.data.model.ContentReport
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

class CatalogRepository(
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
            ?: throw IllegalStateException("User must be signed in before accessing catalog.")

    // Matches firestore.rules: allow list requires published == true
    fun observePublishedTutorials(): Flow<List<AdminTutorialDoc>> = flow {
        val path = "tutorials"
        emitAll(
            db.collection("tutorials")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        AdminTutorialDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    // Admin only: observes all tutorials including drafts
    fun observeAllTutorialsForAdmin(): Flow<List<AdminTutorialDoc>> = flow {
        val path = "tutorials"
        emitAll(
            db.collection("tutorials")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        AdminTutorialDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveAdminTutorial(
        existingId: String?,
        titleEn: String,
        titleHi: String,
        category: String,
        difficulty: String,
        published: Boolean,
        stepsJson: String,
        previewImageBase64: String?
    ): Result<String> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Not authenticated"))
        val docRef = if (!existingId.isNullOrBlank()) {
            db.collection("tutorials").document(existingId)
        } else {
            db.collection("tutorials").document()
        }
        val path = docRef.path
        return try {
            requireUserId()
            val safeDiff = when (difficulty.lowercase()) {
                "intermediate" -> "intermediate"
                "advanced" -> "advanced"
                else -> "beginner"
            }
            val safeThumb = previewImageBase64?.takeIf { it.isNotBlank() && it.length <= 200_000 }
            if (!existingId.isNullOrBlank()) {
                val updates = mutableMapOf<String, Any>(
                    "titleEn" to titleEn.trim().take(120).ifBlank { "Untitled Tutorial" },
                    "titleHi" to titleHi.trim().take(120).ifBlank { titleEn.trim().take(120) },
                    "category" to category.trim().take(60).ifBlank { "General" },
                    "difficulty" to safeDiff,
                    "published" to published,
                    "stepsJson" to stepsJson.take(400_000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (safeThumb != null) updates["previewImageBase64"] = safeThumb
                docRef.update(updates).await()
            } else {
                val payload = mutableMapOf<String, Any?>(
                    "titleEn" to titleEn.trim().take(120).ifBlank { "Untitled Tutorial" },
                    "titleHi" to titleHi.trim().take(120).ifBlank { titleEn.trim().take(120) },
                    "category" to category.trim().take(60).ifBlank { "General" },
                    "difficulty" to safeDiff,
                    "published" to published,
                    "stepsJson" to stepsJson.take(400_000),
                    "previewImageBase64" to safeThumb,
                    "createdBy" to uid,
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

    suspend fun deleteAdminTutorial(tutorialId: String): Result<Unit> {
        val path = "tutorials/$tutorialId"
        return try {
            requireUserId()
            db.collection("tutorials").document(tutorialId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // Matches firestore.rules: allow list requires active == true
    fun observeActiveCategories(): Flow<List<CategoryItem>> = flow {
        val path = "categories"
        emitAll(
            db.collection("categories")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CategoryItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.sortOrder }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveAdminCategory(
        existingId: String?,
        nameEn: String,
        nameHi: String,
        active: Boolean,
        sortOrder: Long
    ): Result<String> {
        val docRef = if (!existingId.isNullOrBlank()) {
            db.collection("categories").document(existingId)
        } else {
            db.collection("categories").document()
        }
        val path = docRef.path
        return try {
            requireUserId()
            if (!existingId.isNullOrBlank()) {
                docRef.update(
                    mapOf(
                        "nameEn" to nameEn.trim().take(60),
                        "nameHi" to nameHi.trim().take(60),
                        "active" to active,
                        "sortOrder" to sortOrder.coerceIn(0L, 1000L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "nameEn" to nameEn.trim().take(60),
                        "nameHi" to nameHi.trim().take(60),
                        "active" to active,
                        "sortOrder" to sortOrder.coerceIn(0L, 1000L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAdminCategory(categoryId: String): Result<Unit> {
        val path = "categories/$categoryId"
        return try {
            requireUserId()
            db.collection("categories").document(categoryId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun submitReport(
        targetType: String,
        targetId: String,
        reason: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Not authenticated"))
        val docRef = db.collection("reports").document()
        val path = docRef.path
        return try {
            val safeReason = reason.trim().take(500)
            require(safeReason.length >= 3) { "Please describe the issue (at least 3 characters)." }
            val safeType = when (targetType) {
                "tutorial", "ai_output" -> targetType
                else -> "other"
            }
            docRef.set(
                mapOf(
                    "reporterUid" to uid,
                    "targetType" to safeType,
                    "targetId" to targetId.take(128).ifBlank { "general" },
                    "reason" to safeReason,
                    "status" to "open",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeReportsForAdmin(): Flow<List<ContentReport>> = flow {
        val path = "reports"
        emitAll(
            db.collection("reports")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ContentReport::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun resolveReport(
        reportId: String,
        status: String,
        adminNote: String
    ): Result<Unit> {
        val path = "reports/$reportId"
        return try {
            requireUserId()
            val safeStatus = when (status) {
                "resolved", "dismissed" -> status
                else -> "open"
            }
            val updates = mutableMapOf<String, Any>(
                "status" to safeStatus,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val trimmedNote = adminNote.trim().take(500)
            if (trimmedNote.isNotEmpty()) updates["adminNote"] = trimmedNote
            db.collection("reports").document(reportId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // Matches firestore.rules: allow list requires publicEnabled == true
    fun observePublicAppSettings(): Flow<AppSettings?> = flow {
        val path = "app_settings"
        emitAll(
            db.collection("app_settings")
                .whereEqualTo("publicEnabled", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        AppSettings::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).firstOrNull()
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveAppSettings(
        announcementEn: String,
        announcementHi: String,
        defaultDifficulty: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Not authenticated"))
        val docRef = db.collection("app_settings").document("global")
        val path = docRef.path
        return try {
            val safeDiff = when (defaultDifficulty.lowercase()) {
                "intermediate" -> "intermediate"
                "advanced" -> "advanced"
                else -> "beginner"
            }
            docRef.set(
                mapOf(
                    "announcementEn" to announcementEn.trim().take(250),
                    "announcementHi" to announcementHi.trim().take(250),
                    "defaultDifficulty" to safeDiff,
                    "publicEnabled" to true,
                    "updatedBy" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
