package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.data.model.DoubtEntry
import com.example.data.model.NcertSubject
import com.example.ui.components.CompactTeacherDock
import com.example.ui.components.ErrorRetryCard
import com.example.ui.components.LoadingStateCard
import com.example.ui.components.rememberVoicePermissionRequester
import com.example.ui.viewmodel.TeacherAvatarMood
import java.io.File

@Composable
fun DoubtSolverScreen(
    classLevel: Int,
    preferredLanguage: String,
    solutionText: String,
    isSolving: Boolean,
    doubtError: String?,
    pastDoubts: List<DoubtEntry>,
    avatarMood: TeacherAvatarMood,
    isSpeaking: Boolean,
    isListening: Boolean,
    isMuted: Boolean,
    onSolveDoubt: (question: String, bitmap: Bitmap?, subject: NcertSubject) -> Unit,
    onVoiceQuestion: (onTranscribed: (String) -> Unit) -> Unit,
    onSpeakText: (String) -> Unit,
    onStopSpeaking: () -> Unit,
    onToggleMute: () -> Unit
) {
    val context = LocalContext.current
    var questionInput by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf(NcertSubject.MATHEMATICS) }
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }
    var permissionNotice by remember { mutableStateOf<String?>(null) }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedBitmap = decodeScaledBitmap(context, uri)
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = tempCameraUri
        if (success && uri != null) {
            selectedBitmap = decodeScaledBitmap(context, uri)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = createTempPhotoUri(context)
            tempCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            permissionNotice = "Camera permission is needed to photograph textbook questions."
        }
    }

    val requestVoicePermission = rememberVoicePermissionRequester(
        onPermissionGranted = {
            permissionNotice = null
            onVoiceQuestion { spoken ->
                questionInput = if (questionInput.isBlank()) spoken else "$questionInput $spoken"
            }
        },
        onPermissionDenied = {
            permissionNotice = "Microphone permission is needed for voice doubts."
        }
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "AI Doubt Solver (Class $classLevel)",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Type, speak, or snap a textbook / handwritten homework photo for step-by-step solutions",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            CompactTeacherDock(
                mood = avatarMood,
                subtitle = "Snap a question or ask aloud ($preferredLanguage)",
                isSpeaking = isSpeaking,
                isListening = isListening,
                isMuted = isMuted,
                onSpeakOrStop = {
                    if (isSpeaking) onStopSpeaking()
                    else if (solutionText.isNotBlank()) onSpeakText(solutionText)
                },
                onMicClick = requestVoicePermission,
                onToggleMute = onToggleMute
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(NcertSubject.entries) { subj ->
                    FilterChip(
                        selected = selectedSubject == subj,
                        onClick = { selectedSubject = subj },
                        label = { Text(subj.shortLabel) }
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = questionInput,
                onValueChange = { questionInput = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("doubt_question_input"),
                label = { Text("Type or speak your question") },
                minLines = 3,
                shape = MaterialTheme.shapes.large
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        galleryPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("doubt_gallery_button")
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Upload Image")
                }
                OutlinedButton(
                    onClick = {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) {
                            val uri = createTempPhotoUri(context)
                            tempCameraUri = uri
                            takePictureLauncher.launch(uri)
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("doubt_camera_button")
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Take Photo")
                }
                IconButton(
                    onClick = requestVoicePermission,
                    modifier = Modifier.testTag("doubt_voice_button")
                ) {
                    Icon(Icons.Default.Mic, contentDescription = "Speak doubt")
                }
            }
        }

        if (selectedBitmap != null) {
            item {
                Card(shape = MaterialTheme.shapes.large) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Attached Homework / Textbook Photo", style = MaterialTheme.typography.labelLarge)
                            IconButton(onClick = { selectedBitmap = null }) {
                                Icon(Icons.Default.Close, contentDescription = "Remove attached photo")
                            }
                        }
                        Image(
                            bitmap = selectedBitmap!!.asImageBitmap(),
                            contentDescription = "Uploaded doubt image",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(MaterialTheme.shapes.medium),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
            }
        }

        item {
            Button(
                onClick = { onSolveDoubt(questionInput, selectedBitmap, selectedSubject) },
                enabled = !isSolving && (questionInput.isNotBlank() || selectedBitmap != null),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("solve_doubt_button")
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Solve Step-by-Step with AI")
            }
        }

        val err = doubtError ?: permissionNotice
        if (err != null) {
            item { ErrorRetryCard(message = err) }
        }

        if (isSolving) {
            item { LoadingStateCard(label = "Reading question and writing NCERT step-by-step solution...") }
        }

        if (solutionText.isNotBlank()) {
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Step-by-Step Solution",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(onClick = { onSpeakText(solutionText) }) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Read solution aloud")
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = solutionText, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        if (pastDoubts.isNotEmpty()) {
            item {
                Text("Recent Solved Doubts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(pastDoubts.take(10), key = { it.id }) { item ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "${item.subject} • Class ${item.classLevel}${if (item.hasImage) " • Photo" else ""}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(item.questionText, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.solutionText,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 4,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

private fun createTempPhotoUri(context: Context): Uri {
    val dir = File(context.cacheDir, "doubt_photos").apply { mkdirs() }
    val file = File(dir, "doubt_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}

private fun decodeScaledBitmap(context: Context, uri: Uri): Bitmap? {
    return try {
        val raw = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.isMutableRequired = false
            }
        } else {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        } ?: return null

        val maxSide = 1024
        if (raw.width <= maxSide && raw.height <= maxSide) {
            raw
        } else {
            val ratio = minOf(maxSide.toFloat() / raw.width, maxSide.toFloat() / raw.height)
            Bitmap.createScaledBitmap(
                raw,
                (raw.width * ratio).toInt().coerceAtLeast(1),
                (raw.height * ratio).toInt().coerceAtLeast(1),
                true
            )
        }
    } catch (_: Exception) {
        null
    }
}
