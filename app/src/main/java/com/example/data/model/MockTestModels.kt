package com.example.data.model

enum class TestCategory(val label: String, val description: String) {
    CHAPTER_WISE("Chapter-wise", "Focused mastery test on a single NCERT chapter"),
    SUBJECT_WISE("Subject-wise", "Comprehensive test across key subject units"),
    FULL_SYLLABUS("Full Syllabus", "Complete Class 9/10 board pattern test"),
    NCERT_BASED("NCERT-based", "Direct textbook concepts, examples & exercises"),
    CBSE_SAMPLE("CBSE Sample Paper", "Latest CBSE marking scheme & competency mix"),
    PYQ("Previous Year (PYQ)", "Frequently asked CBSE board exam questions")
}

enum class QuestionType(val label: String) {
    MCQ("MCQ"),
    TRUE_FALSE("True / False"),
    FILL_BLANK("Fill in the Blanks"),
    SHORT_ANSWER("Short Answer"),
    LONG_ANSWER("Long Answer"),
    NUMERICAL("Numerical"),
    CASE_BASED("Case-Based"),
    ASSERTION_REASON("Assertion & Reason")
}

enum class DifficultyLevel(val label: String) {
    EASY("Foundation"),
    MEDIUM("Standard CBSE"),
    BOARD_HARD("Board Challenger")
}

data class MockQuestion(
    val id: String,
    val questionType: QuestionType,
    val prompt: String,
    val options: List<String> = emptyList(),
    val correctAnswer: String,
    val explanation: String,
    val topicTag: String,
    val marks: Int
)

data class QuestionEvaluation(
    val question: MockQuestion,
    val studentAnswer: String,
    val isCorrect: Boolean,
    val marksAwarded: Int,
    val feedback: String
)

data class MockTestResult(
    val testTitle: String,
    val category: TestCategory,
    val classLevel: Int,
    val subject: NcertSubject,
    val chapterId: String,
    val totalMarks: Int,
    val obtainedMarks: Int,
    val percentage: Double,
    val correctCount: Int,
    val incorrectCount: Int,
    val evaluations: List<QuestionEvaluation>,
    val weakTopics: List<String>,
    val suggestedChapters: List<String>,
    val overallFeedback: String
)
