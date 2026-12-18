package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.NcertChapter
import com.example.data.model.NcertSubject
import com.example.data.model.StudentProfile
import com.example.data.model.TestAttempt
import com.example.ui.components.AccuracyRingChart
import com.example.ui.components.AttemptTrendBarChart
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.SubjectMasteryBarChart
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProgressScreen(
    profile: StudentProfile,
    chapters: List<NcertChapter>,
    testAttempts: List<TestAttempt>
) {
    val totalCorrect = testAttempts.sumOf { it.correctCount }
    val totalAttempted = testAttempts.sumOf { it.correctCount + it.incorrectCount }
    val overallAccuracy = if (totalAttempted > 0) {
        (totalCorrect.toFloat() / totalAttempted.toFloat()) * 100f
    } else if (testAttempts.isNotEmpty()) {
        testAttempts.map { it.percentage }.average().toFloat()
    } else {
        0f
    }

    val subjectProgressList = remember(chapters, profile.completedChapterIds, testAttempts) {
        NcertSubject.entries.map { subject ->
            val subjChapters = chapters.filter { it.subject == subject }
            val completedInSubj = subjChapters.count { it.id in profile.completedChapterIds }
            val chapterPct = if (subjChapters.isNotEmpty()) {
                (completedInSubj.toFloat() / subjChapters.size.toFloat()) * 100f
            } else 0f
            val subjTests = testAttempts.filter { it.subject.equals(subject.displayName, ignoreCase = true) }
            val testPct = if (subjTests.isNotEmpty()) subjTests.map { it.percentage }.average().toFloat() else chapterPct
            val combined = if (subjTests.isNotEmpty()) (chapterPct * 0.4f + testPct * 0.6f) else chapterPct
            subject to combined
        }
    }

    val trendScores = remember(testAttempts) {
        testAttempts.take(6).reversed().mapIndexed { idx, attempt ->
            "T${idx + 1}" to attempt.percentage.toFloat()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "My Learning Analytics",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Class ${profile.classLevel} accuracy, chapter completion & CBSE test trends",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Top Summary Row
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
                        percentage = overallAccuracy,
                        label = "Accuracy"
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        KpiMetricCard(
                            title = "Total Study Time",
                            value = "${profile.totalStudyMinutes} min",
                            subtitle = "Daily goal: ${profile.dailyGoalMinutes} min",
                            icon = Icons.Default.Schedule,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        KpiMetricCard(
                            title = "Learning Streak",
                            value = "${profile.streakDays} Days",
                            subtitle = "${profile.completedChapterIds.size} chapters completed",
                            icon = Icons.Default.LocalFireDepartment,
                            tint = WarningAmber
                        )
                    }
                }
            }
        }

        // Subject-wise Performance
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Subject-wise Mastery & Chapter Progress",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SubjectMasteryBarChart(subjectPercentages = subjectProgressList)
                }
            }
        }

        // Test Score Trend
        if (trendScores.isNotEmpty()) {
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Recent Mock Test Score Trend",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        AttemptTrendBarChart(scores = trendScores)
                    }
                }
            }
        }

        // Strong and Weak Topics
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Strong & Weak Topics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Strong Topics", style = MaterialTheme.typography.labelLarge, color = SuccessGreen)
                    if (profile.strongTopics.isEmpty()) {
                        Text("Complete a mock test to discover your strongest NCERT topics!", style = MaterialTheme.typography.bodySmall)
                    } else {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            profile.strongTopics.forEach { topic ->
                                AssistChip(onClick = {}, label = { Text(topic) })
                            }
                        }
                    }
                    Text("Needs Revision (Weak Topics)", style = MaterialTheme.typography.labelLarge, color = ErrorRed)
                    if (profile.weakTopics.isEmpty()) {
                        Text("No weak topics flagged yet.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            profile.weakTopics.forEach { topic ->
                                AssistChip(onClick = {}, label = { Text(topic) })
                            }
                        }
                    }
                }
            }
        }

        // Mock Test History
        item {
            Text(
                text = "Mock Test History (${testAttempts.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (testAttempts.isEmpty()) {
            item {
                Card(shape = MaterialTheme.shapes.medium) {
                    Text(
                        text = "No mock tests attempted yet. Head to Mock Tests to take your first CBSE quiz!",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(testAttempts, key = { it.id }) { attempt ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(attempt.testTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${attempt.subject} • Class ${attempt.classLevel} • ${attempt.correctCount}✓ / ${attempt.incorrectCount}✗",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${attempt.percentage.toInt()}%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (attempt.percentage >= 70.0) SuccessGreen else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
