package com.example.ui.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.VoiceTeacherController
import com.example.data.model.AdminSyllabusChapter
import com.example.data.model.DifficultyLevel
import com.example.data.model.LessonVisualType
import com.example.data.model.MockTestResult
import com.example.data.model.NcertChapter
import com.example.data.model.NcertSubject
import com.example.data.model.QuestionType
import com.example.data.model.StudyPlanItem
import com.example.data.model.TestCategory
import com.example.data.model.VideoLesson
import com.example.data.repository.GeminiAiRepository
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class AiFeaturesViewModel(
    private val geminiRepo: GeminiAiRepository,
    val voiceController: VoiceTeacherController
) : ViewModel() {

    // --- 1. AI Personal Teacher + Avatar ---

    private val chatHistory = mutableListOf<Content>()
    private var teacherStreamJob: Job? = null
    private var testTimerJob: Job? = null

    private val _chatMessages = MutableStateFlow(
        listOf(
            TeacherChatMessage(
                id = "welcome_msg",
                isUser = false,
                text = "Namaste! I am Acharya AI, your personal Class 9 & 10 NCERT teacher. Ask me any Mathematics, Science, Social Science, English, or Hindi question by typing or tapping the mic!"
            )
        )
    )
    val chatMessages: StateFlow<List<TeacherChatMessage>> = _chatMessages.asStateFlow()

    private val _isTeacherStreaming = MutableStateFlow(false)
    val isTeacherStreaming: StateFlow<Boolean> = _isTeacherStreaming.asStateFlow()

    private val _teacherError = MutableStateFlow<String?>(null)
    val teacherError: StateFlow<String?> = _teacherError.asStateFlow()

    private val _activeChapterContext = MutableStateFlow<NcertChapter?>(null)
    val activeChapterContext: StateFlow<NcertChapter?> = _activeChapterContext.asStateFlow()

    private val _useWebSearch = MutableStateFlow(true)
    val useWebSearch: StateFlow<Boolean> = _useWebSearch.asStateFlow()

    fun setUseWebSearch(enabled: Boolean) {
        _useWebSearch.value = enabled
    }

    val avatarMood: StateFlow<TeacherAvatarMood> = combine(
        voiceController.isListening,
        _isTeacherStreaming,
        voiceController.isSpeaking
    ) { listening, thinking, speaking ->
        when {
            listening -> TeacherAvatarMood.LISTENING
            thinking -> TeacherAvatarMood.THINKING
            speaking -> TeacherAvatarMood.SPEAKING
            else -> TeacherAvatarMood.IDLE
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), TeacherAvatarMood.IDLE)

    fun setChapterContext(chapter: NcertChapter?) {
        _activeChapterContext.value = chapter
    }

    fun sendTeacherMessage(
        prompt: String,
        classLevel: Int,
        language: String,
        weakTopics: List<String>,
        speakReply: Boolean = true
    ) {
        val trimmed = prompt.trim()
        if (trimmed.isBlank()) return

        teacherStreamJob?.cancel()
        voiceController.stopSpeaking()
        _teacherError.value = null

        val userMsg = TeacherChatMessage(id = "u_${UUID.randomUUID()}", isUser = true, text = trimmed)
        val aiMsgId = "a_${UUID.randomUUID()}"
        val placeholderAi = TeacherChatMessage(id = aiMsgId, isUser = false, text = "", isStreaming = true)

        _chatMessages.value = _chatMessages.value + userMsg + placeholderAi
        _isTeacherStreaming.value = true

        val chapterContextStr = _activeChapterContext.value?.let {
            "Class ${it.classLevel} ${it.subject.displayName} - Chapter ${it.chapterNumber}: ${it.title}"
        }

        teacherStreamJob = viewModelScope.launch {
            var latestReply = ""
            try {
                geminiRepo.streamTeacherReply(
                    history = chatHistory.toList(),
                    userMessage = trimmed,
                    classLevel = classLevel,
                    language = language,
                    weakTopics = weakTopics,
                    activeChapterContext = chapterContextStr,
                    useWebSearch = _useWebSearch.value
                ).collect { chunk ->
                    latestReply = chunk.text
                    _chatMessages.value = _chatMessages.value.map { msg ->
                        if (msg.id == aiMsgId) {
                            msg.copy(text = chunk.text, isStreaming = true, sources = chunk.sources)
                        } else msg
                    }
                }
                _chatMessages.value = _chatMessages.value.map { msg ->
                    if (msg.id == aiMsgId) msg.copy(text = latestReply, isStreaming = false) else msg
                }
                chatHistory.add(content(role = "user") { text(trimmed) })
                chatHistory.add(content(role = "model") { text(latestReply) })
                if (chatHistory.size > 16) {
                    chatHistory.removeAt(0)
                    chatHistory.removeAt(0)
                }
                if (speakReply && latestReply.isNotBlank()) {
                    voiceController.speak(latestReply, language)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _teacherError.value = e.localizedMessage ?: "AI Teacher could not answer right now. Please try again."
                _chatMessages.value = _chatMessages.value.filterNot { it.id == aiMsgId && it.text.isBlank() }
                    .map { if (it.id == aiMsgId) it.copy(isStreaming = false) else it }
            } finally {
                _isTeacherStreaming.value = false
            }
        }
    }

    fun startVoiceQuestion(
        classLevel: Int,
        language: String,
        weakTopics: List<String>,
        onTranscriptCaptured: ((String) -> Unit)? = null
    ) {
        voiceController.startListening(language) { transcript ->
            if (onTranscriptCaptured != null) {
                onTranscriptCaptured(transcript)
            } else {
                sendTeacherMessage(
                    prompt = transcript,
                    classLevel = classLevel,
                    language = language,
                    weakTopics = weakTopics,
                    speakReply = true
                )
            }
        }
    }

    fun clearTeacherChat() {
        teacherStreamJob?.cancel()
        voiceController.stopSpeaking()
        chatHistory.clear()
        _teacherError.value = null
        _chatMessages.value = listOf(
            TeacherChatMessage(
                id = "welcome_reset",
                isUser = false,
                text = "Fresh session started! Which NCERT topic or math problem should we solve together?"
            )
        )
    }

    // --- 2. AI Mock Test Engine ---

    private val _mockTestState = MutableStateFlow<MockTestUiState>(MockTestUiState.Setup)
    val mockTestState: StateFlow<MockTestUiState> = _mockTestState.asStateFlow()

    fun generateAndStartTest(config: MockTestConfig) {
        testTimerJob?.cancel()
        _mockTestState.value = MockTestUiState.Generating("${config.subject.displayName} • ${config.category.label}")
        viewModelScope.launch {
            try {
                val questions = geminiRepo.generateMockTest(
                    classLevel = config.classLevel,
                    subject = config.subject,
                    category = config.category,
                    chapterTitle = config.chapterTitle,
                    difficulty = config.difficulty,
                    selectedTypes = config.selectedTypes,
                    questionCount = config.questionCount
                )
                if (questions.isEmpty()) {
                    _mockTestState.value = MockTestUiState.Error("No questions generated. Please retry.")
                    return@launch
                }
                _mockTestState.value = MockTestUiState.InProgress(
                    config = config,
                    questions = questions,
                    currentIndex = 0,
                    answers = emptyMap(),
                    elapsedSeconds = 0
                )
                startTestTimer()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _mockTestState.value = MockTestUiState.Error(
                    e.localizedMessage ?: "Failed to generate mock test. Check connection and try again."
                )
            }
        }
    }

    private fun startTestTimer() {
        testTimerJob?.cancel()
        testTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _mockTestState.value
                if (current is MockTestUiState.InProgress) {
                    _mockTestState.value = current.copy(elapsedSeconds = current.elapsedSeconds + 1)
                } else {
                    break
                }
            }
        }
    }

    fun selectOrTypeAnswer(questionId: String, answer: String) {
        val current = _mockTestState.value as? MockTestUiState.InProgress ?: return
        _mockTestState.value = current.copy(answers = current.answers + (questionId to answer))
    }

    fun navigateTestQuestion(index: Int) {
        val current = _mockTestState.value as? MockTestUiState.InProgress ?: return
        if (index in current.questions.indices) {
            _mockTestState.value = current.copy(currentIndex = index)
        }
    }

    fun submitAndGradeTest(onPersisted: (MockTestResult) -> Unit) {
        val current = _mockTestState.value as? MockTestUiState.InProgress ?: return
        testTimerJob?.cancel()
        _mockTestState.value = MockTestUiState.Evaluating
        viewModelScope.launch {
            try {
                val (evaluations, weakTopics, pair) = geminiRepo.evaluateTestAnswers(
                    questions = current.questions,
                    studentAnswers = current.answers,
                    classLevel = current.config.classLevel,
                    subject = current.config.subject,
                    chapterTitle = current.config.chapterTitle
                )
                val totalMarks = current.questions.sumOf { it.marks }.coerceAtLeast(1)
                val obtainedMarks = evaluations.sumOf { it.marksAwarded }.coerceIn(0, totalMarks)
                val percentage = (obtainedMarks.toDouble() / totalMarks.toDouble()) * 100.0
                val correctCount = evaluations.count { it.isCorrect }
                val incorrectCount = evaluations.size - correctCount

                val result = MockTestResult(
                    testTitle = "${current.config.subject.shortLabel}: ${current.config.chapterTitle} (${current.config.category.label})",
                    category = current.config.category,
                    classLevel = current.config.classLevel,
                    subject = current.config.subject,
                    chapterId = current.config.chapterId,
                    totalMarks = totalMarks,
                    obtainedMarks = obtainedMarks,
                    percentage = percentage,
                    correctCount = correctCount,
                    incorrectCount = incorrectCount,
                    evaluations = evaluations,
                    weakTopics = weakTopics,
                    suggestedChapters = pair.first,
                    overallFeedback = pair.second
                )
                _mockTestState.value = MockTestUiState.Completed(result)
                onPersisted(result)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _mockTestState.value = MockTestUiState.Error(
                    e.localizedMessage ?: "Failed to grade answers. Please try again."
                )
            }
        }
    }

    fun resetMockTest() {
        testTimerJob?.cancel()
        _mockTestState.value = MockTestUiState.Setup
    }

    // --- 3. AI Doubt Solver ---

    private val _doubtSolution = MutableStateFlow("")
    val doubtSolution: StateFlow<String> = _doubtSolution.asStateFlow()

    private val _isDoubtSolving = MutableStateFlow(false)
    val isDoubtSolving: StateFlow<Boolean> = _isDoubtSolving.asStateFlow()

    private val _doubtError = MutableStateFlow<String?>(null)
    val doubtError: StateFlow<String?> = _doubtError.asStateFlow()

    fun solveDoubt(
        questionText: String,
        bitmap: Bitmap?,
        classLevel: Int,
        subject: NcertSubject,
        language: String,
        speakResult: Boolean = true,
        onSolved: (questionSummary: String, solutionText: String, hasImage: Boolean) -> Unit
    ) {
        if (questionText.isBlank() && bitmap == null) {
            _doubtError.value = "Please type a question, speak into the mic, or attach a photo."
            return
        }
        _doubtError.value = null
        _doubtSolution.value = ""
        _isDoubtSolving.value = true

        viewModelScope.launch {
            var finalSol = ""
            try {
                geminiRepo.streamDoubtSolution(
                    questionText = questionText,
                    bitmap = bitmap,
                    classLevel = classLevel,
                    subject = subject.displayName,
                    language = language
                ).collect { accumulated ->
                    finalSol = accumulated
                    _doubtSolution.value = accumulated
                }
                if (finalSol.isNotBlank()) {
                    val summary = questionText.trim().ifBlank { "Photo Doubt (${subject.displayName})" }
                    onSolved(summary, finalSol, bitmap != null)
                    if (speakResult) {
                        voiceController.speak(finalSol, language)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _doubtError.value = e.localizedMessage ?: "Unable to solve this doubt right now."
            } finally {
                _isDoubtSolving.value = false
            }
        }
    }

    // --- 4. AI Smart Study Planner ---

    private val _isGeneratingPlan = MutableStateFlow(false)
    val isGeneratingPlan: StateFlow<Boolean> = _isGeneratingPlan.asStateFlow()

    private val _planError = MutableStateFlow<String?>(null)
    val planError: StateFlow<String?> = _planError.asStateFlow()

    fun generateSmartStudyPlan(
        classLevel: Int,
        dailyGoalMinutes: Int,
        weakTopics: List<String>,
        completedCount: Int,
        onPlanGenerated: (List<StudyPlanItem>) -> Unit
    ) {
        _planError.value = null
        _isGeneratingPlan.value = true
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        viewModelScope.launch {
            try {
                val items = geminiRepo.generateStudyPlan(
                    classLevel = classLevel,
                    dailyGoalMinutes = dailyGoalMinutes,
                    weakTopics = weakTopics,
                    completedCount = completedCount,
                    todayDate = today
                )
                onPlanGenerated(items)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _planError.value = e.localizedMessage ?: "Failed to create study schedule"
            } finally {
                _isGeneratingPlan.value = false
            }
        }
    }

    // --- 5. AI Video Lesson Storyboard ---

    private val _customVideoLesson = MutableStateFlow<VideoLesson?>(null)
    val customVideoLesson: StateFlow<VideoLesson?> = _customVideoLesson.asStateFlow()

    private val _isGeneratingVideo = MutableStateFlow(false)
    val isGeneratingVideo: StateFlow<Boolean> = _isGeneratingVideo.asStateFlow()

    private val _videoError = MutableStateFlow<String?>(null)
    val videoError: StateFlow<String?> = _videoError.asStateFlow()

    fun generateAiVideoLesson(
        classLevel: Int,
        subject: NcertSubject,
        topicTitle: String
    ) {
        val cleanTopic = topicTitle.trim()
        if (cleanTopic.isBlank()) {
            _videoError.value = "Enter a Class $classLevel NCERT topic name to animate."
            return
        }
        _videoError.value = null
        _isGeneratingVideo.value = true
        viewModelScope.launch {
            try {
                val board = geminiRepo.generateVideoStoryboard(classLevel, subject, cleanTopic)
                val visual = when (subject) {
                    NcertSubject.MATHEMATICS -> if ("trig" in cleanTopic.lowercase() || "triangle" in cleanTopic.lowercase()) {
                        LessonVisualType.TRIGONOMETRY_TRIANGLE
                    } else if ("coord" in cleanTopic.lowercase() || "line" in cleanTopic.lowercase()) {
                        LessonVisualType.COORDINATE_GEOMETRY
                    } else {
                        LessonVisualType.QUADRATIC_PARABOLA
                    }
                    NcertSubject.SCIENCE -> when {
                        "light" in cleanTopic.lowercase() || "mirror" in cleanTopic.lowercase() || "lens" in cleanTopic.lowercase() -> LessonVisualType.LIGHT_REFLECTION
                        "electric" in cleanTopic.lowercase() || "ohm" in cleanTopic.lowercase() || "circuit" in cleanTopic.lowercase() -> LessonVisualType.CIRCUIT_OHM
                        "atom" in cleanTopic.lowercase() || "carbon" in cleanTopic.lowercase() -> LessonVisualType.ATOMIC_STRUCTURE
                        else -> LessonVisualType.CHEMICAL_REACTION
                    }
                    else -> LessonVisualType.DEMOCRACY_TIMELINE
                }
                _customVideoLesson.value = VideoLesson(
                    id = "ai_vid_${UUID.randomUUID().toString().take(6)}",
                    chapterId = "",
                    classLevel = classLevel,
                    subject = subject,
                    title = board.title,
                    durationLabel = "AI Lesson",
                    visualType = visual,
                    stepsEn = board.stepsEnglish,
                    stepsHi = board.stepsHindi,
                    keyFormula = board.keyFormula
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _videoError.value = e.localizedMessage ?: "Failed to generate animated lesson"
            } finally {
                _isGeneratingVideo.value = false
            }
        }
    }

    // --- 6. Live Internet CBSE & NCERT Updates ---

    private val _liveUpdatesState = MutableStateFlow<LiveCurriculumUpdateState>(LiveCurriculumUpdateState.Idle)
    val liveUpdatesState: StateFlow<LiveCurriculumUpdateState> = _liveUpdatesState.asStateFlow()

    fun fetchLiveCurriculumUpdates(classLevel: Int, language: String) {
        _liveUpdatesState.value = LiveCurriculumUpdateState.Loading
        viewModelScope.launch {
            try {
                val (summary, sources) = geminiRepo.fetchLiveCurriculumUpdates(classLevel, language)
                val timeLabel = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date())
                _liveUpdatesState.value = LiveCurriculumUpdateState.Success(
                    summary = summary,
                    sources = sources,
                    updatedAtLabel = timeLabel
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _liveUpdatesState.value = LiveCurriculumUpdateState.Error(
                    e.localizedMessage ?: "Unable to connect to internet for live CBSE/NCERT updates."
                )
            }
        }
    }

    // --- 7. Admin Live Internet NCERT Chapter Auto-Updater ---

    private val _isFetchingChapterUpdate = MutableStateFlow(false)
    val isFetchingChapterUpdate: StateFlow<Boolean> = _isFetchingChapterUpdate.asStateFlow()

    private val _chapterFetchError = MutableStateFlow<String?>(null)
    val chapterFetchError: StateFlow<String?> = _chapterFetchError.asStateFlow()

    fun fetchChapterDraftFromInternet(
        classLevel: Int,
        subject: String,
        subDiscipline: String,
        chapterNumber: Int,
        topicHint: String,
        onDraftReady: (AdminSyllabusChapter) -> Unit
    ) {
        _chapterFetchError.value = null
        _isFetchingChapterUpdate.value = true
        viewModelScope.launch {
            try {
                val draft = geminiRepo.fetchUpdatedChapterFromWeb(
                    classLevel = classLevel,
                    subject = subject,
                    subDiscipline = subDiscipline,
                    chapterNumber = chapterNumber,
                    topicHint = topicHint
                )
                onDraftReady(draft)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _chapterFetchError.value = e.localizedMessage ?: "Failed to fetch latest chapter details from internet."
            } finally {
                _isFetchingChapterUpdate.value = false
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        teacherStreamJob?.cancel()
        testTimerJob?.cancel()
    }
}
