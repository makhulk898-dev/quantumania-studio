package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.cancellation.CancellationException

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class ProjectRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before accessing projects.")

    suspend fun syncUserProfile(
        user: FirebaseUser,
        preferredPlatform: TargetPlatform = TargetPlatform.CROSS_PLATFORM,
    ): Result<Unit> {
        val docRef = db.collection("users").document(user.uid)
        return try {
            val snap = docRef.get().await()
            val safeName = (user.displayName ?: user.email?.substringBefore("@") ?: "Creator")
                .trim()
                .ifBlank { "Creator" }
                .take(80)
            val safeEmail = (user.email ?: "unknown@user.app").trim().take(160)
            val photoUrl = user.photoUrl?.toString()?.take(500)

            if (!snap.exists()) {
                val createPayload = mutableMapOf<String, Any>(
                    "userId" to user.uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "projectCount" to 0L,
                    "preferredPlatform" to preferredPlatform.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "lastSeenAt" to FieldValue.serverTimestamp(),
                )
                if (!photoUrl.isNullOrBlank()) createPayload["photoUrl"] = photoUrl
                docRef.set(createPayload).await()
            } else {
                val updatePayload = mutableMapOf<String, Any>(
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "preferredPlatform" to preferredPlatform.name,
                    "lastSeenAt" to FieldValue.serverTimestamp(),
                )
                if (!photoUrl.isNullOrBlank()) updatePayload["photoUrl"] = photoUrl
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateUserProjectCount(userId: String, count: Long): Result<Unit> {
        val docRef = db.collection("users").document(userId)
        return try {
            val uid = requireUserId()
            if (uid != userId) return Result.success(Unit)
            docRef.update(
                mapOf(
                    "projectCount" to count.coerceIn(0L, 5000L),
                    "lastSeenAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeAllUsersForBoss(): Flow<List<UserProfile>> = flow {
        val path = "users"
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snapshot ->
                    snapshot.documents
                        .mapNotNull(UserProfile::fromDocument)
                        .sortedByDescending { it.lastSeenAt?.seconds ?: it.createdAt?.seconds ?: 0L }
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

    fun observeProjects(userId: String): Flow<List<QuantumProject>> = flow {
        val path = "users/$userId/projects"
        emitAll(
            db.collection("users").document(userId).collection("projects")
                .snapshots()
                .map { snapshot ->
                    snapshot.documents
                        .mapNotNull(QuantumProject::fromDocument)
                        .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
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

    suspend fun getProjectsForUserAsBoss(targetUserId: String): Result<List<QuantumProject>> {
        val path = "users/$targetUserId/projects"
        return try {
            val snap = db.collection("users").document(targetUserId).collection("projects").get().await()
            val list = snap.documents
                .mapNotNull(QuantumProject::fromDocument)
                .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun createProject(project: QuantumProject): Result<QuantumProject> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/projects"
        return try {
            val uid = requireUserId()
            val sanitizedName = project.name.trim().ifBlank { "Untitled" }.take(60)
            val docRef = db.collection("users").document(uid).collection("projects").document()
            docPath = docRef.path
            val payload = project.copy(name = sanitizedName).toCreateMap(uid)
            docRef.set(payload).await()
            Result.success(
                project.copy(
                    id = docRef.id,
                    userId = uid,
                    name = sanitizedName,
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProject(project: QuantumProject): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/projects/${project.id}"
        return try {
            val uid = requireUserId()
            require(project.id.isNotBlank()) { "Project ID is required for update." }
            if (project.userId.isNotBlank()) {
                check(project.userId == uid) { "Account changed; refusing cross-user write." }
            }
            val docRef = db.collection("users").document(uid).collection("projects").document(project.id)
            docPath = docRef.path
            docRef.update(project.toUpdateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun duplicateProject(project: QuantumProject): Result<QuantumProject> {
        val copyName = "${project.name.take(52)} Copy"
        return createProject(
            project.copy(
                id = "",
                name = copyName,
                createdAt = null,
                updatedAt = null,
            )
        )
    }

    suspend fun deleteProject(projectId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/projects/$projectId"
        return try {
            val uid = requireUserId()
            require(projectId.isNotBlank()) { "Project ID is required for delete." }
            val docRef = db.collection("users").document(uid).collection("projects").document(projectId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
