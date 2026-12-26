package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalHealthColors

@Composable
fun ScoreRingGauge(
    score: Int,
    label: String,
    subtitle: String? = null,
    size: Dp = 148.dp,
    strokeWidth: Dp = 12.dp,
    startColor: Color? = null,
    endColor: Color? = null,
) {
    val extras = LocalHealthColors.current
    val c1 = startColor ?: extras.emerald
    val c2 = endColor ?: extras.electricBlue
    val progress by animateFloatAsState(
        targetValue = (score.coerceIn(0, 100) / 100f),
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "scoreRing",
    )
    val trackColor = MaterialTheme.colorScheme.outlineVariant

    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = trackColor,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
            if (progress > 0.01f) {
                drawArc(
                    brush = Brush.sweepGradient(listOf(c1, c2, c1)),
                    startAngle = 135f,
                    sweepAngle = 270f * progress,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$score",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = c1,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun TripleActivityRings(
    stepsProgress: Float,
    caloriesProgress: Float,
    activeMinutesProgress: Float,
    size: Dp = 132.dp,
) {
    val extras = LocalHealthColors.current
    val p1 by animateFloatAsState(stepsProgress.coerceIn(0f, 1f), tween(700), label = "r1")
    val p2 by animateFloatAsState(caloriesProgress.coerceIn(0f, 1f), tween(750), label = "r2")
    val p3 by animateFloatAsState(activeMinutesProgress.coerceIn(0f, 1f), tween(800), label = "r3")
    val track = MaterialTheme.colorScheme.outlineVariant

    Canvas(modifier = Modifier.size(size)) {
        val stroke = 11.dp.toPx()
        val gap = 4.dp.toPx()
        val rings = listOf(
            Triple(p1, extras.emerald, 0f),
            Triple(p2, extras.energy, stroke + gap),
            Triple(p3, extras.electricBlue, (stroke + gap) * 2),
        )
        rings.forEach { (progress, color, offset) ->
            val topLeft = Offset(offset + stroke / 2f, offset + stroke / 2f)
            val arcSize = Size(
                (this.size.width - (offset * 2) - stroke).coerceAtLeast(10f),
                (this.size.height - (offset * 2) - stroke).coerceAtLeast(10f),
            )
            drawArc(
                color = track.copy(alpha = 0.7f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            if (progress > 0.005f) {
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }
    }
}

@Composable
fun InteractiveBarChart(
    labels: List<String>,
    values: List<Float>,
    unit: String,
    barColor: Color,
    secondaryColor: Color = barColor,
    height: Dp = 156.dp,
) {
    var selectedIndex by remember(values) { mutableIntStateOf(values.lastIndex.coerceAtLeast(0)) }
    val maxVal = (values.maxOrNull() ?: 1f).coerceAtLeast(1f)
    val trackColor = MaterialTheme.colorScheme.outlineVariant

    Column(modifier = Modifier.fillMaxWidth()) {
        if (labels.isNotEmpty() && selectedIndex in labels.indices) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = labels[selectedIndex],
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = if (values[selectedIndex] % 1f == 0f) "${values[selectedIndex].toInt()} $unit"
                    else String.format("%.1f %s", values[selectedIndex], unit),
                    style = MaterialTheme.typography.titleMedium,
                    color = barColor,
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(height),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            values.forEachIndexed { index, value ->
                val isSelected = index == selectedIndex
                val frac by animateFloatAsState(
                    targetValue = (value / maxVal).coerceIn(0f, 1f),
                    animationSpec = tween(550),
                    label = "bar$index",
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { selectedIndex = index },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(height - 26.dp),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val barW = size.width * 0.62f
                            val x = (size.width - barW) / 2f
                            drawRoundRect(
                                color = trackColor.copy(alpha = 0.4f),
                                topLeft = Offset(x, 0f),
                                size = Size(barW, size.height),
                                cornerRadius = CornerRadius(12f, 12f),
                            )
                            val barH = (size.height * frac).coerceAtLeast(if (value > 0f) 10f else 0f)
                            if (barH > 0f) {
                                drawRoundRect(
                                    brush = Brush.verticalGradient(
                                        if (isSelected) listOf(barColor, secondaryColor)
                                        else listOf(barColor.copy(alpha = 0.55f), secondaryColor.copy(alpha = 0.35f))
                                    ),
                                    topLeft = Offset(x, size.height - barH),
                                    size = Size(barW, barH),
                                    cornerRadius = CornerRadius(12f, 12f),
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = labels.getOrElse(index) { "" },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    )
                }
            }
        }
    }
}

@Composable
fun SmoothLineChart(
    labels: List<String>,
    values: List<Float>,
    lineColor: Color,
    height: Dp = 140.dp,
) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(height),
        ) {
            if (values.isEmpty()) return@Canvas
            val minV = values.minOrNull() ?: 0f
            val maxV = values.maxOrNull() ?: 1f
            val range = (maxV - minV).coerceAtLeast(1f)
            val padTop = 14.dp.toPx()
            val padBottom = 14.dp.toPx()
            val usableH = size.height - padTop - padBottom

            // Grid lines
            for (i in 0..2) {
                val y = padTop + usableH * (i / 2f)
                drawLine(gridColor.copy(alpha = 0.5f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
            }

            if (values.size == 1) {
                val y = padTop + usableH / 2f
                drawCircle(lineColor, radius = 6.dp.toPx(), center = Offset(size.width / 2f, y))
                return@Canvas
            }

            val stepX = size.width / (values.size - 1).coerceAtLeast(1)
            val points = values.mapIndexed { idx, v ->
                val x = idx * stepX
                val norm = (v - minV) / range
                val y = padTop + usableH * (1f - norm)
                Offset(x, y)
            }

            val linePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 1 until points.size) {
                    val prev = points[i - 1]
                    val curr = points[i]
                    val cx = (prev.x + curr.x) / 2f
                    cubicTo(cx, prev.y, cx, curr.y, curr.x, curr.y)
                }
            }

            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(points.last().x, size.height)
                lineTo(points.first().x, size.height)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(listOf(lineColor.copy(alpha = 0.30f), Color.Transparent)),
            )
            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
            )
            points.forEach { pt ->
                drawCircle(lineColor, radius = 4.5.dp.toPx(), center = pt)
                drawCircle(Color.White, radius = 2.dp.toPx(), center = pt)
            }
        }
        if (labels.size >= 2) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(labels.first(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(labels.last(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun BmiGaugeBar(bmi: Float) {
    val extras = LocalHealthColors.current
    val normalized = ((bmi - 15f) / 25f).coerceIn(0f, 1f)
    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp),
        ) {
            val barY = size.height / 2f - 5.dp.toPx()
            val barH = 10.dp.toPx()
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    listOf(extras.electricBlue, extras.emerald, extras.energy, extras.heart)
                ),
                topLeft = Offset(0f, barY),
                size = Size(size.width, barH),
                cornerRadius = CornerRadius(barH / 2f, barH / 2f),
            )
            val markerX = (size.width * normalized).coerceIn(8.dp.toPx(), size.width - 8.dp.toPx())
            drawCircle(color = Color.White, radius = 9.dp.toPx(), center = Offset(markerX, size.height / 2f))
            drawCircle(color = Color(0xFF050814), radius = 4.dp.toPx(), center = Offset(markerX, size.height / 2f))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Under", style = MaterialTheme.typography.labelSmall, color = extras.electricBlue)
            Text("Healthy", style = MaterialTheme.typography.labelSmall, color = extras.emerald)
            Text("Over", style = MaterialTheme.typography.labelSmall, color = extras.energy)
            Text("High", style = MaterialTheme.typography.labelSmall, color = extras.heart)
        }
    }
}
