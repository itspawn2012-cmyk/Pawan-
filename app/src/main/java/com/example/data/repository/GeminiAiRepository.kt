package com.example.data.repository

import android.graphics.Bitmap
import android.util.Log
import com.example.data.model.AdminSyllabusChapter
import com.example.data.model.DifficultyLevel
import com.example.data.model.MockQuestion
import com.example.data.model.NcertSubject
import com.example.data.model.QuestionEvaluation
import com.example.data.model.QuestionType
import com.example.data.model.StudyPlanItem
import com.example.data.model.TestCategory
import com.example.data.model.WebSourceLink
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.GenerateContentResponse
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID

private const val TAG = "GeminiAiRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class GeneratedVideoStoryboard(
    val title: String,
    val stepsEnglish: List<String>,
    val stepsHindi: List<String>,
    val keyFormula: String
)

data class TeacherStreamChunk(
    val text: String,
    val sources: List<WebSourceLink>
)

class GeminiAiRepository {

    private val teacherSystemInstruction = content {
        text(
            "You are Acharya AI, a warm, encouraging, expert Indian school teacher on 'Study AI' " +
                "for CBSE/NCERT Class 9 and Class 10 students. " +
                "Always follow the latest rationalized NCERT curriculum (do not teach deleted chapters as current). " +
                "Explain step-by-step like a real classroom teacher using relatable Indian examples, " +
                "clear formulas, and encouraging check-for-understanding questions at the end. " +
                "Respect the requested language (English, simple Hindi in Devanagari, or natural Hinglish). " +
                "Solve math problems with clear numbered steps."
        )
    }

