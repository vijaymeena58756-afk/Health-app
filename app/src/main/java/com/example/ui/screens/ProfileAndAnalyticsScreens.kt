package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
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
import com.example.ui.components.ScreenTopHeader
import com.example.ui.components.SmoothLineChart
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalHealthColors
import java.util.Locale

@Composable
fun ProfileScreen(
    state: HealthUiState,
    onToggleDarkMode: (Boolean) -> Unit,
    onSelectPlan: (String) -> Unit,
    onEditProfile: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenFamily: () -> Unit,
    onOpenSos: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val extras = LocalHealthColors.current
    var showPlansDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            ScreenTopHeader(
                title = "Profile",
                subtitle = "Account, analytics, reports & safety",
                actions = {
                    IconButton(onClick = onEditProfile, modifier = Modifier.testTag("profile_edit_button")) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit profile", tint = extras.emerald)
                    }
                },
            )
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), accentBorder = extras.emerald) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BundledAssetImage(
                        resId = R.drawable.img_profile_avatar,
                        contentDescription = "User profile avatar",
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .border(2.dp, extras.emerald.copy(alpha = 0.6f), CircleShape),
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.prefs.userName.ifBlank { "HealthSync User" },
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        if (state.prefs.userEmail.isNotBlank()) {
                            Text(state.prefs.userEmail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        StatusPill(text = "${state.prefs.planTier} Plan", color = extras.electricBlue)
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    ProfileStat(label = "Age", value = "${state.prefs.age}")
                    ProfileStat(label = "Weight", value = String.format(Locale.getDefault(), "%.1f kg", state.latestWeightKg))
                    ProfileStat(label = "BMI", value = String.format(Locale.getDefault(), "%.1f", state.bmi))
                    ProfileStat(label = "Health Age", value = "${state.estimatedHealthAge}")
                }
            }
        }

        // Theme toggle quick card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    MetricIconBadge(
                        icon = if (state.prefs.darkMode) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                        tint = extras.electricBlue,
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Appearance", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                        Text(if (state.prefs.darkMode) "Dark Navy Theme" else "Clean Light Theme", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = state.prefs.darkMode,
                        onCheckedChange = onToggleDarkMode,
                        modifier = Modifier.testTag("profile_theme_switch"),
                    )
                }
            }
        }

        // Optional Plan Preview Banner
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentBorder = extras.energy,
                onClick = { showPlansDialog = true },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MetricIconBadge(Icons.Rounded.WorkspacePremium, extras.energy)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("HealthSync Plans", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                        Text("Compare Free vs. Premium Preview features", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 8.dp) {
                ProfileNavRow(Icons.Rounded.Analytics, "Health Analytics", "Readiness, Health Age & trends", extras.emerald, onOpenAnalytics, "nav_analytics")
                ProfileNavRow(Icons.Rounded.Description, "Health Reports & PDF Export", "Export a personal summary PDF", extras.electricBlue, onOpenReports, "nav_reports")
                ProfileNavRow(Icons.Rounded.Notifications, "Notifications & Reminders", "${state.reminders.size} scheduled · ${state.unreadNotificationsCount} unread", extras.sleep, onOpenNotifications, "nav_notifications")
                ProfileNavRow(Icons.Rounded.FamilyRestroom, "Family Health Profiles", "${state.familyMembers.size} profiles saved locally", extras.weight, onOpenFamily, "nav_family")
                ProfileNavRow(Icons.Rounded.Shield, "Emergency SOS & Medical ID", "${state.emergencyContacts.size} contacts · Quick dial", extras.emergency, onOpenSos, "nav_sos")
                ProfileNavRow(Icons.Rounded.Settings, "Settings & Privacy", "Units, sensors, data export & reset", MaterialTheme.colorScheme.onSurfaceVariant, onOpenSettings, "nav_settings")
            }
        }
        item { Spacer(modifier = Modifier.height(10.dp)) }
    }

    if (showPlansDialog) {
        AlertDialog(
            onDismissRequest = { showPlansDialog = false },
            title = { Text("HealthSync Plan Options") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Optional subscription preview — no billing occurs in this local app.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    GlassCard(accentBorder = if (state.prefs.planTier == "Free") extras.emerald else null) {
                        Text("Free Plan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("• Dashboard, fitness, sleep, nutrition, body & vitals logging\n• Local PDF summary export\n• Reminders & Emergency SOS", style = MaterialTheme.typography.bodySmall)
                    }
                    GlassCard(accentBorder = if (state.prefs.planTier == "Premium Preview") extras.energy else null) {
                        Text("Premium Plan (Preview)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = extras.energy)
                        Text("• Advanced AI health insights (requires Firebase AI Logic)\n• Unlimited history analytics & detailed PDF exports\n• Personalized multi-profile wellness coaching", style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSelectPlan(if (state.prefs.planTier == "Free") "Premium Preview" else "Free")
                    showPlansDialog = false
                }) {
                    Text(if (state.prefs.planTier == "Free") "Switch Preview" else "Switch to Free")
                }
            },
            dismissButton = { TextButton(onClick = { showPlansDialog = false }) { Text("Close") } },
        )
    }
}

@Composable
private fun ProfileStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ProfileNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MetricIconBadge(icon = icon, tint = tint, size = 38.dp, iconSize = 20.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun AnalyticsScreen(
    state: HealthUiState,
    onBack: () -> Unit,
) {
    val extras = LocalHealthColors.current
    val dates = lastNDates(7)
    val labels = dates.map(::shortDayLabel)
    val stepVals = dates.map { key -> state.dailyLogs.firstOrNull { it.dateKey == key }?.steps?.toFloat() ?: 0f }
    val waterVals = dates.map { key -> state.dailyLogs.firstOrNull { it.dateKey == key }?.waterMl?.toFloat() ?: 0f }
    val sleepTrend = state.sleepRecords.take(7).reversed()

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { ScreenTopHeader("Health Analytics", "Scores, Health Age & 7-day trends", onBack) }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), accentBorder = extras.emerald) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    ScoreRingGauge(state.dailyHealthScore, "Health", size = 110.dp, strokeWidth = 9.dp)
                    ScoreRingGauge(state.readinessScore, "Readiness", size = 110.dp, strokeWidth = 9.dp, startColor = extras.electricBlue, endColor = extras.sleep)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "Estimated Health Age: ${state.estimatedHealthAge} (Calendar age: ${state.prefs.age})",
                    style = MaterialTheme.typography.titleMedium,
                    color = extras.emerald,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Educational estimate based on logged activity, hydration, sleep, and stress check-ins.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
            }
        }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("7-Day Steps Trend", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                Spacer(modifier = Modifier.height(8.dp))
                InteractiveBarChart(labels, stepVals, "steps", extras.emerald, extras.electricBlue)
            }
        }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("7-Day Hydration Trend", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                Spacer(modifier = Modifier.height(8.dp))
                InteractiveBarChart(labels, waterVals, "ml", extras.hydration, extras.electricBlue)
            }
        }
        if (sleepTrend.isNotEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Sleep Quality Trend", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(modifier = Modifier.height(8.dp))
                    SmoothLineChart(sleepTrend.map { it.dateKey.takeLast(5) }, sleepTrend.map { it.qualityScore.toFloat() }, extras.sleep)
                }
            }
        }
        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
