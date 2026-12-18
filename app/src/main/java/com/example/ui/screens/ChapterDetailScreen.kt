package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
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
import com.example.ui.components.CompactTeacherDock
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.TeacherAvatarMood

private enum class ChapterSectionTab(val label: String) {
    OVERVIEW("Topics & Intro"),
    FORMULAS("Formulas & Definitions"),
    SOLUTIONS("Examples & NCERT"),
    NOTES_PRACTICE("Revision & Practice")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterDetailScreen(
    chapter: NcertChapter,
    isCompleted: Boolean,
    isBookmarked: Boolean,
    avatarMood: TeacherAvatarMood,
    isSpeaking: Boolean,
    isListening: Boolean,
    isMuted: Boolean,
    onBack: () -> Unit,
    onToggleComplete: () -> Unit,
    onToggleBookmark: () -> Unit,
    onSaveNote: (title: String, content: String) -> Unit,
    onAskAiTeacher: (prompt: String) -> Unit,
    onTakeChapterMockTest: () -> Unit,
    onSpeakText: (String) -> Unit,
    onStopSpeaking: () -> Unit,
    onMicClick: () -> Unit,
    onToggleMute: () -> Unit
) {
    BackHandler(onBack = onBack)

    var activeSection by remember { mutableStateOf(ChapterSectionTab.OVERVIEW) }
    var showAddNoteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Class ${chapter.classLevel} • ${chapter.subject.shortLabel} Ch ${chapter.chapterNumber}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = chapter.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("chapter_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to chapters")
                    }
                },
                actions = {
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Bookmark chapter"
                        )
                    }
                    IconButton(onClick = onToggleComplete) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Mark chapter completed",
                            tint = if (isCompleted) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Persistent Docked AI Talking Avatar Teacher while studying!
            CompactTeacherDock(
                mood = avatarMood,
                subtitle = "Tap speaker to listen or mic to ask about ${chapter.title}",
                isSpeaking = isSpeaking,
                isListening = isListening,
                isMuted = isMuted,
                onSpeakOrStop = {
                    if (isSpeaking) onStopSpeaking()
                    else onSpeakText("${chapter.title}. ${chapter.introduction}. Key revision note: ${chapter.revisionNotes}")
                },
                onMicClick = onMicClick,
                onToggleMute = onToggleMute,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ChapterSectionTab.entries) { tab ->
                    FilterChip(
                        selected = activeSection == tab,
                        onClick = { activeSection = tab },
                        label = { Text(tab.label) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (activeSection) {
                    ChapterSectionTab.OVERVIEW -> {
                        item {
                            SectionCard(title = "Chapter Introduction") {
                                Text(text = chapter.introduction, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        items(chapter.topics) { topic ->
                            SectionCard(title = topic.title) {
                                if (topic.subtopics.isNotEmpty()) {
                                    Text(
                                        text = "Subtopics: ${topic.subtopics.joinToString(" • ")}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                }
                                Text(text = topic.explanation, style = MaterialTheme.typography.bodyMedium)
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Text(
                                        text = "Example: ${topic.example}",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(onClick = { onSpeakText("${topic.title}. ${topic.explanation}. Example: ${topic.example}") }) {
                                        Text("Read Aloud")
                                    }
                                    TextButton(onClick = { onAskAiTeacher("Teach me '${topic.title}' from ${chapter.title} step by step with an easy example.") }) {
                                        Text("Ask AI Teacher")
                                    }
                                }
                            }
                        }
                    }

                    ChapterSectionTab.FORMULAS -> {
                        item {
                            SectionCard(title = "Important Definitions") {
                                if (chapter.importantDefinitions.isEmpty()) {
                                    Text("No definitions listed for this unit.", style = MaterialTheme.typography.bodySmall)
                                } else {
                                    chapter.importantDefinitions.forEach { defText ->
                                        Text("• $defText", style = MaterialTheme.typography.bodyMedium)
                                        Spacer(modifier = Modifier.height(6.dp))
                                    }
                                }
                            }
                        }
                        item {
                            SectionCard(title = "Important Formulas & Key Rules") {
                                if (chapter.importantFormulas.isEmpty()) {
                                    Text("Concept & grammar rules focus—check Revision Notes.", style = MaterialTheme.typography.bodySmall)
                                } else {
                                    chapter.importantFormulas.forEach { formula ->
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                            shape = MaterialTheme.shapes.small
                                        ) {
                                            Text(
                                                text = formula,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    ChapterSectionTab.SOLUTIONS -> {
                        item {
                            SectionCard(title = "Solved Examples") {
                                if (chapter.solvedExamples.isEmpty()) {
                                    Text("Tap 'Ask AI Teacher' below for custom solved examples.", style = MaterialTheme.typography.bodySmall)
                                } else {
                                    chapter.solvedExamples.forEach { qa ->
                                        Text("Q: ${qa.question}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(qa.stepByStepSolution, style = MaterialTheme.typography.bodyMedium)
                                        Spacer(modifier = Modifier.height(10.dp))
                                    }
                                }
                            }
                        }
                        item {
                            SectionCard(title = "NCERT Exercise Solutions") {
                                if (chapter.ncertSolutions.isEmpty()) {
                                    Text("Use AI Teacher to solve any specific exercise question step by step.", style = MaterialTheme.typography.bodySmall)
                                } else {
                                    chapter.ncertSolutions.forEach { qa ->
                                        Text("Exercise Q: ${qa.question}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(qa.stepByStepSolution, style = MaterialTheme.typography.bodyMedium)
                                        Spacer(modifier = Modifier.height(10.dp))
                                    }
                                }
                            }
                        }
                    }

                    ChapterSectionTab.NOTES_PRACTICE -> {
                        item {
                            SectionCard(title = "Quick Revision Notes") {
                                Text(text = chapter.revisionNotes, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        item {
                            SectionCard(title = "Important CBSE Exam Questions") {
                                chapter.importantQuestions.forEachIndexed { i, q ->
                                    Text("${i + 1}. $q", style = MaterialTheme.typography.bodyMedium)
                                    Spacer(modifier = Modifier.height(6.dp))
                                }
                            }
                        }
                        item {
                            SectionCard(title = "Practice Questions") {
                                chapter.practiceQuestions.forEachIndexed { i, q ->
                                    Text("${i + 1}. $q", style = MaterialTheme.typography.bodyMedium)
                                    Spacer(modifier = Modifier.height(6.dp))
                                }
                            }
                        }
                    }
                }

                // Bottom Action Bar inside scrollable content
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    onAskAiTeacher("Explain Class ${chapter.classLevel} ${chapter.subject.displayName} chapter '${chapter.title}' in simple steps and quiz me on one concept.")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chapter_ask_ai_button")
                            ) {
                                Icon(Icons.Default.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("AI Teacher")
                            }
                            OutlinedButton(
                                onClick = onTakeChapterMockTest,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chapter_mock_test_button")
                            ) {
                                Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Chapter Test")
                            }
                        }
                        OutlinedButton(
                            onClick = { showAddNoteDialog = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.AutoMirrored.Filled.NoteAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save Personal Study Note")
                        }
                    }
                }
            }
        }
    }

    if (showAddNoteDialog) {
        var noteTitle by remember { mutableStateOf("${chapter.title} Notes") }
        var noteBody by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddNoteDialog = false },
            title = { Text("Add Study Note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = noteTitle,
                        onValueChange = { noteTitle = it },
                        label = { Text("Title") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = noteBody,
                        onValueChange = { noteBody = it },
                        label = { Text("Key points / formulas") },
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (noteBody.isNotBlank()) {
                            onSaveNote(noteTitle, noteBody)
                            showAddNoteDialog = false
                        }
                    }
                ) {
                    Text("Save Note")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddNoteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}
