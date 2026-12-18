package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.DifficultyLevel
import com.example.data.model.MockTestResult
import com.example.data.model.NcertChapter
import com.example.data.model.NcertSubject
import com.example.data.model.QuestionType
import com.example.data.model.TestCategory
import com.example.ui.components.AccuracyRingChart
import com.example.ui.components.ErrorRetryCard
import com.example.ui.components.LoadingStateCard
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.MockTestConfig
import com.example.ui.viewmodel.MockTestUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MockTestsScreen(
    classLevel: Int,
    chapters: List<NcertChapter>,
    testState: MockTestUiState,
    onStartTest: (MockTestConfig) -> Unit,
    onAnswerQuestion: (questionId: String, answer: String) -> Unit,
    onNavigateQuestion: (Int) -> Unit,
    onSubmitTest: () -> Unit,
    onResetTest: () -> Unit
) {
    when (testState) {
        is MockTestUiState.Setup -> {
            var selectedCategory by remember { mutableStateOf(TestCategory.CHAPTER_WISE) }
            var selectedSubject by remember { mutableStateOf(NcertSubject.MATHEMATICS) }
            var selectedDifficulty by remember { mutableStateOf(DifficultyLevel.MEDIUM) }
            val subjectChapters = remember(chapters, selectedSubject) {
                chapters.filter { it.subject == selectedSubject }
            }
            var selectedChapter by remember(subjectChapters) { mutableStateOf(subjectChapters.firstOrNull()) }
            val selectedTypes = remember {
                mutableStateListOf(
                    QuestionType.MCQ,
                    QuestionType.ASSERTION_REASON,
                    QuestionType.SHORT_ANSWER,
                    QuestionType.NUMERICAL
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text(
                        text = "AI Mock Test Studio (Class $classLevel)",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "CBSE-pattern tests generated fresh from latest rationalized NCERT chapters",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                item {
                    Text("Test Category", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TestCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat.label) }
                            )
                        }
                    }
                }

                item {
                    Text("Subject", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(NcertSubject.entries) { subj ->
                            FilterChip(
                                selected = selectedSubject == subj,
                                onClick = { selectedSubject = subj },
                                label = { Text(subj.displayName) }
                            )
                        }
                    }
                }

                if (selectedCategory == TestCategory.CHAPTER_WISE || selectedCategory == TestCategory.NCERT_BASED) {
                    item {
                        Text("Focus Chapter", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(subjectChapters, key = { it.id }) { ch ->
                                FilterChip(
                                    selected = selectedChapter?.id == ch.id,
                                    onClick = { selectedChapter = ch },
                                    label = { Text("Ch ${ch.chapterNumber}: ${ch.title}") }
                                )
                            }
                        }
                    }
                }

                item {
                    Text("Difficulty Level", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DifficultyLevel.entries.forEach { diff ->
                            FilterChip(
                                selected = selectedDifficulty == diff,
                                onClick = { selectedDifficulty = diff },
                                label = { Text(diff.label) }
                            )
                        }
                    }
                }

                item {
                    Text("Question Formats (All 8 CBSE Types Supported)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QuestionType.entries.forEach { qType ->
                            val isSelected = qType in selectedTypes
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    if (isSelected && selectedTypes.size > 1) {
                                        selectedTypes.remove(qType)
                                    } else if (!isSelected) {
                                        selectedTypes.add(qType)
                                    }
                                },
                                label = { Text(qType.label) }
                            )
                        }
                    }
                }

                item {
                    Button(
                        onClick = {
                            val chTitle = if (selectedCategory == TestCategory.FULL_SYLLABUS || selectedCategory == TestCategory.CBSE_SAMPLE) {
                                "Full Class $classLevel ${selectedSubject.displayName} Syllabus"
                            } else {
                                selectedChapter?.title ?: selectedSubject.displayName
                            }
                            onStartTest(
                                MockTestConfig(
                                    classLevel = classLevel,
                                    subject = selectedSubject,
                                    category = selectedCategory,
                                    chapterId = selectedChapter?.id.orEmpty(),
                                    chapterTitle = chTitle,
                                    difficulty = selectedDifficulty,
                                    selectedTypes = selectedTypes.toList(),
                                    questionCount = 6
                                )
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("start_mock_test_button")
                    ) {
                        Icon(Icons.Default.Quiz, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Generate & Start AI Mock Test")
                    }
                }
            }
        }

        is MockTestUiState.Generating -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center
            ) {
                LoadingStateCard(label = "Generating CBSE questions for ${testState.title}...")
            }
        }

        is MockTestUiState.Evaluating -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center
            ) {
                LoadingStateCard(label = "Acharya AI is grading your answers & finding weak topics...")
            }
        }

        is MockTestUiState.Error -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center
            ) {
                ErrorRetryCard(message = testState.message, onRetry = onResetTest)
            }
        }

        is MockTestUiState.InProgress -> {
            val q = testState.questions[testState.currentIndex]
            val currentAns = testState.answers[q.id].orEmpty()
            val mins = testState.elapsedSeconds / 60
            val secs = testState.elapsedSeconds % 60

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Question ${testState.currentIndex + 1} / ${testState.questions.size}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(String.format("%02d:%02d", mins, secs), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    itemsIndexed(testState.questions) { idx, item ->
                        val answered = !testState.answers[item.id].isNullOrBlank()
                        FilterChip(
                            selected = idx == testState.currentIndex,
                            onClick = { onNavigateQuestion(idx) },
                            label = { Text(if (answered) "${idx + 1} ✓" else "${idx + 1}") }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(modifier = Modifier.weight(1f)) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${q.questionType.label} • ${q.topicTag}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${q.marks} Mark${if (q.marks > 1) "s" else ""}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(text = q.prompt, style = MaterialTheme.typography.titleMedium)

                                if (q.options.isNotEmpty()) {
                                    q.options.forEach { opt ->
                                        val selected = currentAns == opt
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onAnswerQuestion(q.id, opt) },
                                            shape = MaterialTheme.shapes.medium,
                                            border = BorderStroke(
                                                1.5.dp,
                                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                            ),
                                            color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                            else MaterialTheme.colorScheme.surface
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                RadioButton(
                                                    selected = selected,
                                                    onClick = { onAnswerQuestion(q.id, opt) }
                                                )
                                                Text(text = opt, style = MaterialTheme.typography.bodyMedium)
                                            }
                                        }
                                    }
                                } else {
                                    OutlinedTextField(
                                        value = currentAns,
                                        onValueChange = { onAnswerQuestion(q.id, it) },
                                        modifier = Modifier.fillMaxWidth(),
                                        label = { Text("Write your answer / steps") },
                                        minLines = 3
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onNavigateQuestion(testState.currentIndex - 1) },
                        enabled = testState.currentIndex > 0,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Previous")
                    }
                    if (testState.currentIndex < testState.questions.lastIndex) {
                        Button(
                            onClick = { onNavigateQuestion(testState.currentIndex + 1) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Next")
                        }
                    } else {
                        Button(
                            onClick = onSubmitTest,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("submit_mock_test_button")
                        ) {
                            Text("Submit Test")
                        }
                    }
                }
            }
        }

        is MockTestUiState.Completed -> {
            MockTestScorecard(
                result = testState.result,
                onRetakeNew = onResetTest
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MockTestScorecard(
    result: MockTestResult,
    onRetakeNew: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AccuracyRingChart(
                        percentage = result.percentage.toFloat(),
                        label = "Score"
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(result.testTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Marks: ${result.obtainedMarks} / ${result.totalMarks}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Correct: ${result.correctCount} • Incorrect: ${result.incorrectCount}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("AI Examiner Feedback", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(result.overallFeedback, style = MaterialTheme.typography.bodyMedium)
                    if (result.weakTopics.isNotEmpty()) {
                        Text(
                            text = "Weak Topics to Revise: ${result.weakTopics.joinToString(", ")}",
                            style = MaterialTheme.typography.labelLarge,
                            color = ErrorRed
                        )
                    }
                    if (result.suggestedChapters.isNotEmpty()) {
                        Text(
                            text = "Suggested Revision Chapters: ${result.suggestedChapters.joinToString(", ")}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        itemsIndexed(result.evaluations) { idx, eval ->
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Q${idx + 1} (${eval.question.questionType.label})", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (eval.isCorrect) Icons.Default.CheckCircle else Icons.Default.Close,
                                contentDescription = null,
                                tint = if (eval.isCorrect) SuccessGreen else ErrorRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${eval.marksAwarded}/${eval.question.marks}", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    Text(eval.question.prompt, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text("Your Answer: ${eval.studentAnswer.ifBlank { "(Skipped)" }}", style = MaterialTheme.typography.bodySmall)
                    Text("Model Answer: ${eval.question.correctAnswer}", style = MaterialTheme.typography.bodySmall, color = SuccessGreen)
                    Text("Explanation: ${eval.question.explanation}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item {
            Button(
                onClick = onRetakeNew,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("new_mock_test_button")
            ) {
                Text("Take Another Mock Test")
            }
        }
    }
}
