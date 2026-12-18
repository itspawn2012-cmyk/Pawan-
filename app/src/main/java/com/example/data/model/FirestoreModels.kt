package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class StudentProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Student",
    val classLevel: Int = 10,
    val dailyGoalMinutes: Int = 60,
    val totalStudyMinutes: Int = 0,
    val streakDays: Int = 1,
    val lastStudyDate: String = "",
    val preferredLanguage: String = "Hinglish",
    val completedChapterIds: List<String> = emptyList(),
    val weakTopics: List<String> = emptyList(),
    val strongTopics: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val chapterId: String = "",
    val subject: String = "",
    val title: String = "",
    val content: String = "",
    val noteType: String = "NOTE", // NOTE, BOOKMARK, AI_SUMMARY
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TestAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val testTitle: String = "",
    val category: String = "Chapter-wise",
    val classLevel: Int = 10,
    val subject: String = "",
    val chapterId: String = "",
    val totalMarks: Int = 0,
    val obtainedMarks: Int = 0,
    val percentage: Double = 0.0,
    val correctCount: Int = 0,
    val incorrectCount: Int = 0,
    val weakTopics: List<String> = emptyList(),
    val suggestedChapters: List<String> = emptyList(),
    val summaryText: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyPlanItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subject: String = "",
    val chapterId: String = "",
    val scheduledDate: String = "",
    val scheduledTime: String = "",
    val durationMinutes: Int = 30,
    val taskType: String = "STUDY", // STUDY, REVISION, TEST, PRACTICE
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DoubtEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val questionText: String = "",
    val subject: String = "",
    val classLevel: Int = 10,
    val solutionText: String = "",
    val hasImage: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminSyllabusChapter(
    @DocumentId val id: String = "",
    val classLevel: Int = 10,
    val subject: String = "",
    val subDiscipline: String = "",
    val chapterNumber: Int = 1,
    val title: String = "",
    val introduction: String = "",
    val topicsSummary: String = "",
    val importantFormulas: List<String> = emptyList(),
    val importantDefinitions: List<String> = emptyList(),
    val revisionNotes: String = "",
    val latestNcert: Boolean = true,
    val updatedByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
