package com.example.ui.viewmodel

import com.example.data.model.DifficultyLevel
import com.example.data.model.MockQuestion
import com.example.data.model.MockTestResult
import com.example.data.model.NcertSubject
import com.example.data.model.QuestionType
import com.example.data.model.TestCategory
import com.example.data.model.WebSourceLink

sealed interface ResourceState<out T> {
    data object Loading : ResourceState<Nothing>
    data class Success<T>(val data: T) : ResourceState<T>
    data class Error(val message: String) : ResourceState<Nothing>
}

enum class StudyTab(
    val title: String,
    val shortTitle: String
) {
    HOME("Home", "Home"),
    CLASSES("My Classes", "Classes"),
    AI_TEACHER("AI Teacher", "AI Tutor"),
    VIDEO_LESSONS("Video Lessons", "Videos"),
    MOCK_TESTS("Mock Tests", "Tests"),
    DOUBT_SOLVER("Doubt Solver", "Doubts"),
    STUDY_PLANNER("Study Planner", "Planner"),
    PROGRESS("My Progress", "Progress"),
    PROFILE_SETTINGS("Profile & Settings", "Profile")
}

enum class TeacherAvatarMood(val badgeText: String) {
    IDLE("Ready to Teach"),
    LISTENING("Listening to You..."),
    THINKING("Preparing Explanation..."),
    SPEAKING("Explaining Live"),
    ENCOURAGING("Great Effort!")
}

data class TeacherChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false,
    val sources: List<WebSourceLink> = emptyList()
)

sealed interface LiveCurriculumUpdateState {
    data object Idle : LiveCurriculumUpdateState
    data object Loading : LiveCurriculumUpdateState
    data class Success(
        val summary: String,
        val sources: List<WebSourceLink>,
        val updatedAtLabel: String
    ) : LiveCurriculumUpdateState
    data class Error(val message: String) : LiveCurriculumUpdateState
}

data class MockTestConfig(
    val classLevel: Int = 10,
    val subject: NcertSubject = NcertSubject.MATHEMATICS,
    val category: TestCategory = TestCategory.CHAPTER_WISE,
    val chapterId: String = "",
    val chapterTitle: String = "Real Numbers",
    val difficulty: DifficultyLevel = DifficultyLevel.MEDIUM,
    val selectedTypes: List<QuestionType> = listOf(
        QuestionType.MCQ,
        QuestionType.ASSERTION_REASON,
        QuestionType.SHORT_ANSWER,
        QuestionType.NUMERICAL
    ),
    val questionCount: Int = 6
)

sealed interface MockTestUiState {
    data object Setup : MockTestUiState
    data class Generating(val title: String) : MockTestUiState
    data class InProgress(
        val config: MockTestConfig,
        val questions: List<MockQuestion>,
        val currentIndex: Int = 0,
        val answers: Map<String, String> = emptyMap(),
        val elapsedSeconds: Int = 0
    ) : MockTestUiState
    data object Evaluating : MockTestUiState
    data class Completed(val result: MockTestResult) : MockTestUiState
    data class Error(val message: String) : MockTestUiState
}
