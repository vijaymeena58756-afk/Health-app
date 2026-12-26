package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HealthUiState
import com.example.data.lastNDates
import com.example.data.shortDayLabel
import com.example.ui.components.BundledAssetImage
import com.example.ui.components.FirebaseNoticeBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.InteractiveBarChart
import com.example.ui.components.MetricIconBadge
import com.example.ui.components.ScoreRingGauge
import com.example.ui.components.SectionHeader
import com.example.ui.components.SmoothLineChart
import com.example.ui.components.StatusPill
import com.example.ui.components.TripleActivityRings
import com.example.ui.theme.LocalHealthColors
import java.util.Calendar
import java.util.Locale

@Composable
fun HomeDashboardScreen(
    state: HealthUiState,
    aiRecommendations: List<String>,
    onAddWater: (Int) -> Unit,
    onAddSteps: (Int) -> Unit,
    onOpenActivity: () -> Unit,
    onOpenSleep: () -> Unit,
    onOpenBody: () -> Unit,
    onOpenMedical: () -> Unit,
    onOpenAi: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSos: () -> Unit,
) {
    val extras = LocalHealthColors.current
    val greeting = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 0..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        else -> "Good evening"
    }
    val displayName = state.prefs.userName.ifBlank { "there" }
    val weekDates = lastNDates(7)
    val weekLabels = weekDates.map(::shortDayLabel)
    val weekSteps = weekDates.map { key -> state.dailyLogs.firstOrNull { it.dateKey == key }?.steps?.toFloat() ?: 0f }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Top Greeting Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$greeting,",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenSos,
                        modifier = Modifier.testTag("home_sos_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "Emergency SOS",
                            tint = extras.emergency,
                        )
                    }
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("home_notifications_button"),
                    ) {
                        BadgedBox(
                            badge = {
                                if (state.unreadNotificationsCount > 0) {
                                    Badge { Text("${state.unreadNotificationsCount}") }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = "Notifications",
                                tint = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }
                }
            }
        }

        // 1. Hero Daily Health Score Card with generated wellness aurora banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .border(
                        1.dp,
                        Brush.linearGradient(listOf(extras.emerald.copy(alpha = 0.45f), extras.electricBlue.copy(alpha = 0.35f))),
                        RoundedCornerShape(26.dp),
                    )
                    .clickable(onClick = onOpenAnalytics),
            ) {
                BundledAssetImage(
                    resId = R.drawable.img_wellness_banner,
                    contentDescription = "Health readiness aurora background",
                    modifier = Modifier.matchParentSize(),
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF060B1A).copy(alpha = 0.88f), Color(0xFF060B1A).copy(alpha = 0.55f))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        StatusPill(text = "DAILY HEALTH SCORE", color = extras.emerald)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = when {
                                state.dailyHealthScore >= 80 -> "Peak Readiness"
                                state.dailyHealthScore >= 50 -> "Steady Progress"
                                state.hasAnyLoggedData -> "Building Momentum"
                                else -> "Ready to Start"
                            },
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color(0xFFF3F6FC),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (state.hasAnyLoggedData) {
                                "Readiness ${state.readinessScore}/100 · Est. Health Age ${state.estimatedHealthAge}"
                            } else {
                                "Log your steps, water, sleep or vitals to calculate today's score."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFB5C4E0),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MiniStatChip(label = "Readiness", value = "${state.readinessScore}", color = extras.electricBlue)
                            MiniStatChip(label = "Health Age", value = "${state.estimatedHealthAge}", color = extras.emerald)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    ScoreRingGauge(
                        score = state.dailyHealthScore,
                        label = "/100",
                        size = 116.dp,
                        strokeWidth = 10.dp,
                        startColor = extras.emerald,
                        endColor = extras.electricBlue,
                    )
                }
            }
        }

        // 2-7. Vitals 2x3 Glass Grid
        item {
            SectionHeader(title = "Today's Vitals", actionLabel = "Log Vital", onAction = onOpenMedical)
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    VitalTile(
                        modifier = Modifier.weight(1f).testTag("tile_steps"),
                        icon = Icons.Rounded.DirectionsWalk,
                        title = "Steps",
                        value = String.format(Locale.getDefault(), "%,d", state.todayLog.steps),
                        subtitle = "Goal %,d".format(state.prefs.dailyStepGoal),
                        progress = (state.todayLog.steps.toFloat() / state.prefs.dailyStepGoal.coerceAtLeast(1)).coerceIn(0f, 1f),
                        accent = extras.emerald,
                        quickActionLabel = "+500",
                        onQuickAction = { onAddSteps(500) },
                        onClick = onOpenActivity,
                    )
                    VitalTile(
                        modifier = Modifier.weight(1f).testTag("tile_heart_rate"),
                        icon = Icons.Rounded.Favorite,
                        title = "Heart Rate",
                        value = state.latestHeartRate?.let { "$it bpm" } ?: "-- bpm",
                        subtitle = if (state.latestHeartRate != null) "Manual entry" else "Tap to log",
                        progress = null,
                        accent = extras.heart,
                        onClick = onOpenMedical,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    VitalTile(
                        modifier = Modifier.weight(1f).testTag("tile_sleep"),
                        icon = Icons.Rounded.NightlightRound,
                        title = "Sleep",
                        value = state.latestSleep?.let { "${it.totalMinutes / 60}h ${it.totalMinutes % 60}m" } ?: "-- h",
                        subtitle = state.latestSleep?.let { "Quality ${it.qualityScore}/100" } ?: "Tap to record",
                        progress = state.latestSleep?.let { (it.totalMinutes.toFloat() / state.prefs.dailySleepGoalMinutes.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        accent = extras.sleep,
                        onClick = onOpenSleep,
                    )
                    VitalTile(
                        modifier = Modifier.weight(1f).testTag("tile_calories"),
                        icon = Icons.Rounded.LocalFireDepartment,
                        title = "Calories Burned",
                        value = "${state.todayLog.caloriesBurned} kcal",
                        subtitle = "Goal ${state.prefs.dailyBurnGoal} kcal",
                        progress = (state.todayLog.caloriesBurned.toFloat() / state.prefs.dailyBurnGoal.coerceAtLeast(1)).coerceIn(0f, 1f),
                        accent = extras.energy,
                        onClick = onOpenActivity,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    VitalTile(
                        modifier = Modifier.weight(1f).testTag("tile_water"),
                        icon = Icons.Rounded.WaterDrop,
                        title = "Water Intake",
                        value = "${state.todayLog.waterMl} ml",
                        subtitle = "Goal ${state.prefs.dailyWaterGoalMl} ml",
                        progress = (state.todayLog.waterMl.toFloat() / state.prefs.dailyWaterGoalMl.coerceAtLeast(1)).coerceIn(0f, 1f),
                        accent = extras.hydration,
                        quickActionLabel = "+250ml",
                        onQuickAction = { onAddWater(250) },
                        onClick = { onAddWater(250) },
                    )
                    VitalTile(
                        modifier = Modifier.weight(1f).testTag("tile_spo2"),
                        icon = Icons.Rounded.Air,
                        title = "Blood Oxygen",
                        value = state.latestSpO2?.let { "$it%" } ?: "-- %",
                        subtitle = if (state.latestSpO2 != null) "Manual SpO2" else "Tap to log",
                        progress = state.latestSpO2?.let { (it / 100f).coerceIn(0f, 1f) },
                        accent = extras.oxygen,
                        onClick = onOpenMedical,
                    )
                }
            }
        }

        // 8. Daily Activity Progress Rings
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = onOpenActivity,
            ) {
                Text("Daily Activity Progress", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    TripleActivityRings(
                        stepsProgress = state.todayLog.steps.toFloat() / state.prefs.dailyStepGoal.coerceAtLeast(1),
                        caloriesProgress = state.todayLog.caloriesBurned.toFloat() / state.prefs.dailyBurnGoal.coerceAtLeast(1),
                        activeMinutesProgress = state.todayLog.activeMinutes.toFloat() / state.prefs.dailyActiveMinutesGoal.coerceAtLeast(1),
                        size = 128.dp,
                    )
                    Spacer(modifier = Modifier.width(18.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ActivityLegendRow("Steps", "${state.todayLog.steps} / ${state.prefs.dailyStepGoal}", extras.emerald)
                        ActivityLegendRow("Burn", "${state.todayLog.caloriesBurned} / ${state.prefs.dailyBurnGoal} kcal", extras.energy)
                        ActivityLegendRow("Active", "${state.todayLog.activeMinutes} / ${state.prefs.dailyActiveMinutesGoal} min", extras.electricBlue)
                    }
                }
            }
        }

        // 9. Weekly Health Summary Chart
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                SectionHeader(title = "Weekly Steps Summary", actionLabel = "Analytics", onAction = onOpenAnalytics)
                Spacer(modifier = Modifier.height(10.dp))
                InteractiveBarChart(
                    labels = weekLabels,
                    values = weekSteps,
                    unit = "steps",
                    barColor = extras.emerald,
                    secondaryColor = extras.electricBlue,
                    height = 148.dp,
                )
            }
        }

        // 10. AI Health Recommendations Card
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth().testTag("home_ai_card"),
                accentBorder = extras.electricBlue,
                onClick = onOpenAi,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MetricIconBadge(icon = Icons.Rounded.AutoAwesome, tint = extras.electricBlue)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("AI Health Recommendations", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                        Text("Tap to open AI Assistant", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                FirebaseNoticeBanner(
                    text = "Sample preview guidance — connect Firebase AI Logic to unlock live Gemini analysis.",
                    isAi = true,
                )
                Spacer(modifier = Modifier.height(10.dp))
                aiRecommendations.take(3).forEach { tip ->
                    Text(
                        text = "• $tip",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.9f),
                        modifier = Modifier.padding(vertical = 3.dp),
                    )
                }
            }
        }

        // 11 & 12. Weight Overview + Workout Summary
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassCard(
                    modifier = Modifier.weight(1f),
                    onClick = onOpenBody,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MetricIconBadge(icon = Icons.Rounded.MonitorWeight, tint = extras.weight, size = 34.dp, iconSize = 18.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Weight", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = String.format(Locale.getDefault(), "%.1f kg", state.latestWeightKg),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = String.format(Locale.getDefault(), "BMI %.1f · Target %.1f", state.bmi, state.prefs.targetWeightKg),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (state.bodyMetrics.size >= 2) {
                        Spacer(modifier = Modifier.height(8.dp))
                        val trend = state.bodyMetrics.take(7).reversed()
                        SmoothLineChart(
                            labels = trend.map { it.dateKey.takeLast(5) },
                            values = trend.map { it.weightKg },
                            lineColor = extras.weight,
                            height = 64.dp,
                        )
                    }
                }
                GlassCard(
                    modifier = Modifier.weight(1f),
                    onClick = onOpenActivity,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MetricIconBadge(icon = Icons.Rounded.DirectionsRun, tint = extras.emerald, size = 34.dp, iconSize = 18.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Workouts", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    val latest = state.workouts.firstOrNull()
                    if (latest != null) {
                        Text(
                            text = latest.type,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "${latest.durationMinutes} min · ${latest.calories} kcal",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        StatusPill(text = "${state.workouts.size} logged", color = extras.emerald)
                    } else {
                        Text("None yet", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Tap to start or log a session.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun MiniStatChip(label: String, value: String, color: Color) {
    Surface(
        color = Color.White.copy(alpha = 0.08f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f)),
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFFB5C4E0))
            Text(value, style = MaterialTheme.typography.titleSmall, color = color, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ActivityLegendRow(label: String, value: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
        }
    }
}

@Composable
private fun VitalTile(
    icon: ImageVector,
    title: String,
    value: String,
    subtitle: String,
    progress: Float?,
    accent: Color,
    modifier: Modifier = Modifier,
    quickActionLabel: String? = null,
    onQuickAction: (() -> Unit)? = null,
    onClick: () -> Unit,
) {
    GlassCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = 14.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MetricIconBadge(icon = icon, tint = accent, size = 34.dp, iconSize = 18.dp)
            if (quickActionLabel != null && onQuickAction != null) {
                Surface(
                    onClick = onQuickAction,
                    color = accent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = quickActionLabel, tint = accent, modifier = Modifier.size(14.dp))
                        Text(quickActionLabel.removePrefix("+"), style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(2.dp))
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (progress != null) {
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                color = accent,
                trackColor = accent.copy(alpha = 0.16f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(999.dp)),
            )
        }
    }
}
