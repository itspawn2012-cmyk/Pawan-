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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.NcertChapter
import com.example.data.model.NcertSubject
import com.example.data.model.SocialScienceDiscipline
import com.example.ui.components.subjectColor
import com.example.ui.components.subjectIcon
import com.example.ui.theme.SuccessGreen

@Composable
fun ClassesScreen(
    classLevel: Int,
    chapters: List<NcertChapter>,
    completedChapterIds: List<String>,
    bookmarkedChapterIds: Set<String>,
    onSwitchClass: (Int) -> Unit,
    onOpenChapter: (NcertChapter) -> Unit,
    onToggleComplete: (String) -> Unit,
    onToggleBookmark: (NcertChapter) -> Unit
) {
    var selectedSubject by remember { mutableStateOf(NcertSubject.MATHEMATICS) }
    var selectedSstDiscipline by remember { mutableStateOf<SocialScienceDiscipline?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredChapters = remember(chapters, selectedSubject, selectedSstDiscipline, searchQuery) {
        chapters.filter { ch ->
            val matchSubject = ch.subject == selectedSubject
            val matchSst = if (selectedSubject == NcertSubject.SOCIAL_SCIENCE && selectedSstDiscipline != null) {
                ch.discipline == selectedSstDiscipline
            } else true
            val matchSearch = searchQuery.isBlank() ||
                ch.title.contains(searchQuery, ignoreCase = true) ||
                ch.topics.any { it.title.contains(searchQuery, ignoreCase = true) }
            matchSubject && matchSst && matchSearch
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Class $classLevel NCERT Syllabus",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(9, 10).forEach { cls ->
                        FilterChip(
                            selected = classLevel == cls,
                            onClick = { onSwitchClass(cls) },
                            label = { Text("Class $cls") }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("syllabus_search_input"),
                placeholder = { Text("Search NCERT chapters or topics...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.medium
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(NcertSubject.entries) { subject ->
                    FilterChip(
                        selected = selectedSubject == subject,
                        onClick = {
                            selectedSubject = subject
                            if (subject != NcertSubject.SOCIAL_SCIENCE) selectedSstDiscipline = null
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = subjectIcon(subject),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        label = { Text(subject.displayName) }
                    )
                }
            }

            if (selectedSubject == NcertSubject.SOCIAL_SCIENCE) {
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedSstDiscipline == null,
                            onClick = { selectedSstDiscipline = null },
                            label = { Text("All SST") }
                        )
                    }
                    items(
                        listOf(
                            SocialScienceDiscipline.HISTORY,
                            SocialScienceDiscipline.GEOGRAPHY,
                            SocialScienceDiscipline.POLITICAL_SCIENCE,
                            SocialScienceDiscipline.ECONOMICS
                        )
                    ) { disc ->
                        FilterChip(
                            selected = selectedSstDiscipline == disc,
                            onClick = { selectedSstDiscipline = disc },
                            label = { Text(disc.displayName) }
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredChapters, key = { it.id }) { chapter ->
                val isCompleted = chapter.id in completedChapterIds
                val isBookmarked = chapter.id in bookmarkedChapterIds
                val tint = subjectColor(chapter.subject)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenChapter(chapter) }
                        .testTag("chapter_card_${chapter.id}"),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = tint.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "Ch ${chapter.chapterNumber}",
                                style = MaterialTheme.typography.titleSmall,
                                color = tint,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = chapter.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (chapter.isAdminUpdated) {
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = "Updated syllabus",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            if (chapter.discipline != SocialScienceDiscipline.NONE) {
                                Text(
                                    text = chapter.discipline.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tint
                                )
                            }
                            Text(
                                text = chapter.introduction,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { onToggleBookmark(chapter) }) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark chapter",
                                tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onToggleComplete(chapter.id) }) {
                            Icon(
                                imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = if (isCompleted) "Completed" else "Mark chapter complete",
                                tint = if (isCompleted) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
