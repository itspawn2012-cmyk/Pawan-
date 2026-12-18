package com.example.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.NcertSubject
import com.example.data.model.VideoLesson
import com.example.ui.components.AnimatedLessonCanvas
import com.example.ui.components.ErrorRetryCard
import com.example.ui.components.LoadingStateCard
import com.example.ui.components.subjectColor
import com.example.ui.components.subjectIcon
import kotlinx.coroutines.delay
import kotlin.math.abs

@Composable
fun VideoLessonsScreen(
    classLevel: Int,
    lessons: List<VideoLesson>,
    customAiLesson: VideoLesson?,
    isGeneratingVideo: Boolean,
    videoError: String?,
    onGenerateAiVideo: (NcertSubject, String) -> Unit,
    onSpeakNarration: (String, String) -> Unit,
    onStopNarration: () -> Unit
) {
    val allLessons = remember(lessons, customAiLesson) {
        if (customAiLesson != null) listOf(customAiLesson) + lessons else lessons
    }
    var selectedLesson by remember(allLessons) { mutableStateOf(allLessons.firstOrNull()) }
    var currentStep by remember(selectedLesson?.id) { mutableIntStateOf(0) }
    var isPlaying by remember(selectedLesson?.id) { mutableStateOf(false) }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var subtitleLang by remember { mutableStateOf("English") }

    var topicPrompt by remember { mutableStateOf("") }
    var selectedGenSubject by remember { mutableStateOf(NcertSubject.SCIENCE) }

    LaunchedEffect(customAiLesson?.id) {
        if (customAiLesson != null) {
            selectedLesson = customAiLesson
            currentStep = 0
            isPlaying = true
        }
    }

    val activeLesson = selectedLesson
    val activeSteps = if (activeLesson != null) {
        if (subtitleLang == "Hindi") activeLesson.stepsHi else activeLesson.stepsEn
    } else emptyList()

    LaunchedEffect(isPlaying, currentStep, activeLesson?.id, playbackSpeed, subtitleLang) {
        if (isPlaying && activeLesson != null && activeSteps.isNotEmpty()) {
            val safeStep = currentStep.coerceIn(0, activeSteps.lastIndex)
            onSpeakNarration(activeSteps[safeStep], subtitleLang)
            val stepDelay = (5500f / playbackSpeed).toLong().coerceIn(2500L, 8500L)
            delay(stepDelay)
            if (safeStep < activeSteps.lastIndex) {
                currentStep = safeStep + 1
            } else {
                isPlaying = false
            }
        } else if (!isPlaying) {
            onStopNarration()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Class $classLevel Visual Video Lessons",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Interactive animated NCERT explanations with English & Hindi voice subtitles",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Active Video Player Card
        if (activeLesson != null) {
            item {
                Card(
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${activeLesson.subject.displayName} • ${activeLesson.durationLabel}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = subjectColor(activeLesson.subject)
                                )
                                Text(
                                    text = activeLesson.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf("English", "Hindi").forEach { lang ->
                                    FilterChip(
                                        selected = subtitleLang == lang,
                                        onClick = { subtitleLang = lang },
                                        label = { Text(if (lang == "Hindi") "हिन्दी" else "EN") }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        AnimatedLessonCanvas(
                            visualType = activeLesson.visualType,
                            currentStep = currentStep,
                            isPlaying = isPlaying,
                            playbackSpeed = playbackSpeed,
                            keyFormula = activeLesson.keyFormula
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        if (activeSteps.isNotEmpty()) {
                            val safeIndex = currentStep.coerceIn(0, activeSteps.lastIndex)
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Step ${safeIndex + 1}/${activeSteps.size}: ${activeSteps[safeIndex]}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { (safeIndex + 1).toFloat() / activeSteps.size.toFloat() },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Playback Controls + Speed
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { if (currentStep > 0) currentStep-- },
                                    enabled = currentStep > 0
                                ) {
                                    Icon(Icons.Default.SkipPrevious, contentDescription = "Previous step")
                                }
                                IconButton(
                                    onClick = { isPlaying = !isPlaying },
                                    modifier = Modifier.testTag("video_play_pause_button")
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = if (isPlaying) "Pause lesson" else "Play lesson"
                                    )
                                }
                                IconButton(
                                    onClick = { if (currentStep < activeSteps.lastIndex) currentStep++ },
                                    enabled = currentStep < activeSteps.lastIndex
                                ) {
                                    Icon(Icons.Default.SkipNext, contentDescription = "Next step")
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf(0.75f to "0.75x", 1.0f to "1x", 1.25f to "1.25x", 1.5f to "1.5x").forEach { (spd, lbl) ->
                                    FilterChip(
                                        selected = abs(playbackSpeed - spd) < 0.05f,
                                        onClick = { playbackSpeed = spd },
                                        label = { Text(lbl, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // AI Custom Concept Lesson Generator
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Generate Custom AI Animated Lesson",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(NcertSubject.entries) { subj ->
                            FilterChip(
                                selected = selectedGenSubject == subj,
                                onClick = { selectedGenSubject = subj },
                                label = { Text(subj.shortLabel) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = topicPrompt,
                        onValueChange = { topicPrompt = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_video_topic_input"),
                        placeholder = { Text("e.g. Pythagoras Theorem, Carbon Compounds, Nationalism") },
                        singleLine = true
                    )
                    if (videoError != null) {
                        ErrorRetryCard(message = videoError)
                    }
                    if (isGeneratingVideo) {
                        LoadingStateCard(label = "Creating bilingual animated lesson...")
                    }
                    Button(
                        onClick = { onGenerateAiVideo(selectedGenSubject, topicPrompt) },
                        enabled = !isGeneratingVideo && topicPrompt.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("generate_ai_video_button")
                    ) {
                        Text("Create Interactive Lesson")
                    }
                }
            }
        }

        // Chapter-wise Video Library
        item {
            Text(
                text = "Chapter-wise Visual Library",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(allLessons, key = { it.id }) { lesson ->
            val isSelected = selectedLesson?.id == lesson.id
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        selectedLesson = lesson
                        currentStep = 0
                        isPlaying = true
                    },
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = subjectIcon(lesson.subject),
                        contentDescription = null,
                        tint = subjectColor(lesson.subject),
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(lesson.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${lesson.subject.displayName} • ${lesson.durationLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play ${lesson.title}",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
