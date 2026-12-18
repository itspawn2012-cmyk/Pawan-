package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.data.model.AdminSyllabusChapter
import com.example.data.model.DoubtEntry
import com.example.data.model.StudentProfile
import com.example.data.model.StudyNote
import com.example.data.model.StudyPlanItem
import com.example.data.model.TestAttempt
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StudyFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun todayIso(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun <T> Flow<T>.wrapFirestoreErrors(
        operationType: OperationType,
        path: String,
        uid: String
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    // --- STUDENT PROFILE ---

    fun observeProfile(userId: String): Flow<StudentProfile?> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank." }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(StudentProfile::class.java, ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .wrapFirestoreErrors(OperationType.GET, path, userId)
        )
    }

    suspend fun ensureProfileExists(userId: String, defaultName: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user profile creation." }
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = defaultName.trim().ifBlank { "Student" }.take(80)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "classLevel" to 10,
                    "dailyGoalMinutes" to 60,
                    "totalStudyMinutes" to 0,
                    "streakDays" to 1,
                    "lastStudyDate" to todayIso(),
                    "preferredLanguage" to "Hinglish",
                    "completedChapterIds" to emptyList<String>(),
                    "weakTopics" to emptyList<String>(),
                    "strongTopics" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfilePreferences(
        userId: String,
        displayName: String? = null,
        classLevel: Int? = null,
        dailyGoalMinutes: Int? = null,
        preferredLanguage: String? = null
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            displayName?.trim()?.takeIf { it.isNotEmpty() }?.let {
                updates["displayName"] = it.take(80)
            }
            classLevel?.let {
                require(it == 9 || it == 10) { "Class must be 9 or 10" }
                updates["classLevel"] = it
            }
            dailyGoalMinutes?.let {
                updates["dailyGoalMinutes"] = it.coerceIn(10, 480)
            }
            preferredLanguage?.let {
                require(it in listOf("English", "Hindi", "Hinglish"))
                updates["preferredLanguage"] = it
            }
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleChapterCompleted(
        userId: String,
        chapterId: String,
        currentCompleted: List<String>
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val updated = if (chapterId in currentCompleted) {
                currentCompleted - chapterId
            } else {
                (currentCompleted + chapterId).distinct().take(150)
            }
            db.collection("users").document(uid).update(
                mapOf(
                    "completedChapterIds" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordStudyActivity(
        userId: String,
        addMinutes: Int,
        currentTotalMinutes: Int,
        currentStreak: Int,
        lastStudyDate: String
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val today = todayIso()
            val newStreak = when {
                lastStudyDate == today -> currentStreak.coerceAtLeast(1)
                lastStudyDate.isBlank() -> 1
                else -> currentStreak + 1
            }
            db.collection("users").document(uid).update(
                mapOf(
                    "totalStudyMinutes" to (currentTotalMinutes + addMinutes.coerceAtLeast(1)).coerceAtMost(1_000_000),
                    "streakDays" to newStreak.coerceAtMost(10_000),
                    "lastStudyDate" to today,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTopicInsights(
        userId: String,
        weakTopics: List<String>,
        strongTopics: List<String>
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(uid).update(
                mapOf(
                    "weakTopics" to weakTopics.map { it.take(80) }.distinct().take(60),
                    "strongTopics" to strongTopics.map { it.take(80) }.distinct().take(60),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- SAVED NOTES & BOOKMARKS ---

    fun observeNotes(userId: String): Flow<List<StudyNote>> = flow {
        val path = "users/$userId/notes"
        emitAll(
            db.collection("users").document(userId).collection("notes")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(StudyNote::class.java, ServerTimestampBehavior.ESTIMATE) }
                .wrapFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    suspend fun addNote(
        userId: String,
        chapterId: String,
        subject: String,
        title: String,
        content: String,
        noteType: String
    ): Result<Unit> {
        val path = "users/$userId/notes"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val validType = if (noteType in listOf("NOTE", "BOOKMARK", "AI_SUMMARY")) noteType else "NOTE"
            val docRef = db.collection("users").document(uid).collection("notes").document()
            val payload = mapOf(
                "userId" to uid,
                "chapterId" to chapterId.ifBlank { "general" }.take(120),
                "subject" to subject.ifBlank { "General" }.take(60),
                "title" to title.trim().ifBlank { "Study Note" }.take(160),
                "content" to content.trim().ifBlank { "Bookmarked chapter" }.take(12000),
                "noteType" to validType,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteNote(userId: String, noteId: String): Result<Unit> {
        val path = "users/$userId/notes/$noteId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(noteId.isNotBlank())
            db.collection("users").document(uid).collection("notes").document(noteId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- MOCK TEST ATTEMPTS ---

    fun observeTestAttempts(userId: String): Flow<List<TestAttempt>> = flow {
        val path = "users/$userId/test_attempts"
        emitAll(
            db.collection("users").document(userId).collection("test_attempts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(TestAttempt::class.java, ServerTimestampBehavior.ESTIMATE) }
                .wrapFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    suspend fun saveTestAttempt(userId: String, attempt: TestAttempt): Result<Unit> {
        val path = "users/$userId/test_attempts"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("users").document(uid).collection("test_attempts").document()
            val total = attempt.totalMarks.coerceIn(1, 500)
            val obtained = attempt.obtainedMarks.coerceIn(0, total)
            val pct = attempt.percentage.coerceIn(0.0, 100.0)
            val payload = mapOf(
                "userId" to uid,
                "testTitle" to attempt.testTitle.trim().ifBlank { "NCERT Mock Test" }.take(180),
                "category" to attempt.category.trim().ifBlank { "Chapter-wise" }.take(60),
                "classLevel" to if (attempt.classLevel == 9) 9 else 10,
                "subject" to attempt.subject.trim().ifBlank { "Mathematics" }.take(60),
                "chapterId" to attempt.chapterId.take(120),
                "totalMarks" to total,
                "obtainedMarks" to obtained,
                "percentage" to pct,
                "correctCount" to attempt.correctCount.coerceIn(0, 500),
                "incorrectCount" to attempt.incorrectCount.coerceIn(0, 500),
                "weakTopics" to attempt.weakTopics.map { it.take(80) }.take(30),
                "suggestedChapters" to attempt.suggestedChapters.map { it.take(100) }.take(30),
                "summaryText" to attempt.summaryText.take(15000),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- STUDY PLANNER ---

    fun observeStudyPlans(userId: String): Flow<List<StudyPlanItem>> = flow {
        val path = "users/$userId/study_plans"
        emitAll(
            db.collection("users").document(userId).collection("study_plans")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(StudyPlanItem::class.java, ServerTimestampBehavior.ESTIMATE) }
                .wrapFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    suspend fun addStudyPlanItem(userId: String, item: StudyPlanItem): Result<Unit> {
        val path = "users/$userId/study_plans"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val validType = if (item.taskType in listOf("STUDY", "REVISION", "TEST", "PRACTICE")) item.taskType else "STUDY"
            val docRef = db.collection("users").document(uid).collection("study_plans").document()
            val payload = mapOf(
                "userId" to uid,
                "title" to item.title.trim().ifBlank { "Study Session" }.take(180),
                "subject" to item.subject.trim().ifBlank { "General" }.take(60),
                "chapterId" to item.chapterId.take(120),
                "scheduledDate" to item.scheduledDate.ifBlank { todayIso() }.take(30),
                "scheduledTime" to item.scheduledTime.ifBlank { "05:00 PM" }.take(30),
                "durationMinutes" to item.durationMinutes.coerceIn(5, 360),
                "taskType" to validType,
                "completed" to item.completed,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleStudyPlanCompleted(userId: String, planId: String, completed: Boolean): Result<Unit> {
        val path = "users/$userId/study_plans/$planId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(planId.isNotBlank())
            db.collection("users").document(uid).collection("study_plans").document(planId)
                .update(
                    mapOf(
                        "completed" to completed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStudyPlanItem(userId: String, planId: String): Result<Unit> {
        val path = "users/$userId/study_plans/$planId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(planId.isNotBlank())
            db.collection("users").document(uid).collection("study_plans").document(planId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- DOUBT SOLVER HISTORY ---

    fun observeDoubts(userId: String): Flow<List<DoubtEntry>> = flow {
        val path = "users/$userId/doubts"
        emitAll(
            db.collection("users").document(userId).collection("doubts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(DoubtEntry::class.java, ServerTimestampBehavior.ESTIMATE) }
                .wrapFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    suspend fun saveDoubt(
        userId: String,
        questionText: String,
        subject: String,
        classLevel: Int,
        solutionText: String,
        hasImage: Boolean
    ): Result<Unit> {
        val path = "users/$userId/doubts"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("users").document(uid).collection("doubts").document()
            val payload = mapOf(
                "userId" to uid,
                "questionText" to questionText.trim().ifBlank { "Image question" }.take(4000),
                "subject" to subject.trim().ifBlank { "General" }.take(60),
                "classLevel" to if (classLevel == 9) 9 else 10,
                "solutionText" to solutionText.trim().ifBlank { "Solved" }.take(15000),
                "hasImage" to hasImage,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- ADMIN SYLLABUS CHAPTERS ---

    fun observeAdminSyllabusChapters(userId: String): Flow<List<AdminSyllabusChapter>> = flow {
        val path = "syllabus_chapters"
        emitAll(
            db.collection("syllabus_chapters")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AdminSyllabusChapter::class.java, ServerTimestampBehavior.ESTIMATE)
                }
                .wrapFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    suspend fun upsertAdminSyllabusChapter(chapter: AdminSyllabusChapter): Result<Unit> {
        val docId = chapter.id.ifBlank {
            "admin_c${chapter.classLevel}_${chapter.subject.lowercase().replace(Regex("[^a-z0-9]"), "_")}_ch${chapter.chapterNumber}"
        }.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        val path = "syllabus_chapters/$docId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("syllabus_chapters").document(docId)
            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                docRef.update(
                    mapOf(
                        "classLevel" to if (chapter.classLevel == 9) 9 else 10,
                        "subject" to chapter.subject.trim().ifBlank { "Science" }.take(60),
                        "subDiscipline" to chapter.subDiscipline.trim().take(60),
                        "chapterNumber" to chapter.chapterNumber.coerceIn(1, 50),
                        "title" to chapter.title.trim().ifBlank { "NCERT Chapter" }.take(200),
                        "introduction" to chapter.introduction.trim().ifBlank { "Updated NCERT chapter." }.take(5000),
                        "topicsSummary" to chapter.topicsSummary.trim().take(12000),
                        "importantFormulas" to chapter.importantFormulas.map { it.take(200) }.take(50),
                        "importantDefinitions" to chapter.importantDefinitions.map { it.take(250) }.take(50),
                        "revisionNotes" to chapter.revisionNotes.trim().take(10000),
                        "latestNcert" to chapter.latestNcert,
                        "updatedByUid" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "classLevel" to if (chapter.classLevel == 9) 9 else 10,
                        "subject" to chapter.subject.trim().ifBlank { "Science" }.take(60),
                        "subDiscipline" to chapter.subDiscipline.trim().take(60),
                        "chapterNumber" to chapter.chapterNumber.coerceIn(1, 50),
                        "title" to chapter.title.trim().ifBlank { "NCERT Chapter" }.take(200),
                        "introduction" to chapter.introduction.trim().ifBlank { "Updated NCERT chapter." }.take(5000),
                        "topicsSummary" to chapter.topicsSummary.trim().take(12000),
                        "importantFormulas" to chapter.importantFormulas.map { it.take(200) }.take(50),
                        "importantDefinitions" to chapter.importantDefinitions.map { it.take(250) }.take(50),
                        "revisionNotes" to chapter.revisionNotes.trim().take(10000),
                        "latestNcert" to chapter.latestNcert,
                        "updatedByUid" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAdminSyllabusChapter(chapterId: String): Result<Unit> {
        val path = "syllabus_chapters/$chapterId"
        return try {
            requireUserId()
            require(chapterId.isNotBlank())
            db.collection("syllabus_chapters").document(chapterId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
