package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.LocalAppSettings
import com.example.core.PreferencesStore
import com.example.data.curriculum.NcertCurriculumRepository
import com.example.data.model.AdminSyllabusChapter
import com.example.data.model.DoubtEntry
import com.example.data.model.MockTestResult
import com.example.data.model.NcertChapter
import com.example.data.model.StudentProfile
import com.example.data.model.StudyNote
import com.example.data.model.StudyPlanItem
import com.example.data.model.TestAttempt
import com.example.data.model.VideoLesson
import com.example.data.repository.StudyFirestoreRepository
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StudyMainViewModel(
    private val repository: StudyFirestoreRepository,
    private val preferencesStore: PreferencesStore,
    val userId: String,
    private val defaultDisplayName: String
) : ViewModel() {

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isProfileReady = MutableStateFlow(false)
    val isProfileReady: StateFlow<Boolean> = _isProfileReady.asStateFlow()

    val localSettings: StateFlow<LocalAppSettings> = preferencesStore.settingsFlow
        .catch { e ->
            if (e is CancellationException) throw e
            emit(LocalAppSettings())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), LocalAppSettings())

    val profileState: StateFlow<ResourceState<StudentProfile>> = repository.observeProfile(userId)
        .map<StudentProfile?, ResourceState<StudentProfile>> { profile ->
            if (profile != null) {
                ResourceState.Success(profile)
            } else {
                ResourceState.Loading
            }
        }
        .catch { e ->
            if (e is CancellationException) throw e
            emit(ResourceState.Error(e.localizedMessage ?: "Failed to load student profile"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ResourceState.Loading)

    val activeProfile: StateFlow<StudentProfile> = profileState
        .map { state ->
            when (state) {
                is ResourceState.Success -> state.data
                else -> StudentProfile(
                    id = userId,
                    userId = userId,
                    displayName = defaultDisplayName.ifBlank { "Student" },
                    classLevel = 10
                )
            }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            StudentProfile(id = userId, userId = userId, displayName = defaultDisplayName.ifBlank { "Student" })
        )

    val notesState: StateFlow<ResourceState<List<StudyNote>>> = repository.observeNotes(userId)
        .map<List<StudyNote>, ResourceState<List<StudyNote>>> { ResourceState.Success(it) }
        .catch { e ->
            if (e is CancellationException) throw e
            emit(ResourceState.Error(e.localizedMessage ?: "Could not load notes"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ResourceState.Loading)

    val testAttemptsState: StateFlow<ResourceState<List<TestAttempt>>> = repository.observeTestAttempts(userId)
        .map<List<TestAttempt>, ResourceState<List<TestAttempt>>> { ResourceState.Success(it) }
        .catch { e ->
            if (e is CancellationException) throw e
            emit(ResourceState.Error(e.localizedMessage ?: "Could not load test history"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ResourceState.Loading)

    val studyPlansState: StateFlow<ResourceState<List<StudyPlanItem>>> = repository.observeStudyPlans(userId)
        .map<List<StudyPlanItem>, ResourceState<List<StudyPlanItem>>> { ResourceState.Success(it) }
        .catch { e ->
            if (e is CancellationException) throw e
            emit(ResourceState.Error(e.localizedMessage ?: "Could not load study planner"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ResourceState.Loading)

    val doubtsState: StateFlow<ResourceState<List<DoubtEntry>>> = repository.observeDoubts(userId)
        .map<List<DoubtEntry>, ResourceState<List<DoubtEntry>>> { ResourceState.Success(it) }
        .catch { e ->
            if (e is CancellationException) throw e
            emit(ResourceState.Error(e.localizedMessage ?: "Could not load doubt history"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ResourceState.Loading)

    val adminChaptersState: StateFlow<ResourceState<List<AdminSyllabusChapter>>> =
        repository.observeAdminSyllabusChapters(userId)
            .map<List<AdminSyllabusChapter>, ResourceState<List<AdminSyllabusChapter>>> { ResourceState.Success(it) }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(ResourceState.Error(e.localizedMessage ?: "Could not load syllabus updates"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ResourceState.Loading)

    val mergedChapters: StateFlow<List<NcertChapter>> = combine(
        activeProfile,
        adminChaptersState
    ) { profile, adminRes ->
        val adminList = (adminRes as? ResourceState.Success)?.data ?: emptyList()
        NcertCurriculumRepository.getMergedChapters(profile.classLevel, adminList)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        NcertCurriculumRepository.getMergedChapters(10, emptyList())
    )

    val videoLessons: StateFlow<List<VideoLesson>> = activeProfile
        .map { NcertCurriculumRepository.getVideoLessons(it.classLevel) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            NcertCurriculumRepository.getVideoLessons(10)
        )

    init {
        ensureProfile()
    }

    fun ensureProfile() {
        viewModelScope.launch {
            val res = repository.ensureProfileExists(userId, defaultDisplayName)
            if (res.isSuccess) {
                _isProfileReady.value = true
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Could not sync student profile"
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun switchClassLevel(classLevel: Int) {
        viewModelScope.launch {
            val res = repository.updateProfilePreferences(userId, classLevel = classLevel)
            if (res.isFailure) {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Unable to switch class"
            } else {
                _statusMessage.value = "Switched to CBSE Class $classLevel NCERT curriculum"
            }
        }
    }

    fun updateProfilePreferences(
        displayName: String? = null,
        classLevel: Int? = null,
        dailyGoalMinutes: Int? = null,
        preferredLanguage: String? = null
    ) {
        viewModelScope.launch {
            val res = repository.updateProfilePreferences(
                userId = userId,
                displayName = displayName,
                classLevel = classLevel,
                dailyGoalMinutes = dailyGoalMinutes,
                preferredLanguage = preferredLanguage
            )
            _statusMessage.value = if (res.isSuccess) {
                "Preferences saved"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to save preferences"
            }
        }
    }

    fun toggleChapterCompleted(chapterId: String) {
        val current = activeProfile.value
        viewModelScope.launch {
            val res = repository.toggleChapterCompleted(
                userId = userId,
                chapterId = chapterId,
                currentCompleted = current.completedChapterIds
            )
            if (res.isSuccess && chapterId !in current.completedChapterIds) {
                repository.recordStudyActivity(
                    userId = userId,
                    addMinutes = 15,
                    currentTotalMinutes = current.totalStudyMinutes,
                    currentStreak = current.streakDays,
                    lastStudyDate = current.lastStudyDate
                )
            } else if (res.isFailure) {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Unable to update progress"
            }
        }
    }

    fun recordStudyMinutes(minutes: Int) {
        val current = activeProfile.value
        viewModelScope.launch {
            repository.recordStudyActivity(
                userId = userId,
                addMinutes = minutes,
                currentTotalMinutes = current.totalStudyMinutes,
                currentStreak = current.streakDays,
                lastStudyDate = current.lastStudyDate
            )
        }
    }

    fun bookmarkChapter(chapter: NcertChapter) {
        val notes = (notesState.value as? ResourceState.Success)?.data ?: emptyList()
        val existing = notes.firstOrNull { it.chapterId == chapter.id && it.noteType == "BOOKMARK" }
        viewModelScope.launch {
            if (existing != null) {
                repository.deleteNote(userId, existing.id)
                _statusMessage.value = "Removed bookmark for ${chapter.title}"
            } else {
                val res = repository.addNote(
                    userId = userId,
                    chapterId = chapter.id,
                    subject = chapter.subject.displayName,
                    title = "Bookmarked: ${chapter.title}",
                    content = chapter.revisionNotes,
                    noteType = "BOOKMARK"
                )
                _statusMessage.value = if (res.isSuccess) {
                    "Bookmarked ${chapter.title}"
                } else {
                    res.exceptionOrNull()?.localizedMessage ?: "Could not bookmark chapter"
                }
            }
        }
    }

    fun saveStudyNote(
        chapterId: String,
        subject: String,
        title: String,
        content: String,
        noteType: String = "NOTE"
    ) {
        viewModelScope.launch {
            val res = repository.addNote(
                userId = userId,
                chapterId = chapterId,
                subject = subject,
                title = title,
                content = content,
                noteType = noteType
            )
            _statusMessage.value = if (res.isSuccess) {
                "Saved to your Study Notes"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Could not save note"
            }
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            val res = repository.deleteNote(userId, noteId)
            if (res.isFailure) {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to delete note"
            }
        }
    }

    fun addStudyPlanItem(item: StudyPlanItem) {
        viewModelScope.launch {
            val res = repository.addStudyPlanItem(userId, item)
            _statusMessage.value = if (res.isSuccess) {
                "Added to Study Planner"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to add task"
            }
        }
    }

    fun saveGeneratedStudyPlan(items: List<StudyPlanItem>) {
        viewModelScope.launch {
            var successCount = 0
            items.forEach { item ->
                if (repository.addStudyPlanItem(userId, item).isSuccess) {
                    successCount++
                }
            }
            _statusMessage.value = if (successCount > 0) {
                "Added $successCount AI study tasks to your schedule"
            } else {
                "Could not save generated study plan"
            }
        }
    }

    fun toggleStudyPlanCompleted(planId: String, completed: Boolean) {
        val current = activeProfile.value
        viewModelScope.launch {
            val res = repository.toggleStudyPlanCompleted(userId, planId, completed)
            if (res.isSuccess && completed) {
                repository.recordStudyActivity(
                    userId = userId,
                    addMinutes = 20,
                    currentTotalMinutes = current.totalStudyMinutes,
                    currentStreak = current.streakDays,
                    lastStudyDate = current.lastStudyDate
                )
            } else if (res.isFailure) {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to update task"
            }
        }
    }

    fun deleteStudyPlanItem(planId: String) {
        viewModelScope.launch {
            val res = repository.deleteStudyPlanItem(userId, planId)
            if (res.isFailure) {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to delete task"
            }
        }
    }

    fun saveTestAttemptAndInsights(result: MockTestResult) {
        val profile = activeProfile.value
        viewModelScope.launch {
            val attempt = TestAttempt(
                userId = userId,
                testTitle = result.testTitle,
                category = result.category.label,
                classLevel = result.classLevel,
                subject = result.subject.displayName,
                chapterId = result.chapterId,
                totalMarks = result.totalMarks,
                obtainedMarks = result.obtainedMarks,
                percentage = result.percentage,
                correctCount = result.correctCount,
                incorrectCount = result.incorrectCount,
                weakTopics = result.weakTopics,
                suggestedChapters = result.suggestedChapters,
                summaryText = result.overallFeedback
            )
            val res = repository.saveTestAttempt(userId, attempt)
            if (res.isSuccess) {
                val mastered = result.evaluations
                    .filter { it.isCorrect }
                    .map { it.question.topicTag }
                    .distinct()
                val updatedWeak = (profile.weakTopics + result.weakTopics)
                    .filterNot { it in mastered }
                    .distinct()
                    .take(25)
                val updatedStrong = (profile.strongTopics + mastered)
                    .filterNot { it in result.weakTopics }
                    .distinct()
                    .take(25)
                repository.updateTopicInsights(userId, updatedWeak, updatedStrong)
                repository.recordStudyActivity(
                    userId = userId,
                    addMinutes = 15,
                    currentTotalMinutes = profile.totalStudyMinutes,
                    currentStreak = profile.streakDays,
                    lastStudyDate = profile.lastStudyDate
                )
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to save test attempt"
            }
        }
    }

    fun saveDoubtEntry(
        questionText: String,
        subject: String,
        classLevel: Int,
        solutionText: String,
        hasImage: Boolean
    ) {
        val profile = activeProfile.value
        viewModelScope.launch {
            val res = repository.saveDoubt(
                userId = userId,
                questionText = questionText,
                subject = subject,
                classLevel = classLevel,
                solutionText = solutionText,
                hasImage = hasImage
            )
            if (res.isSuccess) {
                repository.recordStudyActivity(
                    userId = userId,
                    addMinutes = 5,
                    currentTotalMinutes = profile.totalStudyMinutes,
                    currentStreak = profile.streakDays,
                    lastStudyDate = profile.lastStudyDate
                )
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Could not save doubt"
            }
        }
    }

    fun upsertAdminChapter(chapter: AdminSyllabusChapter) {
        viewModelScope.launch {
            val res = repository.upsertAdminSyllabusChapter(chapter)
            _statusMessage.value = if (res.isSuccess) {
                "Syllabus chapter published"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Admin permissions required to update syllabus"
            }
        }
    }

    fun deleteAdminChapter(chapterId: String) {
        viewModelScope.launch {
            val res = repository.deleteAdminSyllabusChapter(chapterId)
            _statusMessage.value = if (res.isSuccess) {
                "Syllabus chapter removed"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Admin permissions required to delete syllabus"
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesStore.setThemeMode(mode) }
    }

    fun setVoiceSpeed(speed: Float) {
        viewModelScope.launch { preferencesStore.setVoiceSpeed(speed) }
    }

    fun setVoiceMuted(muted: Boolean) {
        viewModelScope.launch { preferencesStore.setVoiceMuted(muted) }
    }

    fun setLastChapterId(chapterId: String) {
        viewModelScope.launch { preferencesStore.setLastChapterId(chapterId) }
    }
}
