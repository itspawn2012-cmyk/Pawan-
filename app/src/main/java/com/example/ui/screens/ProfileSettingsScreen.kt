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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.LocalAppSettings
import com.example.data.model.StudentProfile
import com.example.data.model.StudyNote
import com.example.ui.theme.ThemeMode
import kotlin.math.roundToInt

@Composable
fun ProfileSettingsScreen(
    profile: StudentProfile,
    userEmail: String?,
    photoUrl: String?,
    localSettings: LocalAppSettings,
    savedNotes: List<StudyNote>,
    onUpdateProfile: (displayName: String, classLevel: Int, dailyGoal: Int, language: String) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetVoiceSpeed: (Float) -> Unit,
    onSetVoiceMuted: (Boolean) -> Unit,
    onDeleteNote: (String) -> Unit,
    onOpenAdminSyllabus: () -> Unit,
    onSignOut: () -> Unit
) {
    var nameField by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var classField by remember(profile.classLevel) { mutableStateOf(profile.classLevel) }
    var goalSlider by remember(profile.dailyGoalMinutes) { mutableFloatStateOf(profile.dailyGoalMinutes.toFloat()) }
    var langField by remember(profile.preferredLanguage) { mutableStateOf(profile.preferredLanguage) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Header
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
                    if (!photoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = photoUrl,
                            contentDescription = "Student profile photo",
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(64.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Student avatar",
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(profile.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (!userEmail.isNullOrBlank()) {
                            Text(userEmail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = "Class ${profile.classLevel} • ${profile.streakDays} day streak",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Student Academic Settings
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Student Profile & Study Goal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = nameField,
                        onValueChange = { nameField = it },
                        label = { Text("Student Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Text("Class", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(9, 10).forEach { cls ->
                            FilterChip(
                                selected = classField == cls,
                                onClick = { classField = cls },
                                label = { Text("Class $cls") }
                            )
                        }
                    }
                    Text("AI Teacher Language", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("English", "Hindi", "Hinglish").forEach { lang ->
                            FilterChip(
                                selected = langField == lang,
                                onClick = { langField = lang },
                                label = { Text(lang) }
                            )
                        }
                    }
                    Text(
                        text = "Daily Study Goal: ${goalSlider.roundToInt()} minutes",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Slider(
                        value = goalSlider,
                        onValueChange = { goalSlider = it },
                        valueRange = 15f..180f,
                        steps = 10
                    )
                    Button(
                        onClick = {
                            onUpdateProfile(nameField, classField, goalSlider.roundToInt(), langField)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_profile_button")
                    ) {
                        Text("Save Student Settings")
                    }
                }
            }
        }

        // Theme & Voice Preferences
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Appearance & Voice Assistant", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Theme Mode", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = localSettings.themeMode == mode,
                                onClick = { onSetThemeMode(mode) },
                                label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Mute AI Teacher Voice", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = localSettings.voiceMuted,
                            onCheckedChange = onSetVoiceMuted
                        )
                    }
                    Text("Voice Speed: ${String.format("%.2fx", localSettings.voiceSpeed)}", style = MaterialTheme.typography.labelLarge)
                    Slider(
                        value = localSettings.voiceSpeed,
                        onValueChange = onSetVoiceSpeed,
                        valueRange = 0.75f..1.5f,
                        steps = 2
                    )
                }
            }
        }

        // Admin Syllabus Manager Button
        item {
            OutlinedButton(
                onClick = onOpenAdminSyllabus,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_admin_syllabus_button")
            ) {
                Icon(Icons.Default.AdminPanelSettings, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Admin NCERT Syllabus Manager")
            }
        }

        // Saved Notes & Bookmarks
        item {
            Text(
                text = "Saved Notes & Bookmarks (${savedNotes.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (savedNotes.isEmpty()) {
            item {
                Card(shape = MaterialTheme.shapes.medium) {
                    Text(
                        text = "Bookmark chapters or save AI teacher explanations to review them here.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(savedNotes, key = { it.id }) { note ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${note.subject} • ${note.noteType}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(note.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = note.content,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 4,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteNote(note.id) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete saved note")
                        }
                    }
                }
            }
        }

        // Sign Out
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sign_out_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                )
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out")
            }
        }
    }
}