fun HealthReportsScreen(
    state: HealthUiState,
    onBack: () -> Unit,
    onExportPdf: (Uri) -> Unit,
) {
    val extras = LocalHealthColors.current
    val pdfCreator = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) onExportPdf(uri)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { ScreenTopHeader("Health Reports", "Generate & save a formatted PDF summary", onBack) }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), accentBorder = extras.electricBlue) {
                MetricIconBadge(Icons.Rounded.PictureAsPdf, extras.electricBlue, size = 48.dp, iconSize = 26.dp)
                Spacer(modifier = Modifier.height(12.dp))
                Text("Personal Health Summary PDF", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Includes your profile, BMI, Daily Health Score, Readiness, today's activity, recent workouts, sleep records, and manual vitals.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = { pdfCreator.launch("HealthSync_Report_${state.selectedDateKey}.pdf") },
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("export_pdf_button"),
                ) {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Export PDF Report", fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Included Records Summary", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                Spacer(modifier = Modifier.height(8.dp))
                Text("• Workouts logged: ${state.workouts.size}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("• Sleep logs: ${state.sleepRecords.size}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("• Meals logged: ${state.meals.size}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("• Body metrics: ${state.bodyMetrics.size}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("• Vital readings: ${state.vitals.size}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            FirebaseNoticeBanner(
                text = "Doctor appointment integration and cloud report sharing require backend services / Firebase.",
                isAi = false,
            )
        }
    }
}
