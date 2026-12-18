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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.OutlinedButton
import com.example.ui.components.ErrorRetryCard
import com.example.ui.components.LoadingStateCard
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
import com.example.data.model.AdminSyllabusChapter
import com.example.data.model.NcertSubject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminSyllabusScreen(
    adminChapters: List<AdminSyllabusChapter>,
    isOnline: Boolean,
    isFetchingFromWeb: Boolean,
    fetchError: String?,
    onFetchChapterFromInternet: (
        classLevel: Int,
        subject: String,
        subDiscipline: String,
        chapterNumber: Int,
        topicHint: String,
        onDraftReady: (AdminSyllabusChapter) -> Unit
    ) -> Unit,
    onUpsertChapter: (AdminSyllabusChapter) -> Unit,
    onDeleteChapter: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var classLevel by remember { mutableStateOf(10) }
    var selectedSubject by remember { mutableStateOf(NcertSubject.SCIENCE) }
    var subDiscipline by remember { mutableStateOf("") }
    var chapterNumStr by remember { mutableStateOf("1") }
    var title by remember { mutableStateOf("") }
    var intro by remember { mutableStateOf("") }
    var topicsSummary by remember { mutableStateOf("") }
    var formulasText by remember { mutableStateOf("") }
    var definitionsText by remember { mutableStateOf("") }
    var revisionNotes by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin NCERT Syllabus Editor", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to profile")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = "Administrators can publish or update NCERT syllabus chapters here whenever CBSE/NCERT revises textbooks. Published chapters sync live to all students.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Publish / Update NCERT Chapter", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(9, 10).forEach { cls ->
                                FilterChip(
                                    selected = classLevel == cls,
                                    onClick = { classLevel = cls },
                                    label = { Text("Class $cls") }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                NcertSubject.MATHEMATICS,
                                NcertSubject.SCIENCE,
                                NcertSubject.SOCIAL_SCIENCE
                            ).forEach { subj ->
                                FilterChip(
                                    selected = selectedSubject == subj,
                                    onClick = { selectedSubject = subj },
                                    label = { Text(subj.shortLabel) }
                                )
                            }
                        }
                        if (selectedSubject == NcertSubject.SOCIAL_SCIENCE) {
                            OutlinedTextField(
                                value = subDiscipline,
                                onValueChange = { subDiscipline = it },
                                label = { Text("Sub-discipline (History / Geography / Political Science / Economics)") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = chapterNumStr,
                                onValueChange = { chapterNumStr = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Ch #") },
                                modifier = Modifier.weight(0.3f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = title,
                                onValueChange = { title = it },
                                label = { Text("Official NCERT Chapter Title") },
                                modifier = Modifier.weight(0.7f),
                                singleLine = true
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                onFetchChapterFromInternet(
                                    classLevel,
                                    selectedSubject.displayName,
                                    subDiscipline,
                                    chapterNumStr.toIntOrNull() ?: 1,
                                    title
                                ) { draft ->
                                    title = draft.title
                                    intro = draft.introduction
                                    topicsSummary = draft.topicsSummary
                                    formulasText = draft.importantFormulas.joinToString("\n")
                                    definitionsText = draft.importantDefinitions.joinToString("\n")
                                    revisionNotes = draft.revisionNotes
                                }
                            },
                            enabled = isOnline && !isFetchingFromWeb,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("fetch_chapter_web_button")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isOnline) "Auto-Fill Latest NCERT Info via Gemini Internet" else "Connect to Internet to Auto-Fill")
                        }
                        if (isFetchingFromWeb) {
                            LoadingStateCard(label = "Searching official NCERT syllabus via Gemini...")
                        }
                        if (fetchError != null) {
                            ErrorRetryCard(message = fetchError)
                        }
                        OutlinedTextField(
                            value = intro,
                            onValueChange = { intro = it },
                            label = { Text("Chapter Introduction") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )
                        OutlinedTextField(
                            value = topicsSummary,
                            onValueChange = { topicsSummary = it },
                            label = { Text("Latest Rationalized Topics & Explanation") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )
                        OutlinedTextField(
                            value = formulasText,
                            onValueChange = { formulasText = it },
                            label = { Text("Formulas (one per line)") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )
                        OutlinedTextField(
                            value = definitionsText,
                            onValueChange = { definitionsText = it },
                            label = { Text("Definitions (one per line)") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )
                        OutlinedTextField(
                            value = revisionNotes,
                            onValueChange = { revisionNotes = it },
                            label = { Text("Revision Notes") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )
                        Button(
                            onClick = {
                                if (title.isNotBlank() && intro.isNotBlank()) {
                                    onUpsertChapter(
                                        AdminSyllabusChapter(
                                            classLevel = classLevel,
                                            subject = selectedSubject.displayName,
                                            subDiscipline = subDiscipline,
                                            chapterNumber = chapterNumStr.toIntOrNull() ?: 1,
                                            title = title,
                                            introduction = intro,
                                            topicsSummary = topicsSummary,
                                            importantFormulas = formulasText.lines().map { it.trim() }.filter { it.isNotEmpty() },
                                            importantDefinitions = definitionsText.lines().map { it.trim() }.filter { it.isNotEmpty() },
                                            revisionNotes = revisionNotes,
                                            latestNcert = true
                                        )
                                    )
                                    title = ""
                                    intro = ""
                                    topicsSummary = ""
                                    formulasText = ""
                                    definitionsText = ""
                                    revisionNotes = ""
                                }
                            },
                            enabled = title.isNotBlank() && intro.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("publish_admin_chapter_button")
                        ) {
                            Text("Publish NCERT Update")
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Published Syllabus Updates (${adminChapters.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            items(adminChapters, key = { it.id }) { ch ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Class ${ch.classLevel} • ${ch.subject} • Ch ${ch.chapterNumber}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(ch.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(ch.introduction, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                        }
                        IconButton(onClick = { onDeleteChapter(ch.id) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete published syllabus chapter")
                        }
                    }
                }
            }
        }
    }
}
