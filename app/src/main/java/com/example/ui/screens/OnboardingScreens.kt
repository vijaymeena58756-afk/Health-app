package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.UserProfilePrefs
import com.example.ui.components.BundledAssetImage
import com.example.ui.components.FirebaseNoticeBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.MetricIconBadge
import com.example.ui.theme.LocalHealthColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(onFinish: () -> Unit) {
    val extras = LocalHealthColors.current
    val pulse = rememberInfiniteTransition(label = "pulse")
    val scale by pulse.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulseScale",
    )

    LaunchedEffect(Unit) {
        delay(1250L)
        onFinish()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    listOf(extras.emerald.copy(alpha = 0.22f), MaterialTheme.colorScheme.background)
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .scale(scale)
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.linearGradient(listOf(extras.emerald.copy(alpha = 0.25f), extras.electricBlue.copy(alpha = 0.25f)))
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = "HealthSync logo",
                    tint = extras.emerald,
                    modifier = Modifier.size(54.dp),
                )
            }
            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = "HealthSync",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Your AI Personal Health Companion",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private data class OnboardingSlide(
    val title: String,
    val body: String,
    val icon: ImageVector,
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
) {
    val extras = LocalHealthColors.current
    val slides = remember {
        listOf(
            OnboardingSlide(
                title = "All Your Health in One Place",
                body = "Track daily steps, workouts, hydration, sleep stages, nutrition, body metrics, and personal medical records seamlessly.",
                icon = Icons.Rounded.DirectionsRun,
            ),
            OnboardingSlide(
                title = "Deep Sleep & Vital Trends",
                body = "Log manual blood pressure, glucose, SpO2, temperature, and sleep quality with interactive visual trends and PDF reports.",
                icon = Icons.Rounded.NightlightRound,
            ),
            OnboardingSlide(
                title = "Personalized Wellness Insights",
                body = "Get daily health readiness scores, habit streaks, and educational AI assistant previews right on your Android device.",
                icon = Icons.Rounded.AutoAwesome,
            ),
        )
    }
    val pagerState = rememberPagerState(pageCount = { slides.size })
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        BundledAssetImage(
            resId = R.drawable.img_onboarding_hero,
            contentDescription = "HealthSync biometric orb artwork",
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF050814).copy(alpha = 0.55f),
                            Color(0xFF050814).copy(alpha = 0.35f),
                            Color(0xFF050814).copy(alpha = 0.92f),
                            Color(0xFF050814),
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(
                    onClick = onFinished,
                    modifier = Modifier.testTag("onboarding_skip_button"),
                ) {
                    Text("Skip", color = extras.electricBlue)
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxWidth()) { page ->
                val slide = slides[page]
                GlassCard(modifier = Modifier.fillMaxWidth(), accentBorder = extras.emerald) {
                    MetricIconBadge(icon = slide.icon, tint = extras.emerald, size = 48.dp, iconSize = 26.dp)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = slide.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFFF3F6FC),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = slide.body,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFF94A3C4),
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                repeat(slides.size) { index ->
                    val active = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .height(7.dp)
                            .width(if (active) 28.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (active) extras.emerald else Color.White.copy(alpha = 0.25f)),
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = {
                    if (pagerState.currentPage < slides.lastIndex) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    } else {
                        onFinished()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("onboarding_next_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = extras.emerald,
                    contentColor = Color(0xFF031912),
                ),
            ) {
                Text(
                    text = if (pagerState.currentPage == slides.lastIndex) "Get Started" else "Continue",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun ProfileSetupScreen(
    existing: UserProfilePrefs,
    isEditing: Boolean = false,
    onBack: (() -> Unit)? = null,
    onSave: (
        name: String, email: String, age: Int, gender: String,
        heightCm: Float, weightKg: Float, targetWeightKg: Float,
        bloodType: String, allergies: String, conditions: String,
        stepGoal: Int, waterGoalMl: Int, calorieGoal: Int, sleepGoalMin: Int,
    ) -> Unit,
) {
    val extras = LocalHealthColors.current
    var name by remember { mutableStateOf(existing.userName) }
    var email by remember { mutableStateOf(existing.userEmail) }
    var ageText by remember { mutableStateOf(existing.age.toString()) }
    var gender by remember { mutableStateOf(existing.gender) }
    var heightText by remember { mutableStateOf(existing.heightCm.toInt().toString()) }
    var weightText by remember { mutableStateOf(existing.currentWeightKg.toString()) }
    var targetWeightText by remember { mutableStateOf(existing.targetWeightKg.toString()) }
    var bloodType by remember { mutableStateOf(existing.bloodType) }
    var allergies by remember { mutableStateOf(existing.allergies) }
    var conditions by remember { mutableStateOf(existing.medicalConditions) }
    var stepGoalText by remember { mutableStateOf(existing.dailyStepGoal.toString()) }
    var waterGoalText by remember { mutableStateOf(existing.dailyWaterGoalMl.toString()) }
    var calorieGoalText by remember { mutableStateOf(existing.dailyCalorieGoal.toString()) }
    var sleepHoursText by remember { mutableStateOf((existing.dailySleepGoalMinutes / 60).toString()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
    ) {
        if (onBack != null) {
            TextButton(onClick = onBack) { Text("Back") }
        }
        Text(
            text = if (isEditing) "Edit Health Profile" else "Set Up Your Local Profile",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Personalize your daily goals, BMI estimates, and Emergency Medical ID.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))
        FirebaseNoticeBanner(
            text = "Local-only mode: Profile & health records are stored securely on this device. Cloud sign-in/sync requires Firebase.",
            isAi = false,
        )
        Spacer(modifier = Modifier.height(16.dp))

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Personal Details", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("profile_name_input"),
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email (optional local identifier)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = ageText,
                    onValueChange = { ageText = it.filter(Char::isDigit) },
                    label = { Text("Age") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = bloodType,
                    onValueChange = { bloodType = it },
                    label = { Text("Blood Type") },
                    placeholder = { Text("e.g. O+") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text("Gender", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Female", "Male", "Other").forEach { option ->
                    FilterChip(
                        selected = gender == option,
                        onClick = { gender = option },
                        label = { Text(option) },
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Body & Daily Goals", style = MaterialTheme.typography.titleMedium, color = extras.electricBlue)
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = heightText,
                    onValueChange = { heightText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Height (cm)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Weight (kg)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = targetWeightText,
                    onValueChange = { targetWeightText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Target (kg)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = sleepHoursText,
                    onValueChange = { sleepHoursText = it.filter(Char::isDigit) },
                    label = { Text("Sleep Goal (h)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = stepGoalText,
                    onValueChange = { stepGoalText = it.filter(Char::isDigit) },
                    label = { Text("Step Goal") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = waterGoalText,
                    onValueChange = { waterGoalText = it.filter(Char::isDigit) },
                    label = { Text("Water (ml)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = calorieGoalText,
                onValueChange = { calorieGoalText = it.filter(Char::isDigit) },
                label = { Text("Daily Calorie Intake Goal (kcal)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Medical ID (Optional)", style = MaterialTheme.typography.titleMedium, color = extras.heart)
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = allergies,
                onValueChange = { allergies = it },
                label = { Text("Known Allergies") },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = conditions,
                onValueChange = { conditions = it },
                label = { Text("Medical Conditions / Notes") },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (errorMsg != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = {
                val safeName = name.trim().ifEmpty { "HealthSync User" }
                val age = ageText.toIntOrNull() ?: 28
                val h = heightText.toFloatOrNull() ?: 172f
                val w = weightText.toFloatOrNull() ?: 70f
                val tw = targetWeightText.toFloatOrNull() ?: w
                if (h < 80f || w < 20f) {
                    errorMsg = "Please enter valid height (80–250 cm) and weight (20–350 kg)."
                    return@Button
                }
                onSave(
                    safeName,
                    email,
                    age,
                    gender,
                    h,
                    w,
                    tw,
                    bloodType,
                    allergies,
                    conditions,
                    stepGoalText.toIntOrNull() ?: 10000,
                    waterGoalText.toIntOrNull() ?: 2500,
                    calorieGoalText.toIntOrNull() ?: 2100,
                    (sleepHoursText.toIntOrNull() ?: 8) * 60,
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("save_profile_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = extras.emerald,
                contentColor = Color(0xFF031912),
            ),
        ) {
            Text(
                text = if (isEditing) "Save Changes" else "Continue to Dashboard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}