    private fun createTextModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstruction: Content? = teacherSystemInstruction,
        useGoogleSearch: Boolean = false
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        tools = if (useGoogleSearch) listOf(Tool.googleSearch()) else null,
        systemInstruction = systemInstruction
    )

    private val primaryTeacherModel by lazy {
        createTextModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackTeacherModel by lazy {
        createTextModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val primaryWebTeacherModel by lazy {
        createTextModel("gemini-4-hydrogen", ThinkingLevel.LOW, useGoogleSearch = true)
    }

    private val fallbackWebTeacherModel by lazy {
        createTextModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, useGoogleSearch = true)
    }

    private val primaryWebUpdatesModel by lazy {
        createTextModel(
            modelName = "gemini-4-hydrogen",
            level = ThinkingLevel.LOW,
            systemInstruction = content {
                text(
                    "You are an official CBSE & NCERT academic updates researcher for Indian Class 9 and 10 students. " +
                        "Always search the live web using Google Search to verify latest CBSE circulars, NCERT rationalized syllabus changes, " +
                        "board sample paper dates, and curriculum updates. Summarize clearly in 4-6 concise bullet points."
                )
            },
            useGoogleSearch = true
        )
    }

    private val fallbackWebUpdatesModel by lazy {
        createTextModel(
            modelName = "gemini-3.5-flash-lite",
            level = ThinkingLevel.MINIMAL,
            systemInstruction = content {
                text(
                    "You are an official CBSE & NCERT academic updates researcher for Indian Class 9 and 10 students. " +
                        "Always search the live web using Google Search to verify latest CBSE circulars, NCERT rationalized syllabus changes, " +
                        "board sample paper dates, and curriculum updates. Summarize clearly in 4-6 concise bullet points."
                )
            },
            useGoogleSearch = true
        )
    }

    private val primaryVisionModel by lazy {
        createTextModel(
            modelName = "gemini-4-hydrogen",
            level = ThinkingLevel.LOW,
            systemInstruction = content {
                text(
                    "You are an expert Indian NCERT/CBSE Doubt Solver teacher for Class 9 and 10. " +
                        "Read printed textbook questions or handwritten student work carefully. " +
                        "Show: 1) Recognized Question, 2) Key NCERT Concept/Formula, " +
                        "3) Step-by-Step Solution, 4) Final Answer & Exam Tip."
                )
            }
        )
    }

    private val fallbackVisionModel by lazy {
        createTextModel(
            modelName = "gemini-3.5-flash-lite",
            level = ThinkingLevel.MINIMAL,
            systemInstruction = content {
                text(
                    "You are an expert Indian NCERT/CBSE Doubt Solver teacher for Class 9 and 10. " +
                        "Read printed textbook questions or handwritten student work carefully. " +
                        "Show: 1) Recognized Question, 2) Key NCERT Concept/Formula, " +
                        "3) Step-by-Step Solution, 4) Final Answer & Exam Tip."
                )
            }
        )
    }

    // --- Structured Schemas ---

    private val mockTestSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "questionType" to Schema.enumeration(
                            QuestionType.entries.map { it.name },
                            description = "Exact question type enum"
                        ),
                        "prompt" to Schema.string(description = "Clear CBSE/NCERT question text"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "4 options for MCQ/ASSERTION_REASON, 2 for TRUE_FALSE, empty list for others"
                        ),
                        "correctAnswer" to Schema.string(description = "Exact correct option text or ideal model answer"),
                        "explanation" to Schema.string(description = "Step-by-step NCERT explanation"),
                        "topicTag" to Schema.string(description = "Specific NCERT topic name"),
                        "marks" to Schema.integer(description = "Marks for this question: 1, 2, 3, 4, or 5")
                    )
                ),
                description = "List of generated test questions"
            )
        )
    )

    private fun jsonModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema,
        maxTokens: Int = 8192
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = maxTokens
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }
    )

    private val primaryMockTestModel by lazy {
        jsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, mockTestSchema, 8192)
    }

    private val fallbackMockTestModel by lazy {
        jsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, mockTestSchema, 8192)
    }

    private val gradingSchema = Schema.obj(
        properties = mapOf(
            "evaluations" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "index" to Schema.integer(),
                        "isCorrect" to Schema.boolean(),
                        "marksAwarded" to Schema.integer(),
                        "feedback" to Schema.string()
                    )
                )
            ),
            "weakTopics" to Schema.array(items = Schema.string()),
            "suggestedChapters" to Schema.array(items = Schema.string()),
            "overallFeedback" to Schema.string()
        )
    )

    private val primaryGradingModel by lazy {
        jsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, gradingSchema, 4096)
    }

    private val fallbackGradingModel by lazy {
        jsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, gradingSchema, 4096)
    }

    private val studyPlanSchema = Schema.obj(
        properties = mapOf(
            "tasks" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(),
                        "subject" to Schema.string(),
                        "chapterId" to Schema.string(),
                        "scheduledTime" to Schema.string(),
                        "durationMinutes" to Schema.integer(),
                        "taskType" to Schema.enumeration(listOf("STUDY", "REVISION", "TEST", "PRACTICE"))
                    )
                )
            )
        )
    )

    private val primaryPlanModel by lazy {
        jsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, studyPlanSchema, 4096)
    }

    private val fallbackPlanModel by lazy {
        jsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, studyPlanSchema, 4096)
    }

    private val videoScriptSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(),
            "keyFormula" to Schema.string(),
            "stepsEnglish" to Schema.array(items = Schema.string()),
            "stepsHindi" to Schema.array(items = Schema.string())
        )
    )

    private val primaryVideoModel by lazy {
        jsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, videoScriptSchema, 4096)
    }

    private val fallbackVideoModel by lazy {
        jsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, videoScriptSchema, 4096)
    }

    private val chapterDraftSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(),
            "introduction" to Schema.string(),
            "topicsSummary" to Schema.string(),
            "importantFormulas" to Schema.array(items = Schema.string()),
            "importantDefinitions" to Schema.array(items = Schema.string()),
            "revisionNotes" to Schema.string()
        )
    )

    private val primaryChapterDraftModel by lazy {
        jsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, chapterDraftSchema, 4096)
    }

    private val fallbackChapterDraftModel by lazy {
        jsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, chapterDraftSchema, 4096)
    }

    private fun extractWebSources(response: GenerateContentResponse): List<WebSourceLink> {
        val chunks = response.candidates.firstOrNull()?.groundingMetadata?.groundingChunks.orEmpty()
        return chunks.mapNotNull { chunk ->
            val web = chunk.web ?: return@mapNotNull null
            val uri = web.uri?.trim().orEmpty()
            if (uri.startsWith("http://") || uri.startsWith("https://")) {
                WebSourceLink(
                    title = web.title?.trim().orEmpty().ifBlank { web.domain?.trim().orEmpty().ifBlank { "Web Source" } },
                    uri = uri
                )
            } else null
        }.distinctBy { it.uri }.take(5)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    // 1. Streaming Personal AI Teacher Chat (with optional live Google Search grounding)
    fun streamTeacherReply(
        history: List<Content>,
        userMessage: String,
        classLevel: Int,
        language: String,
        weakTopics: List<String>,
        activeChapterContext: String?,
        useWebSearch: Boolean = false
    ): Flow<TeacherStreamChunk> = flow {
        val contextualPrompt = buildString {
            append("[Student Profile: Class $classLevel CBSE/NCERT | Preferred Language: $language")
            if (weakTopics.isNotEmpty()) {
                append(" | Weak topics to gently reinforce: ${weakTopics.take(5).joinToString(", ")}")
            }
            if (!activeChapterContext.isNullOrBlank()) {
                append(" | Currently studying: $activeChapterContext")
            }
            if (useWebSearch) {
                append(" | Live Internet Grounding ENABLED: check latest CBSE/NCERT facts on the web when relevant")
            }
            append("]\n\nStudent asks: $userMessage")
        }

        val primary = if (useWebSearch) primaryWebTeacherModel else primaryTeacherModel
        val fallback = if (useWebSearch) fallbackWebTeacherModel else fallbackTeacherModel
        val collectedSources = LinkedHashMap<String, WebSourceLink>()

        val fullReply = runWithFallback(primary, fallback) { model ->
            val chat = model.startChat(history = history)
            val accumulated = StringBuilder()
            chat.sendMessageStream(contextualPrompt).collect { chunk ->
                extractWebSources(chunk).forEach { src ->
                    collectedSources[src.uri] = src
                }
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(TeacherStreamChunk(accumulated.toString(), collectedSources.values.toList()))
                }
            }
            accumulated.toString()
        }
        if (fullReply.isBlank()) {
            throw IllegalStateException("AI teacher returned an empty response. Please try again.")
        }
        if (collectedSources.isNotEmpty()) {
            emit(TeacherStreamChunk(fullReply, collectedSources.values.toList()))
        }
    }

    // 2. Streaming Multimodal Doubt Solver (Text + Image/Homework Photo)
    fun streamDoubtSolution(
        questionText: String,
        bitmap: Bitmap?,
        classLevel: Int,
        subject: String,
        language: String
    ): Flow<String> = flow {
        val promptContent = content {
            if (bitmap != null) {
                image(bitmap)
            }
            text(
                "Class $classLevel CBSE/NCERT | Subject: $subject | Language: $language.\n" +
                    "Student's doubt: ${questionText.ifBlank { "Please read and solve the question shown in the attached photo step by step." }}\n" +
                    "Provide a clear, accurate, step-by-step NCERT solution."
            )
        }
        val full = runWithFallback(primaryVisionModel, fallbackVisionModel) { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(accumulated.toString())
                }
            }
            accumulated.toString()
        }
        if (full.isBlank()) {
            throw IllegalStateException("Could not read a solution from the model.")
        }
    }

    // 3. Structured JSON Mock Test Generator
    suspend fun generateMockTest(
        classLevel: Int,
        subject: NcertSubject,
        category: TestCategory,
        chapterTitle: String,
        difficulty: DifficultyLevel,
        selectedTypes: List<QuestionType>,
        questionCount: Int = 6
    ): List<MockQuestion> {
        val typesList = selectedTypes.ifEmpty {
            listOf(QuestionType.MCQ, QuestionType.ASSERTION_REASON, QuestionType.SHORT_ANSWER, QuestionType.NUMERICAL)
        }
        val prompt = """
            Generate a CBSE/NCERT Class $classLevel Mock Test.
            Subject: ${subject.displayName}
            Category: ${category.label}
            Chapter Focus: $chapterTitle
            Difficulty: ${difficulty.label}
            Number of questions: $questionCount
            Allowed questionType values: ${typesList.joinToString(", ") { it.name }}
            Rules:
            - Follow the latest rationalized NCERT Class $classLevel syllabus strictly.
            - For MCQ and ASSERTION_REASON, provide exactly 4 distinct options.
            - For TRUE_FALSE, provide ["True", "False"].
            - For FILL_BLANK, SHORT_ANSWER, LONG_ANSWER, NUMERICAL, CASE_BASED, set options to [] and put the full model answer in correctAnswer.
            - For CASE_BASED, include a short 3-line real-world CBSE case passage inside prompt followed by the question.
            - Include accurate step-by-step explanation and specific topicTag for each question.
        """.trimIndent()

        val jsonString = runWithFallback(primaryMockTestModel, fallbackMockTestModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (jsonString.isBlank()) throw IllegalStateException("Empty test JSON generated.")

        val root = JSONObject(jsonString)
        val arr = root.getJSONArray("questions")
        return (0 until arr.length()).map { idx ->
            val item = arr.getJSONObject(idx)
            val rawType = item.optString("questionType", "MCQ")
            val qType = QuestionType.entries.firstOrNull { it.name == rawType } ?: QuestionType.MCQ
            val optArray = item.optJSONArray("options")
            val options = if (optArray != null) {
                (0 until optArray.length()).map { optArray.getString(it) }
            } else emptyList()
            MockQuestion(
                id = "q_${idx}_${UUID.randomUUID().toString().take(6)}",
                questionType = qType,
                prompt = item.getString("prompt"),
                options = options,
                correctAnswer = item.getString("correctAnswer"),
                explanation = item.getString("explanation"),
                topicTag = item.optString("topicTag", chapterTitle),
                marks = item.optInt("marks", 1).coerceIn(1, 5)
            )
        }
    }

    // 4. Structured JSON Mock Test Evaluator
    suspend fun evaluateTestAnswers(
        questions: List<MockQuestion>,
        studentAnswers: Map<String, String>,
        classLevel: Int,
        subject: NcertSubject,
        chapterTitle: String
    ): Triple<List<QuestionEvaluation>, List<String>, Pair<List<String>, String>> {
        val qaPayload = questions.mapIndexed { index, q ->
            val ans = studentAnswers[q.id].orEmpty().trim()
            "[$index] (${q.questionType.label}, ${q.marks}m, Topic: ${q.topicTag})\nQ: ${q.prompt}\nCorrect: ${q.correctAnswer}\nStudent: ${ans.ifBlank { "(Unanswered)" }}"
        }.joinToString("\n\n")

        val prompt = """
            Evaluate this Class $classLevel ${subject.displayName} ($chapterTitle) test strictly fairly per CBSE marking scheme.
            Return evaluation for every question index 0..${questions.lastIndex}.
            Identify weakTopics (topics where student lost marks), suggestedChapters for revision, and encouraging overallFeedback.
            
            $qaPayload
        """.trimIndent()

        val jsonString = runWithFallback(primaryGradingModel, fallbackGradingModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (jsonString.isBlank()) throw IllegalStateException("Empty evaluation JSON generated.")

        val root = JSONObject(jsonString)
        val evalArr = root.getJSONArray("evaluations")
        val evalMap = mutableMapOf<Int, Triple<Boolean, Int, String>>()
        for (i in 0 until evalArr.length()) {
            val obj = evalArr.getJSONObject(i)
            val index = obj.getInt("index")
            evalMap[index] = Triple(
                obj.getBoolean("isCorrect"),
                obj.getInt("marksAwarded"),
                obj.getString("feedback")
            )
        }

        val evaluations = questions.mapIndexed { index, q ->
            val ans = studentAnswers[q.id].orEmpty().trim()
            val entry = evalMap[index]
            if (entry != null) {
                QuestionEvaluation(
                    question = q,
                    studentAnswer = ans,
                    isCorrect = entry.first,
                    marksAwarded = entry.second.coerceIn(0, q.marks),
                    feedback = entry.third
                )
            } else {
                val matched = ans.equals(q.correctAnswer.trim(), ignoreCase = true)
                QuestionEvaluation(
                    question = q,
                    studentAnswer = ans,
                    isCorrect = matched,
                    marksAwarded = if (matched) q.marks else 0,
                    feedback = q.explanation
                )
            }
        }

        val weakArr = root.optJSONArray("weakTopics")
        val weakTopics = if (weakArr != null) {
            (0 until weakArr.length()).map { weakArr.getString(it) }
        } else emptyList()

        val sugArr = root.optJSONArray("suggestedChapters")
        val suggested = if (sugArr != null) {
            (0 until sugArr.length()).map { sugArr.getString(it) }
        } else listOf(chapterTitle)

        val feedback = root.optString("overallFeedback", "Good effort! Review the detailed explanations below.")
        return Triple(evaluations, weakTopics, suggested to feedback)
    }

    // 5. Structured JSON AI Smart Study Planner
    suspend fun generateStudyPlan(
        classLevel: Int,
        dailyGoalMinutes: Int,
        weakTopics: List<String>,
        completedCount: Int,
        todayDate: String
    ): List<StudyPlanItem> {
        val prompt = """
            Create a realistic, motivating 5-task daily CBSE/NCERT study plan for a Class $classLevel student for date $todayDate.
            Daily target minutes: $dailyGoalMinutes minutes total.
            Completed chapters so far: $completedCount.
            Weak topics needing revision: ${weakTopics.ifEmpty { listOf("Polynomials", "Chemical Equations", "Trigonometry") }.joinToString(", ")}.
            Include a balanced mix of STUDY, REVISION, PRACTICE, and TEST tasks across Mathematics, Science, Social Science, English, or Hindi.
            Keep durationMinutes between 15 and 60.
        """.trimIndent()

        val jsonString = runWithFallback(primaryPlanModel, fallbackPlanModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (jsonString.isBlank()) throw IllegalStateException("Empty study plan generated.")

        val root = JSONObject(jsonString)
        val arr = root.getJSONArray("tasks")
        return (0 until arr.length()).map { idx ->
            val obj = arr.getJSONObject(idx)
            StudyPlanItem(
                title = obj.getString("title"),
                subject = obj.getString("subject"),
                chapterId = obj.optString("chapterId", ""),
                scheduledDate = todayDate,
                scheduledTime = obj.optString("scheduledTime", "05:00 PM"),
                durationMinutes = obj.optInt("durationMinutes", 30).coerceIn(10, 120),
                taskType = obj.optString("taskType", "STUDY"),
                completed = false
            )
        }
    }

    // 6. Structured JSON AI Animated Video Lesson Storyboard
    suspend fun generateVideoStoryboard(
        classLevel: Int,
        subject: NcertSubject,
        topicTitle: String
    ): GeneratedVideoStoryboard {
        val prompt = """
            Create a 4-step animated educational micro-lesson storyboard for CBSE Class $classLevel ${subject.displayName} on topic: "$topicTitle".
            Provide:
            - title: concise lesson title
            - keyFormula: most important formula or core takeaway rule (1 line)
            - stepsEnglish: 4 short spoken narration sentences in clear English (one per animation step)
            - stepsHindi: 4 matching spoken narration sentences in simple Hindi (Devanagari)
        """.trimIndent()

        val jsonString = runWithFallback(primaryVideoModel, fallbackVideoModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (jsonString.isBlank()) throw IllegalStateException("Empty storyboard generated.")
        val root = JSONObject(jsonString)
        val enArr = root.getJSONArray("stepsEnglish")
        val hiArr = root.getJSONArray("stepsHindi")
        return GeneratedVideoStoryboard(
            title = root.getString("title"),
            keyFormula = root.getString("keyFormula"),
            stepsEnglish = (0 until enArr.length()).map { enArr.getString(it) },
            stepsHindi = (0 until hiArr.length()).map { hiArr.getString(it) }
        )
    }

    // 7. Live Internet CBSE & NCERT Curriculum Updates via Google Search Grounding
    suspend fun fetchLiveCurriculumUpdates(
        classLevel: Int,
        language: String
    ): Pair<String, List<WebSourceLink>> {
        val prompt = """
            Search the latest official CBSE (cbseacademic.nic.in) and NCERT (ncert.nic.in) updates for Class $classLevel students for the current academic session.
            Cover:
            1) Any latest CBSE syllabus / sample paper / competency-based exam pattern updates.
            2) Latest NCERT rationalized textbook status across Mathematics, Science, Social Science, English, and Hindi.
            3) Key exam preparation reminder for Class $classLevel students right now.
            Respond concisely in $language using clear bullet points.
        """.trimIndent()

        val sourcesMap = LinkedHashMap<String, WebSourceLink>()
        val summary = runWithFallback(primaryWebUpdatesModel, fallbackWebUpdatesModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                extractWebSources(chunk).forEach { src -> sourcesMap[src.uri] = src }
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString().trim()
        }
        if (summary.isBlank()) {
            throw IllegalStateException("Could not fetch live updates right now.")
        }
        return summary to sourcesMap.values.toList()
    }

    // 8. Live Internet NCERT Chapter Auto-Fetcher for Admin Syllabus Updates Anytime
    suspend fun fetchUpdatedChapterFromWeb(
        classLevel: Int,
        subject: String,
        subDiscipline: String,
        chapterNumber: Int,
        topicHint: String
    ): AdminSyllabusChapter {
        val discLabel = if (subDiscipline.isNotBlank()) " ($subDiscipline)" else ""
        val searchPrompt = """
            Search official NCERT rationalized Class $classLevel $subject$discLabel textbook syllabus for Chapter $chapterNumber${if (topicHint.isNotBlank()) " ($topicHint)" else ""}.
            Provide accurate, up-to-date details: official NCERT chapter title, brief introduction, core topics covered, key formulas or rules, important definitions, and concise revision summary.
        """.trimIndent()

        val groundedNotes = runWithFallback(primaryWebUpdatesModel, fallbackWebUpdatesModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(searchPrompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString().trim()
        }
        if (groundedNotes.isBlank()) {
            throw IllegalStateException("No syllabus details returned from internet search.")
        }

        val jsonPrompt = """
            Convert these verified NCERT Class $classLevel $subject Chapter $chapterNumber notes into structured JSON fields:
            
            $groundedNotes
        """.trimIndent()

        val jsonString = runWithFallback(primaryChapterDraftModel, fallbackChapterDraftModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(jsonPrompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (jsonString.isBlank()) throw IllegalStateException("Empty structured chapter JSON.")

        val root = JSONObject(jsonString)
        val formulasArr = root.optJSONArray("importantFormulas")
        val defsArr = root.optJSONArray("importantDefinitions")
        return AdminSyllabusChapter(
            classLevel = classLevel,
            subject = subject,
            subDiscipline = subDiscipline,
            chapterNumber = chapterNumber,
            title = root.optString("title", topicHint.ifBlank { "$subject Chapter $chapterNumber" }),
            introduction = root.optString("introduction", ""),
            topicsSummary = root.optString("topicsSummary", groundedNotes.take(2000)),
            importantFormulas = if (formulasArr != null) (0 until formulasArr.length()).map { formulasArr.getString(it) } else emptyList(),
            importantDefinitions = if (defsArr != null) (0 until defsArr.length()).map { defsArr.getString(it) } else emptyList(),
            revisionNotes = root.optString("revisionNotes", ""),
            latestNcert = true
        )
    }
}
