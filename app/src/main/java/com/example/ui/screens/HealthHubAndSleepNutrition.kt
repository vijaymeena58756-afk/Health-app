package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AiFoodEstimate
import com.example.data.HealthUiState
import com.example.data.MealEntity
import com.example.data.SleepRecordEntity
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FirebaseNoticeBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.InteractiveBarChart
import com.example.ui.components.MetricIconBadge
import com.example.ui.components.ScoreRingGauge
import com.example.ui.components.ScreenTopHeader
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalHealthColors
import java.util.Locale

@Composable
fun HealthHubScreen(
    state: HealthUiState,
    onOpenSleep: () -> Unit,
    onOpenNutrition: () -> Unit,
    onOpenBody: () -> Unit,
    onOpenMedical: () -> Unit,
    onOpenHabitsMood: () -> Unit,
) {
    val extras = LocalHealthColors.current
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            ScreenTopHeader(
                title = "Health Hub",
                subtitle = "Sleep, nutrition, body analysis, vitals & habits",
            )
        }
        item {
            HubModuleCard(
                icon = Icons.Rounded.NightlightRound,
                title = "Sleep Tracking",
                summary = state.latestSleep?.let { "Last: ${it.totalMinutes / 60}h ${it.totalMinutes % 60}m · Quality ${it.qualityScore}/100" }
                    ?: "No sleep logs yet · Tap to record rest & stages",
                badge = "Deep · REM · Light",
                accent = extras.sleep,
                onClick = onOpenSleep,
                testTag = "hub_sleep_card",
            )
        }
        item {
            HubModuleCard(
                icon = Icons.Rounded.Restaurant,
                title = "Nutrition & Food Scanner",
                summary = "${state.todayCaloriesConsumed} / ${state.prefs.dailyCalorieGoal} kcal today · ${state.todayMeals.size} meal(s)",
                badge = "Macros & Photo Scan",
                accent = extras.emerald,
                onClick = onOpenNutrition,
                testTag = "hub_nutrition_card",
            )
        }
        item {
            HubModuleCard(
                icon = Icons.Rounded.MonitorWeight,
                title = "Body Analysis & BMI",
                summary = String.format(Locale.getDefault(), "%.1f kg · BMI %.1f · %d records", state.latestWeightKg, state.bmi, state.bodyMetrics.size),
                badge = "Weight · Body Fat",
                accent = extras.weight,
                onClick = onOpenBody,
                testTag = "hub_body_card",
            )
        }
        item {
            HubModuleCard(
                icon = Icons.Rounded.MedicalServices,
                title = "Medical Records & Vitals",
                summary = "${state.vitals.size} vital readings · ${state.medicalDocs.size} vault docs · ${state.reminders.count { it.category == "Medicine" }} meds",
                badge = "BP · Glucose · Vault",
                accent = extras.heart,
                onClick = onOpenMedical,
                testTag = "hub_medical_card",
            )
        }
        item {
            HubModuleCard(
                icon = Icons.Rounded.SelfImprovement,
                title = "Habits, Mood & Calendar",
                summary = "${state.habits.size} active habits · ${state.moodEntries.size} journal entries",
                badge = "Stress · Streaks",
                accent = extras.electricBlue,
                onClick = onOpenHabitsMood,
                testTag = "hub_habits_card",
            )
        }
        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
private fun HubModuleCard(
    icon: ImageVector,
    title: String,
    summary: String,
    badge: String,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth().testTag(testTag),
        accentBorder = accent,
        onClick = onClick,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MetricIconBadge(icon = icon, tint = accent, size = 48.dp, iconSize = 24.dp)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                Spacer(modifier = Modifier.height(2.dp))
                Text(summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(6.dp))
                StatusPill(text = badge, color = accent)
            }
        }
    }
}

