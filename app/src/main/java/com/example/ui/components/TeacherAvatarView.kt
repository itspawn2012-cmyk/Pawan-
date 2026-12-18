package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AvatarHairDark
import com.example.ui.theme.AvatarJacketNavy
import com.example.ui.theme.AvatarLipTone
import com.example.ui.theme.AvatarShirtWhite
import com.example.ui.theme.AvatarSkinLight
import com.example.ui.theme.AvatarSkinShadow
import com.example.ui.theme.AvatarTieGold
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.TeacherAvatarMood
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun TeacherAvatarCanvas(
    mood: TeacherAvatarMood,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "avatar_anim")
    val breathPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "breath"
    )
    val lipPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 12.5663f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "lip_sync"
    )
    val gesturePhase by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gesture"
    )
    val blinkClock by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "blink"
    )

    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val surfaceColor = MaterialTheme.colorScheme.surface

    val auraColor = when (mood) {
        TeacherAvatarMood.SPEAKING -> primary
        TeacherAvatarMood.LISTENING -> SuccessGreen
        TeacherAvatarMood.THINKING -> WarningAmber
        TeacherAvatarMood.ENCOURAGING -> tertiary
        TeacherAvatarMood.IDLE -> secondary
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val baseRadius = minOf(w, h) * 0.42f
        val bobOffset = sin(breathPhase) * (h * 0.015f)
        val headCy = h * 0.43f + bobOffset

        // Glowing 3D Aura Halo
        val pulseScale = if (mood == TeacherAvatarMood.SPEAKING || mood == TeacherAvatarMood.LISTENING) {
            1f + 0.07f * abs(sin(lipPhase * 0.5f))
        } else {
            1f + 0.03f * sin(breathPhase)
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(auraColor.copy(alpha = 0.35f), auraColor.copy(alpha = 0.02f)),
                center = Offset(cx, h * 0.5f),
                radius = baseRadius * 1.32f * pulseScale
            ),
            radius = baseRadius * 1.32f * pulseScale,
            center = Offset(cx, h * 0.5f)
        )

        // Suit & Shoulders (3D shading)
        val shoulderTop = h * 0.67f + bobOffset * 0.5f
        val shoulderWidth = baseRadius * 1.45f
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(AvatarJacketNavy, primary)
            ),
            topLeft = Offset(cx - shoulderWidth / 2f, shoulderTop),
            size = Size(shoulderWidth, h - shoulderTop + 8f),
            cornerRadius = CornerRadius(baseRadius * 0.55f, baseRadius * 0.55f)
        )

        // Crisp Shirt V-neck & Tie
        val shirtPath = Path().apply {
            moveTo(cx - baseRadius * 0.24f, shoulderTop)
            lineTo(cx, shoulderTop + baseRadius * 0.42f)
            lineTo(cx + baseRadius * 0.24f, shoulderTop)
            close()
        }
        drawPath(shirtPath, color = AvatarShirtWhite)
        val tiePath = Path().apply {
            moveTo(cx - baseRadius * 0.06f, shoulderTop + baseRadius * 0.08f)
            lineTo(cx + baseRadius * 0.06f, shoulderTop + baseRadius * 0.08f)
            lineTo(cx, shoulderTop + baseRadius * 0.45f)
            close()
        }
        drawPath(tiePath, color = AvatarTieGold)

        // Neck
        val neckW = baseRadius * 0.28f
        drawRoundRect(
            color = AvatarSkinShadow,
            topLeft = Offset(cx - neckW / 2f, headCy + baseRadius * 0.34f),
            size = Size(neckW, baseRadius * 0.28f),
            cornerRadius = CornerRadius(neckW / 3f, neckW / 3f)
        )

        // Ears
        val earR = baseRadius * 0.13f
        drawCircle(color = AvatarSkinShadow, radius = earR, center = Offset(cx - baseRadius * 0.53f, headCy + baseRadius * 0.04f))
        drawCircle(color = AvatarSkinShadow, radius = earR, center = Offset(cx + baseRadius * 0.53f, headCy + baseRadius * 0.04f))

        // 3D Shaded Face
        val headR = baseRadius * 0.54f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(AvatarSkinLight, AvatarSkinShadow),
                center = Offset(cx - headR * 0.25f, headCy - headR * 0.25f),
                radius = headR * 1.4f
            ),
            radius = headR,
            center = Offset(cx, headCy)
        )

        // Hair (Sculpted modern Indian teacher hairstyle)
        val hairPath = Path().apply {
            moveTo(cx - headR * 0.98f, headCy - headR * 0.1f)
            cubicTo(
                cx - headR * 1.05f, headCy - headR * 1.15f,
                cx + headR * 1.05f, headCy - headR * 1.2f,
                cx + headR * 0.98f, headCy - headR * 0.08f
            )
            cubicTo(
                cx + headR * 0.65f, headCy - headR * 0.55f,
                cx - headR * 0.45f, headCy - headR * 0.45f,
                cx - headR * 0.98f, headCy - headR * 0.1f
            )
            close()
        }
        drawPath(hairPath, color = AvatarHairDark)

        // Glasses Frame (Signature smart teacher look)
        val eyeY = headCy - headR * 0.04f
        val eyeOffsetX = headR * 0.34f
        val lensW = headR * 0.44f
        val lensH = headR * 0.32f
        val glassStroke = Stroke(width = maxOf(2f, baseRadius * 0.04f))
        drawRoundRect(
            color = AvatarHairDark,
            topLeft = Offset(cx - eyeOffsetX - lensW / 2f, eyeY - lensH / 2f),
            size = Size(lensW, lensH),
            cornerRadius = CornerRadius(lensH * 0.32f, lensH * 0.32f),
            style = glassStroke
        )
        drawRoundRect(
            color = AvatarHairDark,
            topLeft = Offset(cx + eyeOffsetX - lensW / 2f, eyeY - lensH / 2f),
            size = Size(lensW, lensH),
            cornerRadius = CornerRadius(lensH * 0.32f, lensH * 0.32f),
            style = glassStroke
        )
        drawLine(
            color = AvatarHairDark,
            start = Offset(cx - eyeOffsetX + lensW / 2f, eyeY),
            end = Offset(cx + eyeOffsetX - lensW / 2f, eyeY),
            strokeWidth = maxOf(2f, baseRadius * 0.035f)
        )

        // Eyes with natural blinking
        val isBlinking = blinkClock > 0.93f
        val eyeRadius = headR * 0.09f
        if (isBlinking) {
            drawLine(
                color = AvatarHairDark,
                start = Offset(cx - eyeOffsetX - eyeRadius, eyeY),
                end = Offset(cx - eyeOffsetX + eyeRadius, eyeY),
                strokeWidth = maxOf(2f, baseRadius * 0.035f),
                cap = StrokeCap.Round
            )
            drawLine(
                color = AvatarHairDark,
                start = Offset(cx + eyeOffsetX - eyeRadius, eyeY),
                end = Offset(cx + eyeOffsetX + eyeRadius, eyeY),
                strokeWidth = maxOf(2f, baseRadius * 0.035f),
                cap = StrokeCap.Round
            )
        } else {
            val pupilShift = if (mood == TeacherAvatarMood.THINKING) -eyeRadius * 0.35f else 0f
            drawCircle(color = AvatarHairDark, radius = eyeRadius, center = Offset(cx - eyeOffsetX + pupilShift, eyeY))
            drawCircle(color = AvatarHairDark, radius = eyeRadius, center = Offset(cx + eyeOffsetX + pupilShift, eyeY))
            drawCircle(color = Color.White, radius = eyeRadius * 0.34f, center = Offset(cx - eyeOffsetX + eyeRadius * 0.3f, eyeY - eyeRadius * 0.3f))
            drawCircle(color = Color.White, radius = eyeRadius * 0.34f, center = Offset(cx + eyeOffsetX + eyeRadius * 0.3f, eyeY - eyeRadius * 0.3f))
        }

        // Expressive Eyebrows
        val browLift = when (mood) {
            TeacherAvatarMood.SPEAKING, TeacherAvatarMood.ENCOURAGING -> -headR * 0.04f
            TeacherAvatarMood.THINKING -> -headR * 0.02f
            else -> 0f
        }
        val browY = eyeY - lensH * 0.72f + browLift
        drawLine(
            color = AvatarHairDark,
            start = Offset(cx - eyeOffsetX - lensW * 0.35f, browY),
            end = Offset(cx - eyeOffsetX + lensW * 0.35f, browY - (if (mood == TeacherAvatarMood.THINKING) headR * 0.05f else 0f)),
            strokeWidth = maxOf(2f, baseRadius * 0.045f),
            cap = StrokeCap.Round
        )
        drawLine(
            color = AvatarHairDark,
            start = Offset(cx + eyeOffsetX - lensW * 0.35f, browY),
            end = Offset(cx + eyeOffsetX + lensW * 0.35f, browY),
            strokeWidth = maxOf(2f, baseRadius * 0.045f),
            cap = StrokeCap.Round
        )

        // Lip-Sync Mouth Animation
        val mouthY = headCy + headR * 0.36f
        when (mood) {
            TeacherAvatarMood.SPEAKING -> {
                val openness = 0.25f + 0.75f * abs(sin(lipPhase) * 0.7f + sin(lipPhase * 1.7f) * 0.3f)
                val mouthW = headR * (0.28f + 0.08f * sin(lipPhase * 0.8f))
                val mouthH = headR * (0.08f + 0.16f * openness)
                drawOval(
                    color = AvatarLipTone,
                    topLeft = Offset(cx - mouthW / 2f, mouthY - mouthH / 2f),
                    size = Size(mouthW, mouthH)
                )
                if (openness > 0.45f) {
                    drawRoundRect(
                        color = surfaceColor,
                        topLeft = Offset(cx - mouthW * 0.35f, mouthY - mouthH * 0.42f),
                        size = Size(mouthW * 0.7f, mouthH * 0.28f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
            }
            TeacherAvatarMood.LISTENING -> {
                drawCircle(
                    color = AvatarLipTone,
                    radius = headR * 0.09f,
                    center = Offset(cx, mouthY)
                )
            }
            TeacherAvatarMood.THINKING -> {
                drawLine(
                    color = AvatarLipTone,
                    start = Offset(cx - headR * 0.14f, mouthY),
                    end = Offset(cx + headR * 0.16f, mouthY - headR * 0.03f),
                    strokeWidth = maxOf(2.5f, baseRadius * 0.045f),
                    cap = StrokeCap.Round
                )
            }
            else -> {
                val smilePath = Path().apply {
                    moveTo(cx - headR * 0.2f, mouthY - headR * 0.03f)
                    quadraticTo(cx, mouthY + headR * 0.16f, cx + headR * 0.2f, mouthY - headR * 0.03f)
                }
                drawPath(
                    path = smilePath,
                    color = AvatarLipTone,
                    style = Stroke(width = maxOf(2.5f, baseRadius * 0.045f), cap = StrokeCap.Round)
                )
            }
        }

        // Animated Teaching Hand Gesture & Pointer
        val handActive = mood == TeacherAvatarMood.SPEAKING || mood == TeacherAvatarMood.THINKING || mood == TeacherAvatarMood.ENCOURAGING
        val handAngle = if (handActive) gesturePhase * 18f else 4f
        val handPivot = Offset(cx + shoulderWidth * 0.42f, shoulderTop + baseRadius * 0.24f)
        rotate(degrees = handAngle, pivot = handPivot) {
            // Raised teaching hand
            drawRoundRect(
                color = AvatarSkinLight,
                topLeft = Offset(handPivot.x - baseRadius * 0.11f, handPivot.y - baseRadius * 0.28f),
                size = Size(baseRadius * 0.22f, baseRadius * 0.26f),
                cornerRadius = CornerRadius(baseRadius * 0.1f, baseRadius * 0.1f)
            )
            // Chalk / Digital Pointer Stick
            drawLine(
                color = tertiary,
                start = Offset(handPivot.x + baseRadius * 0.04f, handPivot.y - baseRadius * 0.22f),
                end = Offset(handPivot.x + baseRadius * 0.22f, handPivot.y - baseRadius * 0.56f),
                strokeWidth = maxOf(3f, baseRadius * 0.045f),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun AcharyaAvatarStage(
    mood: TeacherAvatarMood,
    isSpeaking: Boolean,
    isListening: Boolean,
    isMuted: Boolean,
    voiceSpeed: Float,
    onMicClick: () -> Unit,
    onToggleMute: () -> Unit,
    onRepeatClick: () -> Unit,
    onStopSpeakingClick: () -> Unit,
    onSpeedSelected: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(116.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.secondaryContainer
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                TeacherAvatarCanvas(
                    mood = mood,
                    modifier = Modifier.size(112.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Acharya AI",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        shape = CircleShape
                    ) {
                        Text(
                            text = mood.badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onMicClick,
                        modifier = Modifier.testTag("avatar_mic_button"),
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = if (isListening) SuccessGreen else MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = if (isListening) "Listening to your question" else "Ask by voice"
                        )
                    }

                    if (isSpeaking) {
                        IconButton(
                            onClick = onStopSpeakingClick,
                            modifier = Modifier.testTag("avatar_stop_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Stop,
                                contentDescription = "Stop speaking"
                            )
                        }
                    } else {
                        IconButton(
                            onClick = onRepeatClick,
                            modifier = Modifier.testTag("avatar_repeat_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Replay,
                                contentDescription = "Repeat last explanation"
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleMute,
                        modifier = Modifier.testTag("avatar_mute_button")
                    ) {
                        Icon(
                            imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = if (isMuted) "Unmute AI teacher voice" else "Mute AI teacher voice"
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(0.85f to "0.85x", 1.0f to "1.0x", 1.25f to "1.25x").forEach { (speedVal, label) ->
                        FilterChip(
                            selected = abs(voiceSpeed - speedVal) < 0.08f,
                            onClick = { onSpeedSelected(speedVal) },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CompactTeacherDock(
    mood: TeacherAvatarMood,
    subtitle: String,
    isSpeaking: Boolean,
    isListening: Boolean,
    isMuted: Boolean,
    onSpeakOrStop: () -> Unit,
    onMicClick: () -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TeacherAvatarCanvas(
                mood = mood,
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Acharya AI • ${mood.badgeText}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onMicClick) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = if (isListening) "Listening" else "Ask AI teacher by voice",
                    tint = if (isListening) SuccessGreen else MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onSpeakOrStop) {
                Icon(
                    imageVector = if (isSpeaking) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (isSpeaking) "Stop reading aloud" else "Listen to lesson explanation"
                )
            }
            IconButton(onClick = onToggleMute) {
                Icon(
                    imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.Default.Replay,
                    contentDescription = if (isMuted) "Unmute voice" else "Repeat explanation"
                )
            }
        }
    }
}
