package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.LocalAppSettings
import com.example.core.NetworkMonitor
import com.example.core.PreferencesStore
import com.example.core.VoiceTeacherController
import com.example.core.authStateFlow
import com.example.core.configureAppCheck
import com.example.core.signOutUser
import com.example.data.model.DifficultyLevel
import com.example.data.model.NcertChapter
import com.example.data.model.QuestionType
import com.example.data.model.TestCategory
import com.example.data.repository.GeminiAiRepository
import com.example.data.repository.StudyFirestoreRepository
import com.example.ui.components.rememberVoicePermissionRequester
import com.example.ui.screens.AdminSyllabusScreen
import com.example.ui.screens.AiTeacherScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChapterDetailScreen
import com.example.ui.screens.ClassesScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DoubtSolverScreen
import com.example.ui.screens.MockTestsScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.StudyPlannerScreen
import com.example.ui.screens.VideoLessonsScreen
import com.example.ui.theme.StudyAiTheme
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.AiFeaturesViewModel
import com.example.ui.viewmodel.MockTestConfig
import com.example.ui.viewmodel.ResourceState
import com.example.ui.viewmodel.StudyMainViewModel
import com.example.ui.viewmodel.StudyTab
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Initialize App Check BEFORE Compose UI, ViewModels, or Firebase AI / Firestore calls
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            StudyAiRoot()
        }
    }
}

private fun StudyTab.icon(): ImageVector = when (this) {
    StudyTab.HOME -> Icons.Default.Home
    StudyTab.CLASSES -> Icons.AutoMirrored.Filled.MenuBook
    StudyTab.AI_TEACHER -> Icons.Default.RecordVoiceOver
    StudyTab.VIDEO_LESSONS -> Icons.Default.PlayCircle
    StudyTab.MOCK_TESTS -> Icons.Default.Quiz
    StudyTab.DOUBT_SOLVER -> Icons.Default.CameraAlt
    StudyTab.STUDY_PLANNER -> Icons.Default.CalendarMonth
    StudyTab.PROGRESS -> Icons.Default.Analytics
    StudyTab.PROFILE_SETTINGS -> Icons.Default.Person
}

