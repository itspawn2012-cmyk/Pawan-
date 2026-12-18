package com.example.data.model

enum class NcertSubject(val displayName: String, val shortLabel: String) {
    MATHEMATICS("Mathematics", "Maths"),
    SCIENCE("Science", "Science"),
    SOCIAL_SCIENCE("Social Science", "SST"),
    ENGLISH("English", "English"),
    HINDI("Hindi", "Hindi")
}

enum class SocialScienceDiscipline(val displayName: String) {
    NONE("General"),
    HISTORY("History"),
    GEOGRAPHY("Geography"),
    POLITICAL_SCIENCE("Political Science"),
    ECONOMICS("Economics")
}

data class NcertTopic(
    val title: String,
    val subtopics: List<String>,
    val explanation: String,
    val example: String
)

data class NcertExerciseQa(
    val question: String,
    val stepByStepSolution: String
)

data class NcertChapter(
    val id: String,
    val classLevel: Int,
    val subject: NcertSubject,
    val discipline: SocialScienceDiscipline = SocialScienceDiscipline.NONE,
    val chapterNumber: Int,
    val title: String,
    val introduction: String,
    val topics: List<NcertTopic>,
    val importantDefinitions: List<String>,
    val importantFormulas: List<String>,
    val solvedExamples: List<NcertExerciseQa>,
    val ncertSolutions: List<NcertExerciseQa>,
    val importantQuestions: List<String>,
    val revisionNotes: String,
    val practiceQuestions: List<String>,
    val isAdminUpdated: Boolean = false
)

enum class LessonVisualType {
    QUADRATIC_PARABOLA,
    TRIGONOMETRY_TRIANGLE,
    ATOMIC_STRUCTURE,
    CHEMICAL_REACTION,
    LIGHT_REFLECTION,
    CIRCUIT_OHM,
    COORDINATE_GEOMETRY,
    DEMOCRACY_TIMELINE
}

data class VideoLesson(
    val id: String,
    val chapterId: String,
    val classLevel: Int,
    val subject: NcertSubject,
    val title: String,
    val durationLabel: String,
    val visualType: LessonVisualType,
    val stepsEn: List<String>,
    val stepsHi: List<String>,
    val keyFormula: String
)

data class WebSourceLink(
    val title: String,
    val uri: String
)

