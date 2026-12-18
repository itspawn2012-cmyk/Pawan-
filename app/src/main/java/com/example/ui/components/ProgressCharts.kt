package com.example.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.NcertSubject
import com.example.ui.theme.EnglishAccent
import com.example.ui.theme.HindiAccent
import com.example.ui.theme.MathAccent
import com.example.ui.theme.ScienceAccent
import com.example.ui.theme.SocialAccent
import com.example.ui.theme.SuccessGreen

@Composable
fun AccuracyRingChart(
    percentage: Float,
    label: String,
    modifier: Modifier = Modifier
) {
    val clamped = percentage.coerceIn(0f, 100f)
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val activeColor = if (clamped >= 70f) SuccessGreen else MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier.size(110.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(104.dp)) {
            val stroke = 12.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = activeColor,
                startAngle = -90f,
                sweepAngle = 360f * (clamped / 100f),
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${clamped.toInt()}%",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = activeColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SubjectMasteryBarChart(
    subjectPercentages: List<Pair<NcertSubject, Float>>,
    modifier: Modifier = Modifier
) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        subjectPercentages.forEach { (subject, pct) ->
            val clamped = pct.coerceIn(0f, 100f)
            val barColor = when (subject) {
                NcertSubject.MATHEMATICS -> MathAccent
                NcertSubject.SCIENCE -> ScienceAccent
                NcertSubject.SOCIAL_SCIENCE -> SocialAccent
                NcertSubject.ENGLISH -> EnglishAccent
                NcertSubject.HINDI -> HindiAccent
            }
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = subject.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${clamped.toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = barColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                ) {
                    drawRoundRect(
                        color = trackColor,
                        size = size,
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    val fillW = (size.width * (clamped / 100f)).coerceAtLeast(if (clamped > 0f) 10f else 0f)
                    if (fillW > 0f) {
                        drawRoundRect(
                            color = barColor,
                            size = Size(fillW, size.height),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AttemptTrendBarChart(
    scores: List<Pair<String, Float>>,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.surfaceVariant
    if (scores.isEmpty()) return

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .padding(top = 8.dp)
        ) {
            val count = scores.size.coerceAtLeast(1)
            val slotW = size.width / count
            val barW = minOf(slotW * 0.55f, 44.dp.toPx())
            scores.forEachIndexed { idx, (_, pct) ->
                val clamped = pct.coerceIn(0f, 100f)
                val x = idx * slotW + (slotW - barW) / 2f
                drawRoundRect(
                    color = track,
                    topLeft = Offset(x, 0f),
                    size = Size(barW, size.height),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                val barH = (size.height * (clamped / 100f)).coerceAtLeast(6f)
                drawRoundRect(
                    color = if (clamped >= 70f) SuccessGreen else primary,
                    topLeft = Offset(x, size.height - barH),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(10f, 10f)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            scores.forEach { (label, pct) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${pct.toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = label.take(6),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
