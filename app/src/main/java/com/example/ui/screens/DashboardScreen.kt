package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.NcertChapter
import com.example.data.model.StudentProfile
import com.example.data.model.TestAttempt
import com.example.ui.components.ErrorRetryCard
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.LoadingStateCard
import com.example.ui.components.subjectColor
import com.example.ui.components.subjectIcon
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.LiveCurriculumUpdateState
import com.example.ui.viewmodel.StudyTab

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    profile: StudentProfile,
    chapters: List<NcertChapter>,
    lastChapterId: String,
    testAttempts: List<TestAttempt>,
    isOnline: Boolean,
    liveUpdatesState: LiveCurriculumUpdateState,
    onFetchLiveUpdates: () -> Unit,
    onSwitchClass: (Int) -> Unit,
    onOpenChapter: (NcertChapter) -> Unit,
    onNavigateTab: (StudyTab) -> Unit,
    onAskAiLesson: (NcertChapter) -> Unit
) {
    val uriHandler = LocalUriHandler.current
    val completedCount = chapters.count { it.id in profile.completedChapterIds }
    val totalChapters = chapters.size.coerceAtLeast(1)
    val avgScore = if (testAttempts.isNotEmpty()) {
        testAttempts.map { it.percentage }.average().toInt()
    } else 0

    val continueChapter = chapters.firstOrNull { it.id == lastChapterId }
        ?: chapters.firstOrNull { it.id !in profile.completedChapterIds }
        ?: chapters.firstOrNull()

    val recommendedChapters = if (profile.weakTopics.isNotEmpty()) {
        chapters.filter { ch ->
            profile.weakTopics.any { weak ->
                ch.title.contains(weak, ignoreCase = true) ||
                    ch.topics.any { it.title.contains(weak, ignoreCase = true) }
            }
        }.ifEmpty { chapters.filter { it.id !in profile.completedChapterIds } }.take(4)
    } else {
        chapters.filter { it.id !in profile.completedChapterIds }.take(4)
    }

    val dailyProgress = (profile.totalStudyMinutes.coerceAtMost(profile.dailyGoalMinutes).toFloat() /
        profile.dailyGoalMinutes.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Header & Class Switcher
        item {
            Card(
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_study_1797598385030),
                            contentDescription = "Study AI banner",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            BrandIndigo.copy(alpha = 0.25f),
                                            BrandViolet.copy(alpha = 0.88f)
                                        )
                                    )
                                )
                                .padding(16.dp)
                        ) {
                            Column(modifier = Modifier.align(Alignment.BottomStart)) {
                                Text(
                                    text = "Welcome back, ${profile.displayName.substringBefore(" ")}!",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "CBSE Class ${profile.classLevel} • Latest Rationalized NCERT",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Active Class",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        SingleChoiceSegmentedButtonRow {
                            listOf(9, 10).forEachIndexed { idx, cls ->
                                SegmentedButton(
                                    selected = profile.classLevel == cls,
                                    onClick = { onSwitchClass(cls) },
                                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = 2),
                                    modifier = Modifier.testTag("class_${cls}_switch")
                                ) {
                                    Text("Class $cls")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Daily Study Goal Banner
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = WarningAmber
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Daily Study Goal • ${profile.dailyGoalMinutes} min/day",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = "${profile.streakDays}d Streak",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { dailyProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${profile.totalStudyMinutes} total study minutes logged • Keep learning daily!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        // Live Internet CBSE & NCERT Updates via Gemini Search Grounding
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Public,
                                contentDescription = null,
                                tint = if (isOnline) SuccessGreen else WarningAmber
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Live CBSE & NCERT Updates",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isOnline) "Connected • Gemini Live Web Sync" else "Offline • Reconnect to sync updates",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = onFetchLiveUpdates,
                            enabled = isOnline && liveUpdatesState !is LiveCurriculumUpdateState.Loading,
                            modifier = Modifier.testTag("fetch_live_updates_button")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (liveUpdatesState is LiveCurriculumUpdateState.Success) "Refresh" else "Check Now")
                        }
                    }

                    when (liveUpdatesState) {
                        is LiveCurriculumUpdateState.Idle -> {
                            Text(
                                text = "Tap 'Check Now' anytime to ask Gemini to search the internet for the latest Class ${profile.classLevel} CBSE circulars, sample papers & NCERT syllabus updates.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        is LiveCurriculumUpdateState.Loading -> {
                            LoadingStateCard(label = "Searching live CBSE & NCERT web sources...")
                        }
                        is LiveCurriculumUpdateState.Error -> {
                            ErrorRetryCard(message = liveUpdatesState.message, onRetry = onFetchLiveUpdates)
                        }
                        is LiveCurriculumUpdateState.Success -> {
                            Text(
                                text = "Updated ${liveUpdatesState.updatedAtLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SuccessGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = liveUpdatesState.summary,
                                style = MaterialTheme.typography.bodySmall
                            )
                            if (liveUpdatesState.sources.isNotEmpty()) {
                                androidx.compose.foundation.layout.FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    liveUpdatesState.sources.forEach { src ->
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

        // KPI 2x2 Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiMetricCard(
                        title = "Study Time",
                        value = "${profile.totalStudyMinutes} min",
                        subtitle = "${profile.streakDays} day streak",
                        icon = Icons.Default.Schedule,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    KpiMetricCard(
                        title = "Completed",
                        value = "$completedCount / $totalChapters",
                        subtitle = "Class ${profile.classLevel} chapters",
                        icon = Icons.Default.CheckCircle,
                        tint = SuccessGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiMetricCard(
                        title = "Test Score Avg",
                        value = if (testAttempts.isEmpty()) "—" else "$avgScore%",
                        subtitle = "${testAttempts.size} mock tests",
                        icon = Icons.AutoMirrored.Filled.TrendingUp,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                    KpiMetricCard(
                        title = "Weak Topics",
                        value = "${profile.weakTopics.size}",
                        subtitle = if (profile.weakTopics.isEmpty()) "On track!" else "AI revision ready",
                        icon = Icons.Default.AutoAwesome,
                        tint = WarningAmber,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Continue Learning Card
        if (continueChapter != null) {
            item {
                Text(
                    text = "Continue Learning",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenChapter(continueChapter) }
                        .testTag("continue_learning_card"),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = subjectColor(continueChapter.subject).copy(alpha = 0.15f)
                            ) {
                                Icon(
                                    imageVector = subjectIcon(continueChapter.subject),
                                    contentDescription = null,
                                    tint = subjectColor(continueChapter.subject),
                                    modifier = Modifier
                                        .padding(10.dp)
                                        .size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${continueChapter.subject.displayName} • Ch ${continueChapter.chapterNumber}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = subjectColor(continueChapter.subject)
                                )
                                Text(
                                    text = continueChapter.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = continueChapter.introduction,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onOpenChapter(continueChapter) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Open Chapter")
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            FilledTonalButton(
                                onClick = { onAskAiLesson(continueChapter) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("AI Teacher")
                            }
                        }
                    }
                }
            }
        }

        // Quick AI Tools Strip
        item {
            Text(
                text = "AI Learning Studio",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActionTile(
                    label = "AI Teacher",
                    icon = Icons.Default.RecordVoiceOver,
                    onClick = { onNavigateTab(StudyTab.AI_TEACHER) },
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    label = "Snap Doubt",
                    icon = Icons.Default.CameraAlt,
                    onClick = { onNavigateTab(StudyTab.DOUBT_SOLVER) },
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    label = "Mock Test",
                    icon = Icons.Default.Quiz,
                    onClick = { onNavigateTab(StudyTab.MOCK_TESTS) },
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    label = "Videos",
                    icon = Icons.Default.PlayCircle,
                    onClick = { onNavigateTab(StudyTab.VIDEO_LESSONS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // AI Recommended Lessons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recommended Lessons by AI",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.Default.School,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(recommendedChapters, key = { it.id }) { chapter ->
                    Card(
                        modifier = Modifier
                            .width(235.dp)
                            .clickable { onOpenChapter(chapter) },
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = subjectColor(chapter.subject).copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "${chapter.subject.shortLabel} • Ch ${chapter.chapterNumber}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = subjectColor(chapter.subject),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = chapter.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${chapter.topics.size} topics • ${chapter.importantFormulas.size} formulas",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
