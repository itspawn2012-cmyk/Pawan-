package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.filled.Public
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.NcertChapter
import com.example.ui.components.AcharyaAvatarStage
import com.example.ui.components.ErrorRetryCard
import com.example.ui.components.rememberVoicePermissionRequester
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.TeacherAvatarMood
import com.example.ui.viewmodel.TeacherChatMessage

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiTeacherScreen(
    classLevel: Int,
    preferredLanguage: String,
    weakTopics: List<String>,
    activeChapter: NcertChapter?,
    messages: List<TeacherChatMessage>,
    isStreaming: Boolean,
    teacherError: String?,
    avatarMood: TeacherAvatarMood,
    isSpeaking: Boolean,
    isListening: Boolean,
    partialTranscript: String,
    voiceError: String?,
    isMuted: Boolean,
    voiceSpeed: Float,
    isOnline: Boolean,
    useWebSearch: Boolean,
    onToggleWebSearch: (Boolean) -> Unit,
    onChangeLanguage: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    onStartVoiceQuestion: () -> Unit,
    onToggleMute: () -> Unit,
    onRepeatClick: () -> Unit,
    onStopSpeaking: () -> Unit,
    onSpeedSelected: (Float) -> Unit,
    onClearChat: () -> Unit,
    onClearChapterContext: () -> Unit,
    onSaveReplyAsNote: (String) -> Unit,
    onClearVoiceError: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    var inputText by remember { mutableStateOf("") }
    var micPermissionNotice by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    val requestMicPermission = rememberVoicePermissionRequester(
        onPermissionGranted = {
            micPermissionNotice = null
            onStartVoiceQuestion()
        },
        onPermissionDenied = {
            micPermissionNotice = "Microphone permission is needed to talk to Acharya AI."
        }
    )

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val quickPrompts = listOf(
        "Step-by-step" to "Explain this topic step by step in simple terms",
        "Real example" to "Give me a relatable Indian everyday example",
        "Solve math" to "Show me how to solve a tricky CBSE numerical step by step",
        "Short notes" to "Generate concise exam-ready short notes",
        "Summary" to "Give a quick 5-point summary",
        "Quiz me" to "Ask me 2 questions to check my understanding"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        AcharyaAvatarStage(
            mood = avatarMood,
            isSpeaking = isSpeaking,
            isListening = isListening,
            isMuted = isMuted,
            voiceSpeed = voiceSpeed,
            onMicClick = requestMicPermission,
            onToggleMute = onToggleMute,
            onRepeatClick = onRepeatClick,
            onStopSpeakingClick = onStopSpeaking,
            onSpeedSelected = onSpeedSelected
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Language chips + Live Web Search toggle + Reset
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(listOf("English", "Hindi", "Hinglish")) { lang ->
                    FilterChip(
                        selected = preferredLanguage == lang,
                        onClick = { onChangeLanguage(lang) },
                        label = { Text(lang, style = MaterialTheme.typography.labelMedium) }
                    )
                }
                item {
                    FilterChip(
                        selected = useWebSearch && isOnline,
                        onClick = { onToggleWebSearch(!useWebSearch) },
                        enabled = isOnline,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Public,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = if (isOnline) "Web Search" else "Offline",
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        modifier = Modifier.testTag("web_search_toggle_chip")
                    )
                }
            }
            IconButton(
                onClick = onClearChat,
                modifier = Modifier.testTag("clear_chat_button")
            ) {
                Icon(Icons.Default.DeleteSweep, contentDescription = "Start new teacher session")
            }
        }

        if (activeChapter != null) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Context: Class ${activeChapter.classLevel} ${activeChapter.subject.shortLabel} - ${activeChapter.title}",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onClearChapterContext) {
                        Text("Clear")
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        if (isListening || partialTranscript.isNotBlank()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SuccessGreen.copy(alpha = 0.14f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = if (partialTranscript.isBlank()) "Listening... Ask your question now" else "\"$partialTranscript\"",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        val errMsg = teacherError ?: voiceError ?: micPermissionNotice
        if (errMsg != null) {
            ErrorRetryCard(
                message = errMsg,
                onRetry = {
                    micPermissionNotice = null
                    onClearVoiceError()
                },
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }

        // Chat Transcript
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        color = if (msg.isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        contentColor = if (msg.isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (msg.isUser) 18.dp else 4.dp,
                            bottomEnd = if (msg.isUser) 4.dp else 18.dp
                        ),
                        tonalElevation = if (msg.isUser) 0.dp else 2.dp,
                        modifier = Modifier.widthIn(max = 330.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (!msg.isUser) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Acharya AI • Class $classLevel",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (!msg.isStreaming && msg.text.length > 30) {
                                        IconButton(
                                            onClick = { onSaveReplyAsNote(msg.text) },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.BookmarkAdd,
                                                contentDescription = "Save explanation to notes",
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                text = msg.text.ifBlank { if (msg.isStreaming) "Thinking..." else "" },
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (!msg.isUser && msg.sources.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    msg.sources.forEach { src ->
                                        AssistChip(
                                            onClick = {
                                                try {
                                                    uriHandler.openUri(src.uri)
                                                } catch (_: Exception) {
                                                }
                                            },
                                            label = {
                                                Text(
                                                    text = src.title,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Pedagogical Quick Prompts
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            items(quickPrompts) { (label, promptText) ->
                AssistChip(
                    onClick = {
                        val topicHint = activeChapter?.title
                            ?: weakTopics.firstOrNull()
                            ?: "Class $classLevel NCERT important concepts"
                        onSendMessage("$promptText ($topicHint)")
                    },
                    label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        // Input Composer
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_teacher_input"),
                placeholder = { Text("Ask in English, Hindi or Hinglish...") },
                maxLines = 3,
                shape = MaterialTheme.shapes.large
            )
            IconButton(
                onClick = requestMicPermission,
                modifier = Modifier.testTag("ai_teacher_mic_button"),
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = if (isListening) SuccessGreen else MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Icon(Icons.Default.Mic, contentDescription = "Speak question")
            }
            IconButton(
                onClick = {
                    val toSend = inputText
                    inputText = ""
                    onSendMessage(toSend)
                },
                enabled = inputText.isNotBlank() && !isStreaming,
                modifier = Modifier.testTag("ai_teacher_send_button"),
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send question")
            }
        }
    }
}
