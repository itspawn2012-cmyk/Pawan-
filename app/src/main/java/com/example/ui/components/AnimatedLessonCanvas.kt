package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.LessonVisualType
import com.example.ui.theme.DiagramGridLine
import com.example.ui.theme.MathAccent
import com.example.ui.theme.ScienceAccent
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnimatedLessonCanvas(
    visualType: LessonVisualType,
    currentStep: Int,
    isPlaying: Boolean,
    playbackSpeed: Float,
    keyFormula: String,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "video_canvas")
    val durationMs = (2400f / playbackSpeed.coerceIn(0.5f, 2f)).toInt().coerceAtLeast(700)
    val animProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "lesson_loop"
    )
    val phase = if (isPlaying) animProgress else 0.5f

    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val surfaceTop = MaterialTheme.colorScheme.surfaceVariant
    val surfaceBottom = MaterialTheme.colorScheme.surface

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(225.dp)
            .background(
                brush = Brush.verticalGradient(listOf(surfaceTop, surfaceBottom)),
                shape = MaterialTheme.shapes.large
            )
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
        ) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            when (visualType) {
                LessonVisualType.QUADRATIC_PARABOLA, LessonVisualType.COORDINATE_GEOMETRY -> {
                    // Axes
                    drawLine(DiagramGridLine, Offset(12f, cy + h * 0.12f), Offset(w - 12f, cy + h * 0.12f), 2.5f)
                    drawLine(DiagramGridLine, Offset(cx, 12f), Offset(cx, h - 12f), 2.5f)

                    if (visualType == LessonVisualType.QUADRATIC_PARABOLA) {
                        val curvePath = Path()
                        val samples = 60
                        val reveal = if (currentStep == 0) phase else 1f
                        val limit = (samples * reveal).toInt().coerceAtLeast(2)
                        for (i in 0..limit) {
                            val t = -1.35f + 2.7f * (i.toFloat() / samples)
                            val px = cx + t * (w * 0.28f)
                            val py = (cy + h * 0.12f) + (0.28f * h) - (t * t) * (h * 0.34f)
                            if (i == 0) curvePath.moveTo(px, py) else curvePath.lineTo(px, py)
                        }
                        drawPath(curvePath, color = primary, style = Stroke(width = 5.5f, cap = StrokeCap.Round))
                        if (currentStep >= 1) {
                            val rootOffset = w * 0.255f
                            val pulseR = 9f + 4f * sin(phase * 6.28f)
                            drawCircle(SuccessGreen, radius = pulseR, center = Offset(cx - rootOffset, cy + h * 0.12f))
                            drawCircle(SuccessGreen, radius = pulseR, center = Offset(cx + rootOffset, cy + h * 0.12f))
                        }
                    } else {
                        // Quadrant points
                        val points = listOf(
                            Offset(cx + w * 0.22f, cy - h * 0.18f) to SuccessGreen,
                            Offset(cx - w * 0.22f, cy - h * 0.18f) to primary,
                            Offset(cx - w * 0.22f, cy + h * 0.28f) to WarningAmber,
                            Offset(cx + w * 0.22f, cy + h * 0.28f) to secondary
                        )
                        points.take(currentStep + 1).forEach { (pt, col) ->
                            drawLine(
                                color = col.copy(alpha = 0.45f),
                                start = Offset(pt.x, cy + h * 0.12f),
                                end = pt,
                                strokeWidth = 2.5f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                            )
                            drawCircle(col, radius = 9f + 3f * sin(phase * 6.28f), center = pt)
                        }
                    }
                }

                LessonVisualType.TRIGONOMETRY_TRIANGLE -> {
                    val left = Offset(w * 0.2f, h * 0.82f)
                    val right = Offset(w * 0.78f, h * 0.82f)
                    val top = Offset(w * 0.78f, h * (0.22f - 0.04f * sin(phase * 6.28f)))
                    val triPath = Path().apply {
                        moveTo(left.x, left.y)
                        lineTo(right.x, right.y)
                        lineTo(top.x, top.y)
                        close()
                    }
                    drawPath(triPath, color = primary.copy(alpha = 0.12f))
                    drawPath(triPath, color = primary, style = Stroke(width = 5f, cap = StrokeCap.Round))
                    // Right angle marker
                    drawRect(
                        color = WarningAmber,
                        topLeft = Offset(right.x - 22f, right.y - 22f),
                        size = Size(22f, 22f),
                        style = Stroke(width = 3f)
                    )
                    // Angle arc at theta
                    drawArc(
                        color = SuccessGreen,
                        startAngle = -38f,
                        sweepAngle = 38f,
                        useCenter = false,
                        topLeft = Offset(left.x - 36f, left.y - 36f),
                        size = Size(72f, 72f),
                        style = Stroke(width = 4.5f)
                    )
                    // Highlight active side per step
                    val activeLine = when (currentStep % 3) {
                        0 -> left to top
                        1 -> right to top
                        else -> left to right
                    }
                    drawLine(tertiary, activeLine.first, activeLine.second, strokeWidth = 7f, cap = StrokeCap.Round)
                }

                LessonVisualType.ATOMIC_STRUCTURE -> {
                    // Nucleus
                    drawCircle(WarningAmber, radius = 16f, center = Offset(cx, cy))
                    drawCircle(primary, radius = 8f, center = Offset(cx - 5f, cy - 3f))
                    val shells = listOf(h * 0.22f, h * 0.35f, h * 0.45f)
                    shells.forEachIndexed { idx, r ->
                        drawCircle(
                            color = DiagramGridLine.copy(alpha = 0.45f),
                            radius = r,
                            center = Offset(cx, cy),
                            style = Stroke(width = 2.5f)
                        )
                        if (idx <= currentStep) {
                            val count = (idx + 1) * 2
                            for (e in 0 until count) {
                                val angle = (phase * 6.283f) + (e * (6.283f / count)) + idx * 0.7f
                                val ex = cx + r * cos(angle)
                                val ey = cy + r * sin(angle)
                                drawCircle(ScienceAccent, radius = 7f, center = Offset(ex, ey))
                            }
                        }
                    }
                }

                LessonVisualType.LIGHT_REFLECTION -> {
                    // Principal Axis
                    drawLine(DiagramGridLine, Offset(20f, cy), Offset(w - 20f, cy), 2.5f)
                    // Concave Mirror arc
                    drawArc(
                        color = primary,
                        startAngle = -55f,
                        sweepAngle = 110f,
                        useCenter = false,
                        topLeft = Offset(w * 0.62f, h * 0.1f),
                        size = Size(w * 0.26f, h * 0.8f),
                        style = Stroke(width = 6f, cap = StrokeCap.Round)
                    )
                    val mirrorX = w * 0.87f
                    val focusX = w * 0.56f
                    val centerX = w * 0.30f
                    drawCircle(WarningAmber, 7f, Offset(focusX, cy))
                    drawCircle(secondary, 7f, Offset(centerX, cy))
                    // Moving light photon along ray
                    val rayY = cy - h * 0.22f
                    drawLine(tertiary, Offset(w * 0.12f, rayY), Offset(mirrorX, rayY), 3.5f)
                    drawLine(SuccessGreen, Offset(mirrorX, rayY), Offset(centerX, cy + h * 0.20f), 3.5f)
                    val photonX = (w * 0.12f) + (mirrorX - w * 0.12f) * phase
                    drawCircle(WarningAmber, 7f, Offset(photonX, rayY))
                }

                LessonVisualType.CIRCUIT_OHM -> {
                    val left = w * 0.18f
                    val right = w * 0.82f
                    val top = h * 0.2f
                    val bottom = h * 0.8f
                    drawRect(
                        color = primary,
                        topLeft = Offset(left, top),
                        size = Size(right - left, bottom - top),
                        style = Stroke(width = 4.5f)
                    )
                    // Battery on left
                    drawLine(WarningAmber, Offset(left - 18f, cy - 12f), Offset(left + 18f, cy - 12f), 6f)
                    drawLine(WarningAmber, Offset(left - 10f, cy + 12f), Offset(left + 10f, cy + 12f), 6f)
                    // Resistor zig-zag on top
                    val zig = Path().apply {
                        val rx = cx - 40f
                        moveTo(rx, top)
                        for (i in 0..5) {
                            lineTo(rx + (i + 0.5f) * 14f, if (i % 2 == 0) top - 14f else top + 14f)
                        }
                        lineTo(rx + 84f, top)
                    }
                    drawPath(zig, color = ScienceAccent, style = Stroke(width = 4.5f, cap = StrokeCap.Round))
                    // Animated current electron dot moving around loop
                    val loopPos = phase * 4f
                    val dot = when {
                        loopPos < 1f -> Offset(left + (right - left) * loopPos, top)
                        loopPos < 2f -> Offset(right, top + (bottom - top) * (loopPos - 1f))
                        loopPos < 3f -> Offset(right - (right - left) * (loopPos - 2f), bottom)
                        else -> Offset(left, bottom - (bottom - top) * (loopPos - 3f))
                    }
                    drawCircle(tertiary, radius = 8.5f, center = dot)
                }

                LessonVisualType.CHEMICAL_REACTION -> {
                    // Reactant molecules -> arrow -> Product molecules
                    val shift = phase * (w * 0.16f)
                    drawCircle(primary, 20f, Offset(w * 0.22f + shift * 0.3f, cy - 14f))
                    drawCircle(ScienceAccent, 14f, Offset(w * 0.28f + shift * 0.3f, cy + 14f))
                    // Arrow
                    drawLine(WarningAmber, Offset(w * 0.42f, cy), Offset(w * 0.58f, cy), 5f, cap = StrokeCap.Round)
                    // Product molecules
                    drawCircle(SuccessGreen, 22f, Offset(w * 0.72f, cy - 10f))
                    drawCircle(tertiary, 13f, Offset(w * 0.80f, cy + 12f))
                }

                LessonVisualType.DEMOCRACY_TIMELINE -> {
                    val pillarCount = 4
                    val spacing = (w - 40f) / pillarCount
                    for (i in 0 until pillarCount) {
                        val px = 20f + spacing * i + spacing * 0.2f
                        val pw = spacing * 0.6f
                        val active = i <= currentStep
                        val col = if (active) primary else DiagramGridLine.copy(alpha = 0.25f)
                        val pulse = if (i == currentStep) 6f * sin(phase * 6.28f) else 0f
                        drawRoundRect(
                            color = col,
                            topLeft = Offset(px, h * 0.28f - pulse),
                            size = Size(pw, h * 0.56f + pulse),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f)
                        )
                    }
                }
            }
        }

        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(10.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            shape = MaterialTheme.shapes.small,
            tonalElevation = 2.dp
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                Text(
                    text = keyFormula,
                    style = MaterialTheme.typography.labelLarge,
                    color = MathAccent,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
