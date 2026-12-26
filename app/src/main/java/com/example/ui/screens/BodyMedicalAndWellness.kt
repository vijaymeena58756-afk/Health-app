package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.BodyMetricEntity
import com.example.data.HabitEntity
import com.example.data.HealthUiState
import com.example.data.MedicalDocEntity
import com.example.data.MoodEntryEntity
import com.example.data.ReminderEntity
import com.example.data.VitalRecordEntity
import com.example.data.lastNDates
import com.example.data.shortDayLabel
import com.example.data.todayKey
import com.example.ui.components.BmiGaugeBar
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.GlassCard
import com.example.ui.components.MetricIconBadge
import com.example.ui.components.ScreenTopHeader
import com.example.ui.components.SectionHeader
import com.example.ui.components.SmoothLineChart
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalHealthColors
import java.util.Locale

@Composable
fun BodyAnalysisScreen(
    state: HealthUiState,
    onBack: () -> Unit,
    onLogBodyMetric: (weightKg: Float, bodyFat: Float?, chest: Float?, waist: Float?, hips: Float?, notes: String) -> Unit,
    onDeleteBodyMetric: (BodyMetricEntity) -> Unit,
) {
    val extras = LocalHealthColors.current
    var showLogDialog by remember { mutableStateOf(false) }
    val bmi = state.bmi
    val bmiCategory = when {
        bmi < 18.5f -> "Underweight" to extras.electricBlue
        bmi < 25f -> "Healthy" to extras.emerald
        bmi < 30f -> "Overweight" to extras.energy
        else -> "High" to extras.heart
    }
    val (lowHealthy, highHealthy) = state.healthyWeightRangeKg

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            ScreenTopHeader(
                title = "Body Analysis",
                subtitle = "BMI, weight progress & body measurements",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { showLogDialog = true }, modifier = Modifier.testTag("add_body_metric_button")) {
                        Icon(Icons.Rounded.Add, contentDescription = "Log body measurement", tint = extras.weight)
                    }
                },
            )
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), accentBorder = bmiCategory.second) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        StatusPill("BMI CALCULATOR", bmiCategory.second)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(String.format(Locale.getDefault(), "%.1f", bmi), style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.onBackground)
                        Text(bmiCategory.first, style = MaterialTheme.typography.titleMedium, color = bmiCategory.second)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(String.format(Locale.getDefault(), "%.1f kg", state.latestWeightKg), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
                        Text(String.format(Locale.getDefault(), "Height %.0f cm", state.prefs.heightCm), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(String.format(Locale.getDefault(), "Target %.1f kg", state.prefs.targetWeightKg), style = MaterialTheme.typography.bodySmall, color = extras.emerald)
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                BmiGaugeBar(bmi = bmi)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    String.format(Locale.getDefault(), "Estimated healthy weight range: %.1f – %.1f kg", lowHealthy, highHealthy),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (state.bodyMetrics.isNotEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Weight Progress", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(modifier = Modifier.height(10.dp))
                    val trend = state.bodyMetrics.take(10).reversed()
                    SmoothLineChart(
                        labels = trend.map { it.dateKey.takeLast(5) },
                        values = trend.map { it.weightKg },
                        lineColor = extras.weight,
                    )
                }
            }
        }

        item { SectionHeader("Measurement History", "+ Log", { showLogDialog = true }) }
        if (state.bodyMetrics.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.MonitorWeight,
                    title = "No body measurements logged",
                    message = "Log your weight, body fat %, chest, waist, and hips to visualize progress charts.",
                    accent = extras.weight,
                    actionLabel = "Log Measurement",
                    onAction = { showLogDialog = true },
                )
            }
        } else {
            items(state.bodyMetrics, key = { it.id }) { m ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(String.format(Locale.getDefault(), "%.1f kg  ·  %s", m.weightKg, m.dateKey), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                            val details = buildList {
                                m.bodyFatPercent?.let { add("Body fat ${it}%") }
                                m.waistCm?.let { add("Waist ${it}cm") }
                                m.chestCm?.let { add("Chest ${it}cm") }
                                m.hipsCm?.let { add("Hips ${it}cm") }
                            }.joinToString(" · ")
                            if (details.isNotEmpty()) {
                                Text(details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        IconButton(onClick = { onDeleteBodyMetric(m) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete measurement", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(10.dp)) }
    }

    if (showLogDialog) {
        var weight by remember { mutableStateOf(state.latestWeightKg.toString()) }
        var bodyFat by remember { mutableStateOf("") }
        var chest by remember { mutableStateOf("") }
        var waist by remember { mutableStateOf("") }
        var hips by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showLogDialog = false },
            title = { Text("Log Body Measurement") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = weight, onValueChange = { weight = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("Weight (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = bodyFat, onValueChange = { bodyFat = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("Body Fat %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = waist, onValueChange = { waist = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("Waist (cm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = chest, onValueChange = { chest = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("Chest (cm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = hips, onValueChange = { hips = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("Hips (cm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f), singleLine = true)
                    }
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes (optional)") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    val w = weight.toFloatOrNull() ?: return@Button
                    onLogBodyMetric(w, bodyFat.toFloatOrNull(), chest.toFloatOrNull(), waist.toFloatOrNull(), hips.toFloatOrNull(), notes)
                    showLogDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showLogDialog = false }) { Text("Cancel") } },
        )
    }
}

@Composable
fun MedicalRecordsScreen(
    state: HealthUiState,
    onBack: () -> Unit,
    onLogVital: (type: String, primary: Float, secondary: Float?, unit: String, notes: String) -> Unit,
    onDeleteVital: (VitalRecordEntity) -> Unit,
    onAddDoc: (title: String, category: String, fileUri: String, notes: String) -> Unit,
    onDeleteDoc: (MedicalDocEntity) -> Unit,
    onAddReminder: (title: String, category: String, timeLabel: String, note: String) -> Unit,
    onToggleReminder: (ReminderEntity) -> Unit,
    onDeleteReminder: (ReminderEntity) -> Unit,
) {
    val extras = LocalHealthColors.current
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf("Vitals") }
    var showVitalDialog by remember { mutableStateOf(false) }
    var showDocDialog by remember { mutableStateOf(false) }
    var showMedDialog by remember { mutableStateOf(false) }
    var pendingDocUri by remember { mutableStateOf("") }

    val docPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) {}
            pendingDocUri = uri.toString()
            showDocDialog = true
        }
    }

    val photoDocPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pendingDocUri = uri.toString()
            showDocDialog = true
        }
    }

    val medReminders = state.reminders.filter { it.category == "Medicine" }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            ScreenTopHeader(
                title = "Medical & Vitals",
                subtitle = "Manual vitals, Health Vault & medicine reminders",
                onBack = onBack,
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("Vitals", "Vault", "Medicines")) { tab ->
                    FilterChip(selected = activeTab == tab, onClick = { activeTab = tab }, label = { Text(tab) })
                }
            }
        }

        when (activeTab) {
            "Vitals" -> {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Manual Measurement Log — HealthSync displays live readings only when supported by connected wearables. Enter your readings manually below.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(onClick = { showVitalDialog = true }, modifier = Modifier.fillMaxWidth().testTag("log_vital_button")) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Log Vital Reading")
                        }
                    }
                }
                if (state.vitals.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            icon = Icons.Rounded.MedicalServices,
                            title = "No vital readings logged",
                            message = "Track heart rate, blood pressure, glucose, SpO2, and body temperature with timestamps.",
                            accent = extras.heart,
                            actionLabel = "Log First Reading",
                            onAction = { showVitalDialog = true },
                        )
                    }
                } else {
                    items(state.vitals, key = { it.id }) { v ->
                        val statusColor = when (v.status) {
                            "High", "Low" -> extras.heart
                            "Elevated", "Monitor" -> extras.energy
                            else -> extras.emerald
                        }
                        val formatted = if (v.secondaryValue != null) "${v.primaryValue.toInt()}/${v.secondaryValue.toInt()} ${v.unit}"
                        else String.format(Locale.getDefault(), "%.1f %s", v.primaryValue, v.unit)
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(v.type.replace('_', ' '), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                                        StatusPill(v.status, statusColor)
                                    }
                                    Text("$formatted · ${v.dateKey} · ${v.source}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (v.notes.isNotBlank()) Text(v.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { onDeleteVital(v) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete vital", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
            "Vault" -> {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { docPicker.launch(arrayOf("application/pdf", "image/*")) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add PDF/File")
                        }
                        OutlinedButton(
                            onClick = { photoDocPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Prescription")
                        }
                    }
                }
                if (state.medicalDocs.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            icon = Icons.Rounded.Description,
                            title = "Personal Health Vault is empty",
                            message = "Store references to lab reports, prescriptions, and imaging documents locally on your device.",
                            accent = extras.electricBlue,
                        )
                    }
                } else {
                    items(state.medicalDocs, key = { it.id }) { doc ->
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                MetricIconBadge(Icons.Rounded.Description, extras.electricBlue)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(doc.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                                    Text(doc.category, style = MaterialTheme.typography.bodySmall, color = extras.electricBlue)
                                    if (doc.notes.isNotBlank()) Text(doc.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { onDeleteDoc(doc) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete document", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
            "Medicines" -> {
                item {
                    Button(onClick = { showMedDialog = true }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.Medication, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Medicine Reminder")
                    }
                }
                if (medReminders.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            icon = Icons.Rounded.Medication,
                            title = "No medicine reminders",
                            message = "Schedule daily medications or supplements with dosage notes and time labels.",
                            accent = extras.emerald,
                            actionLabel = "Add Medicine",
                            onAction = { showMedDialog = true },
                        )
                    }
                } else {
                    items(medReminders, key = { it.id }) { rem ->
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rem.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                                    Text("${rem.timeLabel} · ${rem.note.ifBlank { "No dosage note" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(checked = rem.enabled, onCheckedChange = { onToggleReminder(rem) })
                                IconButton(onClick = { onDeleteReminder(rem) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete reminder", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(10.dp)) }
    }

    if (showVitalDialog) {
        LogVitalDialog(
            onDismiss = { showVitalDialog = false },
            onSave = { t, p, s, u, n ->
                onLogVital(t, p, s, u, n)
                showVitalDialog = false
            },
        )
    }

    if (showDocDialog) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Lab Report") }
        var notes by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showDocDialog = false },
            title = { Text("Save to Health Vault") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Document Title") }, singleLine = true)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Lab Report", "Prescription", "Imaging", "Insurance")) { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                        }
                    }
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes (optional)") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    onAddDoc(title.ifBlank { category }, category, pendingDocUri, notes)
                    showDocDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showDocDialog = false }) { Text("Cancel") } },
        )
    }

    if (showMedDialog) {
        var title by remember { mutableStateOf("") }
        var time by remember { mutableStateOf("08:00 AM") }
        var dose by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showMedDialog = false },
            title = { Text("Add Medicine Reminder") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Medicine Name") }, singleLine = true)
                    OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Reminder Time") }, singleLine = true)
                    OutlinedTextField(value = dose, onValueChange = { dose = it }, label = { Text("Dosage / Instructions") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        onAddReminder(title, "Medicine", time, dose)
                        showMedDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showMedDialog = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun LogVitalDialog(
    onDismiss: () -> Unit,
    onSave: (String, Float, Float?, String, String) -> Unit,
) {
    val types = listOf("HEART_RATE" to "bpm", "BLOOD_PRESSURE" to "mmHg", "BLOOD_GLUCOSE" to "mg/dL", "SPO2" to "%", "TEMPERATURE" to "°C")
    var selected by remember { mutableStateOf(types.first()) }
    var primary by remember { mutableStateOf("") }
    var secondary by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Manual Vital") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(types) { t ->
                        FilterChip(
                            selected = selected.first == t.first,
                            onClick = { selected = t },
                            label = { Text(t.first.replace('_', ' ')) },
                        )
                    }
                }
                OutlinedTextField(
                    value = primary,
                    onValueChange = { primary = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text(if (selected.first == "BLOOD_PRESSURE") "Systolic (${selected.second})" else "Value (${selected.second})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (selected.first == "BLOOD_PRESSURE") {
                    OutlinedTextField(
                        value = secondary,
                        onValueChange = { secondary = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Diastolic (mmHg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes (optional)") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                val p = primary.toFloatOrNull() ?: return@Button
                onSave(selected.first, p, if (selected.first == "BLOOD_PRESSURE") secondary.toFloatOrNull() else null, selected.second, notes)
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
fun WellnessHabitsMoodScreen(
    state: HealthUiState,
    onBack: () -> Unit,
    onSelectDate: (String) -> Unit,
    onAddHabit: (title: String, target: String) -> Unit,
    onToggleHabit: (HabitEntity) -> Unit,
    onDeleteHabit: (HabitEntity) -> Unit,
    onLogMood: (mood: String, stress: Int, note: String) -> Unit,
    onDeleteMood: (MoodEntryEntity) -> Unit,
) {
    val extras = LocalHealthColors.current
    val today = todayKey()
    var showHabitDialog by remember { mutableStateOf(false) }
    var showMoodDialog by remember { mutableStateOf(false) }
    val dates = lastNDates(7)

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            ScreenTopHeader(
                title = "Habits & Mood",
                subtitle = "Health Calendar, daily streaks & stress journal",
                onBack = onBack,
            )
        }
        // Health Calendar Strip
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Health Calendar", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    dates.forEach { key ->
                        val selected = state.selectedDateKey == key
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) extras.emerald.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .clickable { onSelectDate(key) }
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(shortDayLabel(key), style = MaterialTheme.typography.labelSmall, color = if (selected) extras.emerald else MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(key.takeLast(2), style = MaterialTheme.typography.titleSmall, color = if (selected) extras.emerald else MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        // Daily Habit Tracker
        item { SectionHeader("Daily Habits", "+ Add Habit", { showHabitDialog = true }) }
        if (state.habits.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.CheckCircle,
                    title = "No habits yet",
                    message = "Create healthy daily habits like stretching, journaling, or vitamin reminders to build streaks.",
                    accent = extras.emerald,
                    actionLabel = "Add Habit",
                    onAction = { showHabitDialog = true },
                )
            }
        } else {
            items(state.habits, key = { it.id }) { habit ->
                val done = habit.lastCompletedDate == today
                GlassCard(modifier = Modifier.fillMaxWidth(), onClick = { onToggleHabit(habit) }) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = if (done) "Completed" else "Mark done",
                            tint = if (done) extras.emerald else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(28.dp),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(habit.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                            Text("${habit.targetLabel} · ${habit.streak} day streak", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onDeleteHabit(habit) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete habit", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        // Mood & Stress Journal
        item { SectionHeader("Mood & Stress Journal", "+ Log Mood", { showMoodDialog = true }) }
        if (state.moodEntries.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.Mood,
                    title = "No mood entries yet",
                    message = "Check in with your mood and stress level (1–10) to spot patterns alongside sleep and readiness.",
                    accent = extras.electricBlue,
                    actionLabel = "Log Mood",
                    onAction = { showMoodDialog = true },
                )
            }
        } else {
            items(state.moodEntries, key = { it.id }) { entry ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(entry.mood, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                                StatusPill("Stress ${entry.stressLevel}/10", if (entry.stressLevel >= 7) extras.heart else extras.electricBlue)
                            }
                            Text(entry.dateKey, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (entry.note.isNotBlank()) Text(entry.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onDeleteMood(entry) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete mood entry", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(10.dp)) }
    }

    if (showHabitDialog) {
        var title by remember { mutableStateOf("") }
        var target by remember { mutableStateOf("Daily") }
        AlertDialog(
            onDismissRequest = { showHabitDialog = false },
            title = { Text("New Daily Habit") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Habit Name") }, singleLine = true)
                    OutlinedTextField(value = target, onValueChange = { target = it }, label = { Text("Target (e.g. 10 min)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        onAddHabit(title, target.ifBlank { "Daily" })
                        showHabitDialog = false
                    }
                }) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showHabitDialog = false }) { Text("Cancel") } },
        )
    }

    if (showMoodDialog) {
        var mood by remember { mutableStateOf("Good") }
        var stress by remember { mutableFloatStateOf(4f) }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showMoodDialog = false },
            title = { Text("Mood & Stress Check-In") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Great", "Good", "Okay", "Stressed", "Low")) { m ->
                            FilterChip(selected = mood == m, onClick = { mood = m }, label = { Text(m) })
                        }
                    }
                    Text("Stress Level: ${stress.toInt()} / 10", style = MaterialTheme.typography.labelMedium)
                    Slider(value = stress, onValueChange = { stress = it }, valueRange = 1f..10f, steps = 8)
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Journal note (optional)") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    onLogMood(mood, stress.toInt(), note)
                    showMoodDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showMoodDialog = false }) { Text("Cancel") } },
        )
    }
}