@Composable
private fun StudyAiRoot() {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val preferencesStore = remember(appContext) { PreferencesStore(appContext) }
    val localSettings by preferencesStore.settingsFlow.collectAsStateWithLifecycle(initialValue = LocalAppSettings())
    val currentUser by remember { Firebase.auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    StudyAiTheme(themeMode = localSettings.themeMode) {
        val user = currentUser
        if (user == null) {
            AuthScreen(onAuthSuccess = {})
        } else {
            key(user.uid) {
                AuthenticatedStudyApp(
                    userId = user.uid,
                    userDisplayName = user.displayName ?: "Student",
                    userEmail = user.email,
                    photoUrl = user.photoUrl?.toString(),
                    preferencesStore = preferencesStore,
                    localSettings = localSettings
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedStudyApp(
    userId: String,
    userDisplayName: String,
    userEmail: String?,
    photoUrl: String?,
    preferencesStore: PreferencesStore,
    localSettings: LocalAppSettings
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val voiceController = remember(appContext) { VoiceTeacherController(appContext) }
    DisposableEffect(voiceController) {
        onDispose { voiceController.release() }
    }
    LaunchedEffect(localSettings.voiceSpeed, localSettings.voiceMuted) {
        voiceController.updateSettings(localSettings.voiceSpeed, localSettings.voiceMuted)
    }

    val firestoreRepo = remember(appContext) { StudyFirestoreRepository(appContext) }
    val geminiRepo = remember { GeminiAiRepository() }

    val mainViewModel: StudyMainViewModel = viewModel(
        key = "main_$userId",
        factory = viewModelFactory {
            initializer {
                StudyMainViewModel(
                    repository = firestoreRepo,
                    preferencesStore = preferencesStore,
                    userId = userId,
                    defaultDisplayName = userDisplayName
                )
            }
        }
    )

    val aiViewModel: AiFeaturesViewModel = viewModel(
        key = "ai_$userId",
        factory = viewModelFactory {
            initializer {
                AiFeaturesViewModel(
                    geminiRepo = geminiRepo,
                    voiceController = voiceController
                )
            }
        }
    )

    val profile by mainViewModel.activeProfile.collectAsStateWithLifecycle()
    val chapters by mainViewModel.mergedChapters.collectAsStateWithLifecycle()
    val videoLessons by mainViewModel.videoLessons.collectAsStateWithLifecycle()
    val notesState by mainViewModel.notesState.collectAsStateWithLifecycle()
    val attemptsState by mainViewModel.testAttemptsState.collectAsStateWithLifecycle()
    val plansState by mainViewModel.studyPlansState.collectAsStateWithLifecycle()
    val doubtsState by mainViewModel.doubtsState.collectAsStateWithLifecycle()
    val adminChaptersState by mainViewModel.adminChaptersState.collectAsStateWithLifecycle()
    val statusMessage by mainViewModel.statusMessage.collectAsStateWithLifecycle()

    val savedNotes = (notesState as? ResourceState.Success)?.data ?: emptyList()
    val testAttempts = (attemptsState as? ResourceState.Success)?.data ?: emptyList()
    val studyPlans = (plansState as? ResourceState.Success)?.data ?: emptyList()
    val pastDoubts = (doubtsState as? ResourceState.Success)?.data ?: emptyList()
    val adminChapters = (adminChaptersState as? ResourceState.Success)?.data ?: emptyList()
    val bookmarkedIds = remember(savedNotes) {
        savedNotes.filter { it.noteType == "BOOKMARK" }.map { it.chapterId }.toSet()
    }

    val chatMessages by aiViewModel.chatMessages.collectAsStateWithLifecycle()
    val isTeacherStreaming by aiViewModel.isTeacherStreaming.collectAsStateWithLifecycle()
    val teacherError by aiViewModel.teacherError.collectAsStateWithLifecycle()
    val activeChapterContext by aiViewModel.activeChapterContext.collectAsStateWithLifecycle()
    val avatarMood by aiViewModel.avatarMood.collectAsStateWithLifecycle()
    val mockTestState by aiViewModel.mockTestState.collectAsStateWithLifecycle()
    val doubtSolution by aiViewModel.doubtSolution.collectAsStateWithLifecycle()
    val isDoubtSolving by aiViewModel.isDoubtSolving.collectAsStateWithLifecycle()
    val doubtError by aiViewModel.doubtError.collectAsStateWithLifecycle()
    val isGeneratingPlan by aiViewModel.isGeneratingPlan.collectAsStateWithLifecycle()
    val planError by aiViewModel.planError.collectAsStateWithLifecycle()
    val customAiLesson by aiViewModel.customVideoLesson.collectAsStateWithLifecycle()
    val isGeneratingVideo by aiViewModel.isGeneratingVideo.collectAsStateWithLifecycle()
    val videoError by aiViewModel.videoError.collectAsStateWithLifecycle()
    val useWebSearch by aiViewModel.useWebSearch.collectAsStateWithLifecycle()
    val liveUpdatesState by aiViewModel.liveUpdatesState.collectAsStateWithLifecycle()
    val isFetchingChapterUpdate by aiViewModel.isFetchingChapterUpdate.collectAsStateWithLifecycle()
    val chapterFetchError by aiViewModel.chapterFetchError.collectAsStateWithLifecycle()

    val isOnline by remember(appContext) { NetworkMonitor.observeOnlineState(appContext) }
        .collectAsStateWithLifecycle(initialValue = NetworkMonitor.isCurrentlyOnline(appContext))

    val isSpeaking by voiceController.isSpeaking.collectAsStateWithLifecycle()
    val isListening by voiceController.isListening.collectAsStateWithLifecycle()
    val partialTranscript by voiceController.partialTranscript.collectAsStateWithLifecycle()
    val voiceError by voiceController.voiceStatusError.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(StudyTab.HOME) }
    var openedChapter by remember { mutableStateOf<NcertChapter?>(null) }
    var showAdminScreen by remember { mutableStateOf(false) }
    var showMoreSheet by remember { mutableStateOf(false) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            mainViewModel.clearStatusMessage()
        }
    }

    val chapterMicRequester = rememberVoicePermissionRequester(
        onPermissionGranted = {
            aiViewModel.startVoiceQuestion(
                classLevel = profile.classLevel,
                language = profile.preferredLanguage,
                weakTopics = profile.weakTopics
            ) { spoken ->
                openedChapter = null
                currentTab = StudyTab.AI_TEACHER
                aiViewModel.sendTeacherMessage(
                    prompt = spoken,
                    classLevel = profile.classLevel,
                    language = profile.preferredLanguage,
                    weakTopics = profile.weakTopics
                )
            }
        },
        onPermissionDenied = {}
    )

    if (showAdminScreen) {
        AdminSyllabusScreen(
            adminChapters = adminChapters,
            isOnline = isOnline,
            isFetchingFromWeb = isFetchingChapterUpdate,
            fetchError = chapterFetchError,
            onFetchChapterFromInternet = { cls, subj, disc, chNum, hint, onReady ->
                aiViewModel.fetchChapterDraftFromInternet(
                    classLevel = cls,
                    subject = subj,
                    subDiscipline = disc,
                    chapterNumber = chNum,
                    topicHint = hint,
                    onDraftReady = onReady
                )
            },
            onUpsertChapter = { mainViewModel.upsertAdminChapter(it) },
            onDeleteChapter = { mainViewModel.deleteAdminChapter(it) },
            onBack = { showAdminScreen = false }
        )
        return
    }

    val activeDetailChapter = openedChapter
    if (activeDetailChapter != null) {
        ChapterDetailScreen(
            chapter = activeDetailChapter,
            isCompleted = activeDetailChapter.id in profile.completedChapterIds,
            isBookmarked = activeDetailChapter.id in bookmarkedIds,
            avatarMood = avatarMood,
            isSpeaking = isSpeaking,
            isListening = isListening,
            isMuted = localSettings.voiceMuted,
            onBack = { openedChapter = null },
            onToggleComplete = { mainViewModel.toggleChapterCompleted(activeDetailChapter.id) },
            onToggleBookmark = { mainViewModel.bookmarkChapter(activeDetailChapter) },
            onSaveNote = { title, content ->
                mainViewModel.saveStudyNote(
                    chapterId = activeDetailChapter.id,
                    subject = activeDetailChapter.subject.displayName,
                    title = title,
                    content = content
                )
            },
            onAskAiTeacher = { prompt ->
                aiViewModel.setChapterContext(activeDetailChapter)
                openedChapter = null
                currentTab = StudyTab.AI_TEACHER
                aiViewModel.sendTeacherMessage(
                    prompt = prompt,
                    classLevel = profile.classLevel,
                    language = profile.preferredLanguage,
                    weakTopics = profile.weakTopics
                )
            },
            onTakeChapterMockTest = {
                openedChapter = null
                currentTab = StudyTab.MOCK_TESTS
                aiViewModel.generateAndStartTest(
                    MockTestConfig(
                        classLevel = activeDetailChapter.classLevel,
                        subject = activeDetailChapter.subject,
                        category = TestCategory.CHAPTER_WISE,
                        chapterId = activeDetailChapter.id,
                        chapterTitle = activeDetailChapter.title,
                        difficulty = DifficultyLevel.MEDIUM,
                        selectedTypes = listOf(
                            QuestionType.MCQ,
                            QuestionType.ASSERTION_REASON,
                            QuestionType.SHORT_ANSWER,
                            QuestionType.NUMERICAL
                        ),
                        questionCount = 6
                    )
                )
            },
            onSpeakText = { text -> voiceController.speak(text, profile.preferredLanguage) },
            onStopSpeaking = { voiceController.stopSpeaking() },
            onMicClick = chapterMicRequester,
            onToggleMute = { mainViewModel.setVoiceMuted(!localSettings.voiceMuted) }
        )
        return
    }

    BackHandler(enabled = currentTab != StudyTab.HOME) {
        currentTab = StudyTab.HOME
    }

    val primaryBottomTabs = listOf(
        StudyTab.HOME,
        StudyTab.CLASSES,
        StudyTab.AI_TEACHER,
        StudyTab.MOCK_TESTS
    )
    val secondaryMoreTabs = listOf(
        StudyTab.VIDEO_LESSONS,
        StudyTab.DOUBT_SOLVER,
        StudyTab.STUDY_PLANNER,
        StudyTab.PROGRESS,
        StudyTab.PROFILE_SETTINGS
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Study AI • Class ${profile.classLevel}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    StudyTab.entries.forEach { tab ->
                        NavigationDrawerItem(
                            label = { Text(tab.title) },
                            selected = currentTab == tab,
                            onClick = {
                                currentTab = tab
                                scope.launch { drawerState.close() }
                            },
                            icon = { Icon(tab.icon(), contentDescription = null) },
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 2.dp)
                                .testTag("drawer_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWideScreen = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (isWideScreen) {
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Spacer(modifier = Modifier.height(10.dp))
                        StudyTab.entries.forEach { tab ->
                            NavigationRailItem(
                                selected = currentTab == tab,
                                onClick = { currentTab = tab },
                                icon = { Icon(tab.icon(), contentDescription = tab.title) },
                                label = { Text(tab.shortTitle) },
                                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    contentWindowInsets = WindowInsets.navigationBars,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    topBar = {
                        TopAppBar(
                            title = {
                                Text(
                                    text = currentTab.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            navigationIcon = {
                                if (!isWideScreen) {
                                    IconButton(
                                        onClick = { scope.launch { drawerState.open() } },
                                        modifier = Modifier.testTag("open_nav_drawer_button")
                                    ) {
                                        Icon(Icons.Default.Menu, contentDescription = "Open navigation menu")
                                    }
                                }
                            },
                            actions = {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = if (isOnline) SuccessGreen.copy(alpha = 0.14f) else WarningAmber.copy(alpha = 0.18f),
                                    modifier = Modifier.padding(end = 6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isOnline) Icons.Default.Public else Icons.Default.WifiOff,
                                            contentDescription = if (isOnline) "Connected to internet" else "Offline",
                                            tint = if (isOnline) SuccessGreen else WarningAmber,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = if (isOnline) "Online" else "Offline",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isOnline) SuccessGreen else WarningAmber,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier
                                        .padding(end = 12.dp)
                                        .clickable {
                                            val nextClass = if (profile.classLevel == 10) 9 else 10
                                            mainViewModel.switchClassLevel(nextClass)
                                        }
                                ) {
                                    Text(
                                        text = "Class ${profile.classLevel}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        )
                    },
                    bottomBar = {
                        if (!isWideScreen) {
                            NavigationBar {
                                primaryBottomTabs.forEach { tab ->
                                    NavigationBarItem(
                                        selected = currentTab == tab,
                                        onClick = { currentTab = tab },
                                        icon = { Icon(tab.icon(), contentDescription = tab.title) },
                                        label = { Text(tab.shortTitle) },
                                        modifier = Modifier.testTag("bottom_tab_${tab.name.lowercase()}")
                                    )
                                }
                                NavigationBarItem(
                                    selected = currentTab in secondaryMoreTabs,
                                    onClick = { showMoreSheet = true },
                                    icon = { Icon(Icons.Default.MoreHoriz, contentDescription = "More learning tabs") },
                                    label = { Text("More") },
                                    modifier = Modifier.testTag("bottom_tab_more")
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (currentTab) {
                            StudyTab.HOME -> DashboardScreen(
                                profile = profile,
                                chapters = chapters,
                                lastChapterId = localSettings.lastChapterId,
                                testAttempts = testAttempts,
                                isOnline = isOnline,
                                liveUpdatesState = liveUpdatesState,
                                onFetchLiveUpdates = {
                                    aiViewModel.fetchLiveCurriculumUpdates(
                                        classLevel = profile.classLevel,
                                        language = profile.preferredLanguage
                                    )
                                },
                                onSwitchClass = { mainViewModel.switchClassLevel(it) },
                                onOpenChapter = { ch ->
                                    mainViewModel.setLastChapterId(ch.id)
                                    openedChapter = ch
                                },
                                onNavigateTab = { currentTab = it },
                                onAskAiLesson = { ch ->
                                    aiViewModel.setChapterContext(ch)
                                    currentTab = StudyTab.AI_TEACHER
                                }
                            )

                            StudyTab.CLASSES -> ClassesScreen(
                                classLevel = profile.classLevel,
                                chapters = chapters,
                                completedChapterIds = profile.completedChapterIds,
                                bookmarkedChapterIds = bookmarkedIds,
                                onSwitchClass = { mainViewModel.switchClassLevel(it) },
                                onOpenChapter = { ch ->
                                    mainViewModel.setLastChapterId(ch.id)
                                    openedChapter = ch
                                },
                                onToggleComplete = { mainViewModel.toggleChapterCompleted(it) },
                                onToggleBookmark = { mainViewModel.bookmarkChapter(it) }
                            )

                            StudyTab.AI_TEACHER -> AiTeacherScreen(
                                classLevel = profile.classLevel,
                                preferredLanguage = profile.preferredLanguage,
                                weakTopics = profile.weakTopics,
                                activeChapter = activeChapterContext,
                                messages = chatMessages,
                                isStreaming = isTeacherStreaming,
                                teacherError = teacherError,
                                avatarMood = avatarMood,
                                isSpeaking = isSpeaking,
                                isListening = isListening,
                                partialTranscript = partialTranscript,
                                voiceError = voiceError,
                                isMuted = localSettings.voiceMuted,
                                voiceSpeed = localSettings.voiceSpeed,
                                isOnline = isOnline,
                                useWebSearch = useWebSearch,
                                onToggleWebSearch = { aiViewModel.setUseWebSearch(it) },
                                onChangeLanguage = { lang ->
                                    mainViewModel.updateProfilePreferences(preferredLanguage = lang)
                                },
                                onSendMessage = { prompt ->
                                    aiViewModel.sendTeacherMessage(
                                        prompt = prompt,
                                        classLevel = profile.classLevel,
                                        language = profile.preferredLanguage,
                                        weakTopics = profile.weakTopics
                                    )
                                },
                                onStartVoiceQuestion = {
                                    aiViewModel.startVoiceQuestion(
                                        classLevel = profile.classLevel,
                                        language = profile.preferredLanguage,
                                        weakTopics = profile.weakTopics
                                    )
                                },
                                onToggleMute = { mainViewModel.setVoiceMuted(!localSettings.voiceMuted) },
                                onRepeatClick = { voiceController.repeatLast(profile.preferredLanguage) },
                                onStopSpeaking = { voiceController.stopSpeaking() },
                                onSpeedSelected = { mainViewModel.setVoiceSpeed(it) },
                                onClearChat = { aiViewModel.clearTeacherChat() },
                                onClearChapterContext = { aiViewModel.setChapterContext(null) },
                                onSaveReplyAsNote = { content ->
                                    mainViewModel.saveStudyNote(
                                        chapterId = activeChapterContext?.id ?: "ai_teacher",
                                        subject = activeChapterContext?.subject?.displayName ?: "AI Teacher",
                                        title = activeChapterContext?.title?.let { "AI Notes: $it" } ?: "Acharya AI Summary",
                                        content = content,
                                        noteType = "AI_SUMMARY"
                                    )
                                },
                                onClearVoiceError = { voiceController.clearVoiceError() }
                            )

                            StudyTab.VIDEO_LESSONS -> VideoLessonsScreen(
                                classLevel = profile.classLevel,
                                lessons = videoLessons,
                                customAiLesson = customAiLesson,
                                isGeneratingVideo = isGeneratingVideo,
                                videoError = videoError,
                                onGenerateAiVideo = { subj, topic ->
                                    aiViewModel.generateAiVideoLesson(profile.classLevel, subj, topic)
                                },
                                onSpeakNarration = { text, lang -> voiceController.speak(text, lang) },
                                onStopNarration = { voiceController.stopSpeaking() }
                            )

                            StudyTab.MOCK_TESTS -> MockTestsScreen(
                                classLevel = profile.classLevel,
                                chapters = chapters,
                                testState = mockTestState,
                                onStartTest = { cfg -> aiViewModel.generateAndStartTest(cfg) },
                                onAnswerQuestion = { qId, ans -> aiViewModel.selectOrTypeAnswer(qId, ans) },
                                onNavigateQuestion = { idx -> aiViewModel.navigateTestQuestion(idx) },
                                onSubmitTest = {
                                    aiViewModel.submitAndGradeTest { result ->
                                        mainViewModel.saveTestAttemptAndInsights(result)
                                    }
                                },
                                onResetTest = { aiViewModel.resetMockTest() }
                            )

                            StudyTab.DOUBT_SOLVER -> DoubtSolverScreen(
                                classLevel = profile.classLevel,
                                preferredLanguage = profile.preferredLanguage,
                                solutionText = doubtSolution,
                                isSolving = isDoubtSolving,
                                doubtError = doubtError,
                                pastDoubts = pastDoubts,
                                avatarMood = avatarMood,
                                isSpeaking = isSpeaking,
                                isListening = isListening,
                                isMuted = localSettings.voiceMuted,
                                onSolveDoubt = { question, bitmap, subject ->
                                    aiViewModel.solveDoubt(
                                        questionText = question,
                                        bitmap = bitmap,
                                        classLevel = profile.classLevel,
                                        subject = subject,
                                        language = profile.preferredLanguage,
                                        speakResult = !localSettings.voiceMuted
                                    ) { qSummary, solText, hasImg ->
                                        mainViewModel.saveDoubtEntry(
                                            questionText = qSummary,
                                            subject = subject.displayName,
                                            classLevel = profile.classLevel,
                                            solutionText = solText,
                                            hasImage = hasImg
                                        )
                                    }
                                },
                                onVoiceQuestion = { onTranscribed ->
                                    aiViewModel.startVoiceQuestion(
                                        classLevel = profile.classLevel,
                                        language = profile.preferredLanguage,
                                        weakTopics = profile.weakTopics,
                                        onTranscriptCaptured = onTranscribed
                                    )
                                },
                                onSpeakText = { voiceController.speak(it, profile.preferredLanguage) },
                                onStopSpeaking = { voiceController.stopSpeaking() },
                                onToggleMute = { mainViewModel.setVoiceMuted(!localSettings.voiceMuted) }
                            )

                            StudyTab.STUDY_PLANNER -> StudyPlannerScreen(
                                profile = profile,
                                chapters = chapters,
                                studyPlans = studyPlans,
                                isGeneratingPlan = isGeneratingPlan,
                                planError = planError,
                                onGenerateAiPlan = {
                                    aiViewModel.generateSmartStudyPlan(
                                        classLevel = profile.classLevel,
                                        dailyGoalMinutes = profile.dailyGoalMinutes,
                                        weakTopics = profile.weakTopics,
                                        completedCount = profile.completedChapterIds.size
                                    ) { generated ->
                                        mainViewModel.saveGeneratedStudyPlan(generated)
                                    }
                                },
                                onAddManualTask = { mainViewModel.addStudyPlanItem(it) },
                                onToggleTaskComplete = { id, done -> mainViewModel.toggleStudyPlanCompleted(id, done) },
                                onDeleteTask = { mainViewModel.deleteStudyPlanItem(it) }
                            )

                            StudyTab.PROGRESS -> ProgressScreen(
                                profile = profile,
                                chapters = chapters,
                                testAttempts = testAttempts
                            )

                            StudyTab.PROFILE_SETTINGS -> ProfileSettingsScreen(
                                profile = profile,
                                userEmail = userEmail,
                                photoUrl = photoUrl,
                                localSettings = localSettings,
                                savedNotes = savedNotes,
                                onUpdateProfile = { name, cls, goal, lang ->
                                    mainViewModel.updateProfilePreferences(
                                        displayName = name,
                                        classLevel = cls,
                                        dailyGoalMinutes = goal,
                                        preferredLanguage = lang
                                    )
                                },
                                onSetThemeMode = { mainViewModel.setThemeMode(it) },
                                onSetVoiceSpeed = { mainViewModel.setVoiceSpeed(it) },
                                onSetVoiceMuted = { mainViewModel.setVoiceMuted(it) },
                                onDeleteNote = { mainViewModel.deleteNote(it) },
                                onOpenAdminSyllabus = { showAdminScreen = true },
                                onSignOut = {
                                    voiceController.stopSpeaking()
                                    signOutUser(credentialManager, scope)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showMoreSheet) {
        ModalBottomSheet(onDismissRequest = { showMoreSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = "More Study Tools",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
                secondaryMoreTabs.forEach { tab ->
                    ListItem(
                        headlineContent = { Text(tab.title, fontWeight = FontWeight.Medium) },
                        leadingContent = {
                            Icon(
                                imageVector = tab.icon(),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        modifier = Modifier
                            .clickable {
                                currentTab = tab
                                showMoreSheet = false
                            }
                            .testTag("more_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }
    }
}
