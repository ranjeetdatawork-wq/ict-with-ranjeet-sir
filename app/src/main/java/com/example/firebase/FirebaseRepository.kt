package com.example.firebase

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.ADMIN_EMAIL
import com.example.data.Enrolment
import com.example.data.EnrolmentStatus
import com.example.data.Notice
import com.google.firebase.FirebaseApp
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private const val REPO_TAG = "FirebaseRepository"
private const val NOT_CONFIGURED_MSG =
    "Firebase is not configured in this APK build (missing google-services.json). Please use AI Studio or add GOOGLE_SERVICES_JSON in GitHub Secrets."

class FirebaseRepository(
    private val db: FirebaseFirestore?,
    private val auth: FirebaseAuth? = safeFirebaseAuth()
) {
    private fun requireDb(): FirebaseFirestore =
        db ?: throw IllegalStateException(NOT_CONFIGURED_MSG)

    private fun requireVerifiedAdminUid(): String {
        val firebaseAuth = auth ?: throw IllegalStateException(NOT_CONFIGURED_MSG)
        val user = firebaseAuth.currentUser
            ?: throw IllegalStateException("Please sign in with Google as $ADMIN_EMAIL.")
        check(user.isVerifiedAdmin()) {
            "Access denied. Only verified $ADMIN_EMAIL is authorized."
        }
        return user.uid
    }

    // Public read — students do NOT need to log in to read notices
    fun observeNotices(): Flow<List<Notice>> {
        val firestore = db ?: return flowOf(emptyList())
        return firestore.collection(COLLECTION_NOTICES)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(Notice::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(
                        compareByDescending<Notice> { it.pinned }
                            .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                    )
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                handleFirestoreError(fsError ?: error, OperationType.LIST, COLLECTION_NOTICES)
                throw error
            }
    }

    // Public write — students do NOT need to log in, MUST provide parent consent & valid schema
    suspend fun submitEnrolment(
        studentName: String,
        mobile: String,
        classLevel: String,
        parentName: String,
        parentConsent: Boolean,
        note: String
    ): Result<String> {
        val cleanStudent = studentName.trim()
        val cleanMobile = mobile.trim()
        val cleanParent = parentName.trim()
        val cleanNote = note.trim()

        val firestore = try {
            requireDb()
        } catch (e: IllegalStateException) {
            return Result.failure(e)
        }
        val docRef = firestore.collection(COLLECTION_ENROLMENTS).document()
        return try {
            require(cleanStudent.length in 2..100) { "Enter student name (2 to 100 characters)." }
            require(MOBILE_REGEX.matches(cleanMobile)) { "Enter a valid 10 digit mobile number." }
            require(classLevel in VALID_CLASSES) { "Select a valid class or skill course." }
            require(cleanParent.length in 2..100) { "Enter parent or guardian name (2 to 100 characters)." }
            require(parentConsent) { "Parent or guardian consent is required to submit enrolment." }
            require(cleanNote.length <= 400) { "Note must be 400 characters or fewer." }

            val payload = buildMap<String, Any> {
                put("studentName", cleanStudent)
                put("mobile", cleanMobile)
                put("classLevel", classLevel)
                put("parentName", cleanParent)
                put("parentConsent", true)
                if (cleanNote.isNotEmpty()) put("note", cleanNote)
                put("status", EnrolmentStatus.NEW.value)
                put("createdAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    // Admin ONLY — only verified techguruwrs@gmail.com can list enrolments
    fun observeEnrolments(): Flow<List<Enrolment>> {
        val firestore = db ?: return flowOf(emptyList())
        val adminUid = try {
            requireVerifiedAdminUid()
        } catch (_: Exception) {
            return flowOf(emptyList())
        }
        return firestore.collection(COLLECTION_ENROLMENTS)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(Enrolment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                if (auth?.currentUser?.uid == adminUid) {
                    handleFirestoreError(fsError ?: error, OperationType.LIST, COLLECTION_ENROLMENTS)
                }
                throw error
            }
    }

    suspend fun postNotice(
        title: String,
        body: String,
        category: String,
        pinned: Boolean
    ): Result<Unit> {
        val cleanTitle = title.trim()
        val cleanBody = body.trim()
        val cleanCategory = category.trim()
        val firestore = try {
            requireDb()
        } catch (e: IllegalStateException) {
            return Result.failure(e)
        }
        val docRef = firestore.collection(COLLECTION_NOTICES).document()
        return try {
            requireVerifiedAdminUid()
            require(cleanTitle.length in 2..120) { "Notice title must be 2 to 120 characters." }
            require(cleanBody.length in 2..1000) { "Notice details must be 2 to 1000 characters." }
            require(cleanCategory.length <= 40) { "Category must be 40 characters or fewer." }

            val payload = buildMap<String, Any> {
                put("title", cleanTitle)
                put("body", cleanBody)
                if (cleanCategory.isNotEmpty()) put("category", cleanCategory)
                put("authorEmail", ADMIN_EMAIL)
                put("pinned", pinned)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleNoticePin(notice: Notice): Result<Unit> {
        val firestore = try {
            requireDb()
        } catch (e: IllegalStateException) {
            return Result.failure(e)
        }
        val docPath = "$COLLECTION_NOTICES/${notice.id}"
        return try {
            requireVerifiedAdminUid()
            require(notice.id.isNotBlank()) { "Notice ID cannot be blank." }
            firestore.collection(COLLECTION_NOTICES).document(notice.id)
                .update(
                    mapOf(
                        "pinned" to !notice.pinned,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteNotice(noticeId: String): Result<Unit> {
        val firestore = try {
            requireDb()
        } catch (e: IllegalStateException) {
            return Result.failure(e)
        }
        val docPath = "$COLLECTION_NOTICES/$noticeId"
        return try {
            requireVerifiedAdminUid()
            require(noticeId.isNotBlank()) { "Notice ID cannot be blank." }
            firestore.collection(COLLECTION_NOTICES).document(noticeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateEnrolmentStatus(
        enrolmentId: String,
        newStatus: EnrolmentStatus,
        note: String? = null
    ): Result<Unit> {
        val firestore = try {
            requireDb()
        } catch (e: IllegalStateException) {
            return Result.failure(e)
        }
        val docPath = "$COLLECTION_ENROLMENTS/$enrolmentId"
        return try {
            requireVerifiedAdminUid()
            require(enrolmentId.isNotBlank()) { "Enrolment ID cannot be blank." }
            val updates = buildMap<String, Any> {
                put("status", newStatus.value)
                if (note != null) {
                    val trimmed = note.trim()
                    require(trimmed.length <= 400) { "Note must be 400 characters or fewer." }
                    put("note", trimmed)
                }
            }
            firestore.collection(COLLECTION_ENROLMENTS).document(enrolmentId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteEnrolment(enrolmentId: String): Result<Unit> {
        val firestore = try {
            requireDb()
        } catch (e: IllegalStateException) {
            return Result.failure(e)
        }
        val docPath = "$COLLECTION_ENROLMENTS/$enrolmentId"
        return try {
            requireVerifiedAdminUid()
            require(enrolmentId.isNotBlank()) { "Enrolment ID cannot be blank." }
            firestore.collection(COLLECTION_ENROLMENTS).document(enrolmentId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    companion object {
        const val COLLECTION_NOTICES = "notices"
        const val COLLECTION_ENROLMENTS = "enrolments"
        private val MOBILE_REGEX = Regex("^[0-9]{10}$")
        val VALID_CLASSES = setOf("9", "10", "11", "12", "Skill")

        fun create(context: Context): FirebaseRepository {
            val appContext = context.applicationContext
            return try {
                if (FirebaseApp.getApps(appContext).isEmpty()) {
                    FirebaseApp.initializeApp(appContext)
                }
                if (FirebaseApp.getApps(appContext).isEmpty()) {
                    Log.w(REPO_TAG, "FirebaseApp not initialized; running in offline-safe mode.")
                    FirebaseRepository(db = null, auth = null)
                } else {
                    val dbId = appContext.getString(R.string.firestore_database_id)
                    FirebaseRepository(
                        db = FirebaseFirestore.getInstance(dbId),
                        auth = safeFirebaseAuth()
                    )
                }
            } catch (e: Exception) {
                Log.w(REPO_TAG, "Could not initialize Firestore; running in offline-safe mode.", e)
                FirebaseRepository(db = null, auth = null)
            }
        }
    }
}
