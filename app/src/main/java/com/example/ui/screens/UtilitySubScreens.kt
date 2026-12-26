package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.EmergencyContactEntity
import com.example.data.FamilyMemberEntity
import com.example.data.HealthUiState
import com.example.data.ReminderEntity
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FirebaseNoticeBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.MetricIconBadge
import com.example.ui.components.ScreenTopHeader
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalHealthColors

@Composable
fun NotificationsScreen(
    state: HealthUiState,
    onBack: () -> Unit,
    onAddReminder: (title: String, category: String, timeLabel: String, note: String) -> Unit,
    onToggleReminder: (ReminderEntity) -> Unit,
    onDeleteReminder: (ReminderEntity) -> Unit,
    onMarkAllRead: () -> Unit,
    onClearNotifications: () -> Unit,
) {
    val extras = LocalHealthColors.current
    var showAddDialog by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {}

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            ScreenTopHeader(
                title = "Notifications",
                subtitle = "Reminders for water, medicine, walks & sleep",
                onBack = onBack,
                actions = {
                    if (state.unreadNotificationsCount > 0) {
                        IconButton(onClick = onMarkAllRead) {
                            Icon(Icons.Rounded.DoneAll, contentDescription = "Mark all read", tint = extras.emerald)
                        }
                    }
                    IconButton(onClick = { showAddDialog = true }, modifier = Modifier.testTag("add_reminder_button")) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add reminder", tint = extras.electricBlue)
                    }
                },
            )
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            item {
                OutlinedButton(
                    onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Allow Android Notification Permission")
                }
            }
        }

        item { SectionHeader("Smart Reminders", "+ Add", { showAddDialog = true }) }
        if (state.reminders.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.Notifications,
                    title = "No reminders scheduled",
                    message = "Set reminders for water intake, walking breaks, workouts, sleep bedtime, and medicines.",
                    accent = extras.electricBlue,
                    actionLabel = "Add Reminder",
                    onAction = { showAddDialog = true },
                )
            }
        } else {
            items(state.reminders, key = { it.id }) { rem ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(rem.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                                StatusPill(rem.category, extras.electricBlue)
                            }
                            Text("${rem.timeLabel}${if (rem.note.isNotBlank()) " · ${rem.note}" else ""}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = rem.enabled, onCheckedChange = { onToggleReminder(rem) })
                        IconButton(onClick = { onDeleteReminder(rem) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete reminder", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Activity Alerts (${state.notifications.size})",
                actionLabel = if (state.notifications.isNotEmpty()) "Clear" else null,
                onAction = if (state.notifications.isNotEmpty()) onClearNotifications else null,
            )
        }
        if (state.notifications.isEmpty()) {
            item {
                Text("No alerts yet. Goal completions and reading checks appear here.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            items(state.notifications, key = { it.id }) { n ->
                GlassCard(modifier = Modifier.fillMaxWidth(), accentBorder = if (!n.read) extras.emerald else null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(n.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
                            Text(n.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        StatusPill(n.category, if (n.category == "Alert") extras.heart else extras.emerald)
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(10.dp)) }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Water") }
        var time by remember { mutableStateOf("09:00 AM") }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Reminder") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Water", "Medicine", "Walk", "Workout", "Sleep", "Summary")) { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Time (e.g. 09:00 AM)") }, singleLine = true)
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note (optional)") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    onAddReminder(title.ifBlank { "$category Reminder" }, category, time, note)
                    showAddDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } },
        )
    }
}

@Composable
fun FamilyHealthScreen(
    state: HealthUiState,
    onBack: () -> Unit,
    onAddMember: (name: String, relation: String, age: Int, bloodGroup: String, allergies: String) -> Unit,
    onDeleteMember: (FamilyMemberEntity) -> Unit,
) {
    val extras = LocalHealthColors.current
    var showAdd by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            ScreenTopHeader(
                title = "Family Health",
                subtitle = "Local profiles for loved ones",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { showAdd = true }, modifier = Modifier.testTag("add_family_button")) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add family member", tint = extras.emerald)
                    }
                },
            )
        }
        if (state.familyMembers.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.FamilyRestroom,
                    title = "No family profiles yet",
                    message = "Save quick reference health cards for family members including age, blood group, and allergies.",
                    accent = extras.weight,
                    actionLabel = "Add Member",
                    onAction = { showAdd = true },
                )
            }
        } else {
            items(state.familyMembers, key = { it.id }) { m ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        MetricIconBadge(Icons.Rounded.FamilyRestroom, extras.weight)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${m.name} (${m.relation})", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                            Text("Age ${m.age} · Blood: ${m.bloodGroup.ifBlank { "—" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (m.allergies.isNotBlank()) {
                                Text("Allergies: ${m.allergies}", style = MaterialTheme.typography.bodySmall, color = extras.heart)
                            }
                        }
                        IconButton(onClick = { onDeleteMember(m) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove member", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var relation by remember { mutableStateOf("Parent") }
        var age by remember { mutableStateOf("55") }
        var blood by remember { mutableStateOf("") }
        var allergies by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add Family Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true)
                    OutlinedTextField(value = relation, onValueChange = { relation = it }, label = { Text("Relation") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = age, onValueChange = { age = it.filter(Char::isDigit) }, label = { Text("Age") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = blood, onValueChange = { blood = it }, label = { Text("Blood Group") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    OutlinedTextField(value = allergies, onValueChange = { allergies = it }, label = { Text("Allergies (optional)") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        onAddMember(name, relation, age.toIntOrNull() ?: 30, blood, allergies)
                        showAdd = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } },
        )
    }
}

@Composable
fun EmergencySosScreen(
    state: HealthUiState,
    onBack: () -> Unit,
    onAddContact: (name: String, relation: String, phone: String) -> Unit,
    onDeleteContact: (EmergencyContactEntity) -> Unit,
) {
    val extras = LocalHealthColors.current
    val context = LocalContext.current
    var showAdd by remember { mutableStateOf(false) }

    fun dial(number: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
        try { context.startActivity(intent) } catch (_: Exception) {}
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { ScreenTopHeader("Emergency SOS", "Medical ID & emergency dial shortcuts", onBack) }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), accentBorder = extras.emergency) {
                Text("Quick Emergency Dial", style = MaterialTheme.typography.titleLarge, color = extras.emergency)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Opens your phone dialer directly — no automatic SMS or location broadcast is sent.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { dial(state.emergencyContacts.firstOrNull()?.phone ?: "911") },
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("sos_dial_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = extras.emergency, contentColor = Color.White),
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = state.emergencyContacts.firstOrNull()?.let { "Call ${it.name} (${it.phone})" } ?: "Dial Emergency (911)",
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Medical ID Card", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Name: ${state.prefs.userName.ifBlank { "Not set" }}", style = MaterialTheme.typography.bodyMedium)
                Text("Blood Type: ${state.prefs.bloodType.ifBlank { "Not set" }}", style = MaterialTheme.typography.bodyMedium)
                Text("Allergies: ${state.prefs.allergies.ifBlank { "None listed" }}", style = MaterialTheme.typography.bodyMedium)
                Text("Conditions: ${state.prefs.medicalConditions.ifBlank { "None listed" }}", style = MaterialTheme.typography.bodyMedium)
            }
        }
        item { SectionHeader("Emergency Contacts", "+ Add", { showAdd = true }) }
        if (state.emergencyContacts.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.Shield,
                    title = "No emergency contacts",
                    message = "Add trusted family or friends for one-tap emergency dialing.",
                    accent = extras.emergency,
                    actionLabel = "Add Contact",
                    onAction = { showAdd = true },
                )
            }
        } else {
            items(state.emergencyContacts, key = { it.id }) { c ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${c.name} (${c.relation})", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                            Text(c.phone, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { dial(c.phone) }) {
                            Icon(Icons.Rounded.Call, contentDescription = "Call ${c.name}", tint = extras.emerald)
                        }
                        IconButton(onClick = { onDeleteContact(c) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete contact", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var relation by remember { mutableStateOf("Family") }
        var phone by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add Emergency Contact") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true)
                    OutlinedTextField(value = relation, onValueChange = { relation = it }, label = { Text("Relation") }, singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank() && phone.isNotBlank()) {
                        onAddContact(name, relation, phone)
                        showAdd = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } },
        )
    }
}

@Composable
fun SettingsPrivacyScreen(
    state: HealthUiState,
    onBack: () -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleMetric: (Boolean) -> Unit,
    onToggleStepSensor: (Boolean) -> Unit,
    onUpdateConsent: (analytics: Boolean, ai: Boolean) -> Unit,
    onExportJson: (Uri) -> Unit,
    onDeleteAllData: () -> Unit,
) {
    val extras = LocalHealthColors.current
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val jsonExporter = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> if (uri != null) onExportJson(uri) }

    val sensorPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onToggleStepSensor(granted)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { ScreenTopHeader("Settings & Privacy", "Preferences, sensors & local data control", onBack) }
        item {
            FirebaseNoticeBanner(
                text = "All data stays stored locally on this device in Room SQLite. Cloud backup, sync, and live Gemini AI require Firebase.",
                isAi = false,
            )
        }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                SettingToggleRow("Dark Mode", "Premium dark navy & neon accents", state.prefs.darkMode, onToggleDarkMode)
                Spacer(modifier = Modifier.height(8.dp))
                SettingToggleRow("Metric Units", "Use kg, cm & km instead of imperial", state.prefs.useMetricUnits, onToggleMetric)
                Spacer(modifier = Modifier.height(8.dp))
                SettingToggleRow(
                    title = "Hardware Step Counter",
                    subtitle = "Read device TYPE_STEP_COUNTER when supported",
                    checked = state.prefs.stepSensorEnabled,
                    onCheckedChange = { enable ->
                        if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            sensorPermLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                        } else {
                            onToggleStepSensor(enable)
                        }
                    },
                )
            }
        }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Consent & Privacy", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))
                SettingToggleRow(
                    "Local Analytics & Trends",
                    "Compute readiness & weekly summaries on device",
                    state.prefs.analyticsConsent,
                ) { onUpdateConsent(it, state.prefs.aiConsent) }
                Spacer(modifier = Modifier.height(8.dp))
                SettingToggleRow(
                    "AI Assistance Context",
                    "Allow summarizing logged metrics for AI prompts",
                    state.prefs.aiConsent,
                ) { onUpdateConsent(state.prefs.analyticsConsent, it) }
            }
        }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { jsonExporter.launch("HealthSync_Backup_${state.selectedDateKey}.json") },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Export Local Data (JSON)")
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier.fillMaxWidth().testTag("delete_all_data_button"),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = extras.heart),
                ) {
                    Icon(Icons.Rounded.DeleteForever, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Delete All Local Data")
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete all local data?") },
            text = { Text("This permanently removes all logged workouts, sleep records, meals, vitals, reminders, and profile settings from this device.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteAllData()
                        showDeleteConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = extras.heart, contentColor = Color.White),
                ) { Text("Delete Everything") }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