@Composable
fun SleepTrackingScreen(
    state: HealthUiState,
    onBack: () -> Unit,
    onLogSleep: (bedtime: String, wake: String, totalMin: Int, deepMin: Int, lightMin: Int, remMin: Int, quality: Int, notes: String) -> Unit,
    onDeleteSleep: (SleepRecordEntity) -> Unit,
    onUpdateSchedule: (bedtime: String, wake: String) -> Unit,
) {
    val extras = LocalHealthColors.current
    var showLogDialog by remember { mutableStateOf(false) }
    var showScheduleDialog by remember { mutableStateOf(false) }
    val latest = state.latestSleep

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            ScreenTopHeader(
                title = "Sleep Tracking",
                subtitle = "Stages, quality trends & bedtime schedule",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { showScheduleDialog = true }) {
                        Icon(Icons.Rounded.Schedule, contentDescription = "Edit sleep schedule", tint = extras.sleep)
                    }
                    IconButton(onClick = { showLogDialog = true }, modifier = Modifier.testTag("add_sleep_button")) {
                        Icon(Icons.Rounded.Add, contentDescription = "Log sleep", tint = extras.emerald)
                    }
                },
            )
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), accentBorder = extras.sleep) {
                if (latest != null) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            StatusPill("LATEST SLEEP", extras.sleep)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("${latest.totalMinutes / 60}h ${latest.totalMinutes % 60}m", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.onBackground)
                            Text("${latest.bedtimeLabel} → ${latest.wakeLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        ScoreRingGauge(
                            score = latest.qualityScore,
                            label = "Quality",
                            size = 108.dp,
                            strokeWidth = 9.dp,
                            startColor = extras.sleep,
                            endColor = extras.electricBlue,
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    val total = latest.totalMinutes.coerceAtLeast(1).toFloat()
                    Row(modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(999.dp))) {
                        Box(modifier = Modifier.weight((latest.deepMinutes / total).coerceAtLeast(0.01f)).fillMaxSize().background(extras.sleep))
                        Box(modifier = Modifier.weight((latest.lightMinutes / total).coerceAtLeast(0.01f)).fillMaxSize().background(extras.electricBlue))
                        Box(modifier = Modifier.weight((latest.remMinutes / total).coerceAtLeast(0.01f)).fillMaxSize().background(extras.emerald))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Deep: ${latest.deepMinutes}m", style = MaterialTheme.typography.labelSmall, color = extras.sleep)
                        Text("Light: ${latest.lightMinutes}m", style = MaterialTheme.typography.labelSmall, color = extras.electricBlue)
                        Text("REM: ${latest.remMinutes}m", style = MaterialTheme.typography.labelSmall, color = extras.emerald)
                    }
                } else {
                    EmptyStatePanel(
                        icon = Icons.Rounded.NightlightRound,
                        title = "No sleep recorded yet",
                        message = "Log your bedtime, wake time, and sleep stages to see quality scores and trends.",
                        accent = extras.sleep,
                        actionLabel = "Log Last Night's Sleep",
                        onAction = { showLogDialog = true },
                    )
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                SectionHeader("Sleep Schedule", "Edit", { showScheduleDialog = true })
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Target Bedtime: ${state.prefs.sleepBedtime}  ·  Wake: ${state.prefs.sleepWakeTime}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Daily Goal: ${state.prefs.dailySleepGoalMinutes / 60}h ${state.prefs.dailySleepGoalMinutes % 60}m",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (state.sleepRecords.isNotEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Sleep Duration Trend", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(modifier = Modifier.height(10.dp))
                    val trend = state.sleepRecords.take(7).reversed()
                    InteractiveBarChart(
                        labels = trend.map { it.dateKey.takeLast(5) },
                        values = trend.map { it.totalMinutes / 60f },
                        unit = "hrs",
                        barColor = extras.sleep,
                        secondaryColor = extras.electricBlue,
                    )
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Sleep Improvement Tips", style = MaterialTheme.typography.titleMedium, color = extras.electricBlue)
                Spacer(modifier = Modifier.height(6.dp))
                Text("• Keep the bedroom cool, dark, and quiet for deeper restorative sleep.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("• Avoid caffeine after mid-afternoon and step away from bright screens before bed.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("• Consistency matters: aim to wake up within 30 minutes of your schedule daily.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        items(state.sleepRecords, key = { it.id }) { record ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${record.dateKey} · ${record.totalMinutes / 60}h ${record.totalMinutes % 60}m", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                        Text("${record.bedtimeLabel} → ${record.wakeLabel} · Quality ${record.qualityScore}/100", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onDeleteSleep(record) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete sleep record", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(10.dp)) }
    }

    if (showLogDialog) {
        LogSleepDialog(
            defaultBed = state.prefs.sleepBedtime,
            defaultWake = state.prefs.sleepWakeTime,
            onDismiss = { showLogDialog = false },
            onSave = { b, w, tot, d, l, r, q, n ->
                onLogSleep(b, w, tot, d, l, r, q, n)
                showLogDialog = false
            },
        )
    }
    if (showScheduleDialog) {
        var bed by remember { mutableStateOf(state.prefs.sleepBedtime) }
        var wake by remember { mutableStateOf(state.prefs.sleepWakeTime) }
        AlertDialog(
            onDismissRequest = { showScheduleDialog = false },
            title = { Text("Sleep Schedule") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = bed, onValueChange = { bed = it }, label = { Text("Bedtime") }, singleLine = true)
                    OutlinedTextField(value = wake, onValueChange = { wake = it }, label = { Text("Wake Time") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateSchedule(bed, wake)
                    showScheduleDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showScheduleDialog = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun LogSleepDialog(
    defaultBed: String,
    defaultWake: String,
    onDismiss: () -> Unit,
    onSave: (String, String, Int, Int, Int, Int, Int, String) -> Unit,
) {
    var bedtime by remember { mutableStateOf(defaultBed) }
    var wake by remember { mutableStateOf(defaultWake) }
    var hoursText by remember { mutableStateOf("7.5") }
    var deepText by remember { mutableStateOf("90") }
    var remText by remember { mutableStateOf("110") }
    var qualityText by remember { mutableStateOf("82") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Sleep") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = bedtime, onValueChange = { bedtime = it }, label = { Text("Bedtime") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = wake, onValueChange = { wake = it }, label = { Text("Wake") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = hoursText, onValueChange = { hoursText = it }, label = { Text("Hours") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = qualityText, onValueChange = { qualityText = it.filter(Char::isDigit) }, label = { Text("Quality 0-100") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = deepText, onValueChange = { deepText = it.filter(Char::isDigit) }, label = { Text("Deep (min)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = remText, onValueChange = { remText = it.filter(Char::isDigit) }, label = { Text("REM (min)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), singleLine = true)
                }
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes (optional)") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                val totalMin = ((hoursText.toFloatOrNull() ?: 7f) * 60).toInt().coerceIn(30, 960)
                val deep = (deepText.toIntOrNull() ?: 80).coerceIn(0, totalMin)
                val rem = (remText.toIntOrNull() ?: 100).coerceIn(0, totalMin - deep)
                val light = (totalMin - deep - rem).coerceAtLeast(0)
                onSave(bedtime, wake, totalMin, deep, light, rem, qualityText.toIntOrNull() ?: 80, notes)
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
fun NutritionTrackingScreen(
    state: HealthUiState,
    foodScanResult: AiFoodEstimate?,
    foodScanLoading: Boolean,
    onBack: () -> Unit,
    onScanFood: (Uri?, String) -> Unit,
    onClearScan: () -> Unit,
    onLogMeal: (mealType: String, name: String, calories: Int, protein: Float, carbs: Float, fat: Float, photoUri: String?, aiEstimated: Boolean) -> Unit,
    onDeleteMeal: (MealEntity) -> Unit,
) {
    val extras = LocalHealthColors.current
    var showLogDialog by remember { mutableStateOf(false) }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var scanHint by remember { mutableStateOf("") }
    var mealFilter by remember { mutableStateOf("All") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedPhotoUri = uri
            onScanFood(uri, scanHint)
        }
    }

    val filteredMeals = if (mealFilter == "All") state.todayMeals else state.todayMeals.filter { it.mealType == mealFilter }
    val proteinGoal = (state.prefs.dailyCalorieGoal * 0.25f / 4f).coerceAtLeast(50f)
    val carbsGoal = (state.prefs.dailyCalorieGoal * 0.45f / 4f).coerceAtLeast(100f)
    val fatGoal = (state.prefs.dailyCalorieGoal * 0.30f / 9f).coerceAtLeast(40f)

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            ScreenTopHeader(
                title = "Nutrition",
                subtitle = "Macros, meals & AI food photo scanner",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { showLogDialog = true }, modifier = Modifier.testTag("add_meal_button")) {
                        Icon(Icons.Rounded.Add, contentDescription = "Log meal", tint = extras.emerald)
                    }
                },
            )
        }

        // Macro Summary Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), accentBorder = extras.emerald) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        StatusPill("DAILY CALORIES", extras.emerald)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("${state.todayCaloriesConsumed} kcal", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.onBackground)
                        Text(
                            "Goal ${state.prefs.dailyCalorieGoal} · Left ${(state.prefs.dailyCalorieGoal - state.todayCaloriesConsumed).coerceAtLeast(0)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    ScoreRingGauge(
                        score = ((state.todayCaloriesConsumed.toFloat() / state.prefs.dailyCalorieGoal.coerceAtLeast(1)) * 100).toInt().coerceIn(0, 100),
                        label = "% Goal",
                        size = 104.dp,
                        strokeWidth = 9.dp,
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                MacroBar("Protein", state.todayProteinG, proteinGoal, extras.electricBlue)
                Spacer(modifier = Modifier.height(8.dp))
                MacroBar("Carbs", state.todayCarbsG, carbsGoal, extras.emerald)
                Spacer(modifier = Modifier.height(8.dp))
                MacroBar("Fat", state.todayFatG, fatGoal, extras.energy)
            }
        }

        // AI Food Photo Scanner Card (uses zero-permission Android Photo Picker)
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), accentBorder = extras.electricBlue) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MetricIconBadge(icon = Icons.Rounded.CameraAlt, tint = extras.electricBlue)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("AI Food Photo Scanner", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                        Text("Pick a meal photo to estimate calories & macros", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                FirebaseNoticeBanner(
                    text = "Sample preview estimator — connect Firebase AI Logic for live Gemini photo nutrition analysis.",
                    isAi = true,
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = scanHint,
                    onValueChange = { scanHint = it },
                    label = { Text("Meal hint (optional, e.g. Chicken salad)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.weight(1f).testTag("pick_food_photo_button"),
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pick Photo")
                    }
                    OutlinedButton(
                        onClick = { onScanFood(null, scanHint) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Estimate Text")
                    }
                }
                if (foodScanLoading) {
                    Spacer(modifier = Modifier.height(12.dp))
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                }
                if (foodScanResult != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    if (selectedPhotoUri != null) {
                        AsyncImage(
                            model = selectedPhotoUri,
                            contentDescription = "Selected meal photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(14.dp)),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Text("${foodScanResult.mealName} — ${foodScanResult.calories} kcal", style = MaterialTheme.typography.titleMedium, color = extras.emerald)
                    Text(
                        String.format(Locale.getDefault(), "P: %.0fg  ·  C: %.0fg  ·  F: %.0fg", foodScanResult.proteinG, foodScanResult.carbsG, foodScanResult.fatG),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(foodScanResult.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                onLogMeal("Lunch", foodScanResult.mealName, foodScanResult.calories, foodScanResult.proteinG, foodScanResult.carbsG, foodScanResult.fatG, selectedPhotoUri?.toString(), true)
                                selectedPhotoUri = null
                            },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save Meal")
                        }
                        TextButton(onClick = {
                            onClearScan()
                            selectedPhotoUri = null
                        }) { Text("Dismiss") }
                    }
                }
            }
        }

        // Meal History
        item {
            SectionHeader("Today's Meals", "+ Add Meal", { showLogDialog = true })
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("All", "Breakfast", "Lunch", "Dinner", "Snack")) { type ->
                    FilterChip(selected = mealFilter == type, onClick = { mealFilter = type }, label = { Text(type) })
                }
            }
        }
        if (filteredMeals.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.Restaurant,
                    title = "No meals logged today",
                    message = "Add a meal manually or pick a food photo above to track calories and macros.",
                    accent = extras.emerald,
                    actionLabel = "Log Meal",
                    onAction = { showLogDialog = true },
                )
            }
        } else {
            items(filteredMeals, key = { it.id }) { meal ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(meal.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                                if (meal.aiEstimated) StatusPill("Sample Est.", extras.electricBlue)
                            }
                            Text(
                                "${meal.mealType} · ${meal.calories} kcal · P ${meal.proteinG.toInt()}g · C ${meal.carbsG.toInt()}g · F ${meal.fatG.toInt()}g",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { onDeleteMeal(meal) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete meal", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(10.dp)) }
    }

    if (showLogDialog) {
        LogMealDialog(
            onDismiss = { showLogDialog = false },
            onSave = { t, n, c, p, cb, f ->
                onLogMeal(t, n, c, p, cb, f, null, false)
                showLogDialog = false
            },
        )
    }
}

@Composable
private fun MacroBar(label: String, value: Float, goal: Float, color: Color) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onBackground)
            Text("${value.toInt()}g / ${goal.toInt()}g", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { (value / goal).coerceIn(0f, 1f) },
            color = color,
            trackColor = color.copy(alpha = 0.16f),
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)),
        )
    }
}

@Composable
private fun LogMealDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Int, Float, Float, Float) -> Unit,
) {
    var mealType by remember { mutableStateOf("Breakfast") }
    var name by remember { mutableStateOf("") }
    var cal by remember { mutableStateOf("400") }
    var protein by remember { mutableStateOf("20") }
    var carbs by remember { mutableStateOf("45") }
    var fat by remember { mutableStateOf("12") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Meal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("Breakfast", "Lunch", "Dinner", "Snack")) { t ->
                        FilterChip(selected = mealType == t, onClick = { mealType = t }, label = { Text(t) })
                    }
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Meal name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = cal, onValueChange = { cal = it.filter(Char::isDigit) }, label = { Text("Calories (kcal)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = protein, onValueChange = { protein = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("P (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = carbs, onValueChange = { carbs = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("C (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = fat, onValueChange = { fat = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("F (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f), singleLine = true)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    mealType,
                    name.trim().ifEmpty { "$mealType meal" },
                    cal.toIntOrNull() ?: 0,
                    protein.toFloatOrNull() ?: 0f,
                    carbs.toFloatOrNull() ?: 0f,
                    fat.toFloatOrNull() ?: 0f,
                )
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
