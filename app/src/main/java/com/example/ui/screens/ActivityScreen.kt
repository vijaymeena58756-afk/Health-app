package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsBike
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.HealthUiState
import com.example.data.WorkoutEntity
import com.example.data.lastNDates
import com.example.data.shortDayLabel
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.GlassCard
import com.example.ui.components.InteractiveBarChart
import com.example.ui.components.MetricIconBadge
import com.example.ui.components.ScreenTopHeader
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalHealthColors
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.roundToInt

private val WORKOUT_TYPES = listOf("Walking", "Running", "Cycling", "HIIT", "Strength", "Yoga")

@Composable
fun ActivityScreen(
    state: HealthUiState,
    onAddSteps: (Int) -> Unit,
    onLogWorkout: (type: String, durationMin: Int, distanceKm: Double, calories: Int, notes: String) -> Unit,
    onDeleteWorkout: (WorkoutEntity) -> Unit,
    onUpdateGoals: (steps: Int, burn: Int, activeMin: Int) -> Unit,
) {
    val extras = LocalHealthColors.current
    var selectedType by remember { mutableStateOf("Running") }
    var filterType by remember { mutableStateOf("All") }
    var isRunning by remember { mutableStateOf(false) }
    var elapsedSec by remember { mutableIntStateOf(0) }
    var showLogDialog by remember { mutableStateOf(false) }
    var showGoalsDialog by remember { mutableStateOf(false) }
    var prefillDuration by remember { mutableIntStateOf(30) }

    LaunchedEffect(isRunning) {
        while (isRunning) {
            delay(1000L)
            elapsedSec += 1
        }
    }

    val weekDates = lastNDates(7)
    val weekLabels = weekDates.map(::shortDayLabel)
    val weekBurn = weekDates.map { key -> state.dailyLogs.firstOrNull { it.dateKey == key }?.caloriesBurned?.toFloat() ?: 0f }
    val filteredWorkouts = if (filterType == "All") state.workouts else state.workouts.filter { it.type == filterType }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            ScreenTopHeader(
                title = "Fitness & Activity",
                subtitle = "Live session timer, workouts, and fitness goals",
                actions = {
                    IconButton(onClick = { showGoalsDialog = true }, modifier = Modifier.testTag("edit_goals_button")) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit fitness goals", tint = extras.emerald)
                    }
                    IconButton(
                        onClick = {
                            prefillDuration = 30
                            showLogDialog = true
                        },
                        modifier = Modifier.testTag("log_workout_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Log workout manually", tint = extras.electricBlue)
                    }
                },
            )
        }

        // Live Session Tracker Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), accentBorder = if (isRunning) extras.emerald else null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Live Session Timer", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                    StatusPill(
                        text = if (isRunning) "ACTIVE" else "READY",
                        color = if (isRunning) extras.emerald else extras.electricBlue,
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(WORKOUT_TYPES) { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { if (!isRunning) selectedType = type },
                            label = { Text(type) },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                val hrs = elapsedSec / 3600
                val mins = (elapsedSec % 3600) / 60
                val secs = elapsedSec % 60
                val estCal = ((elapsedSec / 60f) * when (selectedType) {
                    "Running" -> 11f
                    "HIIT" -> 10f
                    "Cycling" -> 8.5f
                    "Strength" -> 6.5f
                    "Walking" -> 4.5f
                    else -> 3.5f
                }).roundToInt()

                Text(
                    text = String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs),
                    style = MaterialTheme.typography.displayMedium,
                    color = extras.emerald,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
                Text(
                    text = "Est. ~$estCal kcal · Add actual distance on save",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = { isRunning = !isRunning },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("session_start_pause_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isRunning) extras.energy else extras.emerald,
                            contentColor = Color(0xFF031912),
                        ),
                    ) {
                        Icon(if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isRunning) "Pause" else "Start", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            isRunning = false
                            prefillDuration = (elapsedSec / 60).coerceAtLeast(1)
                            elapsedSec = 0
                            showLogDialog = true
                        },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("session_finish_button"),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(Icons.Rounded.Stop, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Finish & Save")
                    }
                }
            }
        }

        // Daily & Weekly Goals Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                SectionHeader(title = "Daily Fitness Goals", actionLabel = "Edit", onAction = { showGoalsDialog = true })
                Spacer(modifier = Modifier.height(10.dp))
                GoalBarRow(
                    label = "Steps",
                    current = state.todayLog.steps,
                    target = state.prefs.dailyStepGoal,
                    unit = "",
                    color = extras.emerald,
                )
                Spacer(modifier = Modifier.height(10.dp))
                GoalBarRow(
                    label = "Calories Burned",
                    current = state.todayLog.caloriesBurned,
                    target = state.prefs.dailyBurnGoal,
                    unit = "kcal",
                    color = extras.energy,
                )
                Spacer(modifier = Modifier.height(10.dp))
                GoalBarRow(
                    label = "Active Minutes",
                    current = state.todayLog.activeMinutes,
                    target = state.prefs.dailyActiveMinutesGoal,
                    unit = "min",
                    color = extras.electricBlue,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onAddSteps(500) }, modifier = Modifier.weight(1f)) { Text("+500 steps") }
                    OutlinedButton(onClick = { onAddSteps(1000) }, modifier = Modifier.weight(1f)) { Text("+1,000 steps") }
                }
            }
        }

        // Weekly Calories Burned Chart
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Weekly Active Burn", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                Spacer(modifier = Modifier.height(10.dp))
                InteractiveBarChart(
                    labels = weekLabels,
                    values = weekBurn,
                    unit = "kcal",
                    barColor = extras.energy,
                    secondaryColor = extras.heart,
                )
            }
        }

        // Workout History Filter & List
        item {
            SectionHeader(title = "Workout History", actionLabel = "+ Log", onAction = {
                prefillDuration = 30
                showLogDialog = true
            })
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("All") + WORKOUT_TYPES) { type ->
                    FilterChip(
                        selected = filterType == type,
                        onClick = { filterType = type },
                        label = { Text(type) },
                    )
                }
            }
        }

        if (filteredWorkouts.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.AutoMirrored.Rounded.DirectionsRun,
                    title = "No workouts logged yet",
                    message = "Start the live timer above or tap + Log to save a walk, run, cycle, or gym session.",
                    accent = extras.emerald,
                    actionLabel = "Log Workout",
                    onAction = { showLogDialog = true },
                )
            }
        } else {
            items(filteredWorkouts, key = { it.id }) { workout ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val icon = when (workout.type) {
                            "Walking" -> Icons.AutoMirrored.Rounded.DirectionsWalk
                            "Running" -> Icons.AutoMirrored.Rounded.DirectionsRun
                            "Cycling" -> Icons.AutoMirrored.Rounded.DirectionsBike
                            "Yoga" -> Icons.Rounded.SelfImprovement
                            else -> Icons.Rounded.FitnessCenter
                        }
                        MetricIconBadge(icon = icon, tint = extras.emerald)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(workout.type, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                            Text(
                                text = String.format(
                                    Locale.getDefault(),
                                    "%s · %d min · %.2f km · %.1f km/h",
                                    workout.dateKey, workout.durationMinutes, workout.distanceKm, workout.avgSpeedKmh
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (workout.notes.isNotBlank()) {
                                Text(workout.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("${workout.calories} kcal", style = MaterialTheme.typography.titleSmall, color = extras.energy)
                            IconButton(onClick = { onDeleteWorkout(workout) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete workout", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(10.dp)) }
    }

    if (showLogDialog) {
        LogWorkoutDialog(
            initialType = selectedType,
            initialDuration = prefillDuration,
            onDismiss = { showLogDialog = false },
            onSave = { type, duration, dist, cal, notes ->
                onLogWorkout(type, duration, dist, cal, notes)
                showLogDialog = false
            },
        )
    }

    if (showGoalsDialog) {
        EditGoalsDialog(
            steps = state.prefs.dailyStepGoal,
            burn = state.prefs.dailyBurnGoal,
            activeMin = state.prefs.dailyActiveMinutesGoal,
            onDismiss = { showGoalsDialog = false },
            onSave = { s, b, a ->
                onUpdateGoals(s, b, a)
                showGoalsDialog = false
            },
        )
    }
}

@Composable
private fun GoalBarRow(label: String, current: Int, target: Int, unit: String, color: Color) {
    val ratio = (current.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f)
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onBackground)
            Text(
                "$current / $target $unit".trim(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { ratio },
            color = color,
            trackColor = color.copy(alpha = 0.16f),
            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(999.dp)),
        )
    }
}

@Composable
private fun LogWorkoutDialog(
    initialType: String,
    initialDuration: Int,
    onDismiss: () -> Unit,
    onSave: (String, Int, Double, Int, String) -> Unit,
) {
    var type by remember { mutableStateOf(initialType) }
    var durationText by remember { mutableStateOf(initialDuration.toString()) }
    var distanceText by remember { mutableStateOf("0.0") }
    var caloriesText by remember { mutableStateOf((initialDuration * 7).toString()) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Workout") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(WORKOUT_TYPES) { t ->
                        FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t) })
                    }
                }
                OutlinedTextField(
                    value = durationText,
                    onValueChange = { durationText = it.filter(Char::isDigit) },
                    label = { Text("Duration (minutes)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = distanceText,
                    onValueChange = { distanceText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Distance (km)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = caloriesText,
                    onValueChange = { caloriesText = it.filter(Char::isDigit) },
                    label = { Text("Calories Burned (kcal)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    type,
                    (durationText.toIntOrNull() ?: 1).coerceAtLeast(1),
                    (distanceText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                    (caloriesText.toIntOrNull() ?: 0).coerceAtLeast(0),
                    notes,
                )
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun EditGoalsDialog(
    steps: Int,
    burn: Int,
    activeMin: Int,
    onDismiss: () -> Unit,
    onSave: (Int, Int, Int) -> Unit,
) {
    var stepsText by remember { mutableStateOf(steps.toString()) }
    var burnText by remember { mutableStateOf(burn.toString()) }
    var activeText by remember { mutableStateOf(activeMin.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Daily Fitness Goals") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = stepsText, onValueChange = { stepsText = it.filter(Char::isDigit) }, label = { Text("Steps Goal") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                OutlinedTextField(value = burnText, onValueChange = { burnText = it.filter(Char::isDigit) }, label = { Text("Calories Burn Goal (kcal)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                OutlinedTextField(value = activeText, onValueChange = { activeText = it.filter(Char::isDigit) }, label = { Text("Active Minutes Goal") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    stepsText.toIntOrNull() ?: steps,
                    burnText.toIntOrNull() ?: burn,
                    activeText.toIntOrNull() ?: activeMin,
                )
            }) { Text("Update") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
