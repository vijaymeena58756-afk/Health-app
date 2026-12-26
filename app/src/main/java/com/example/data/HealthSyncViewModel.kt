package com.example.data

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

fun lastNDates(days: Int): List<String> {
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val cal = Calendar.getInstance()
    return (days - 1 downTo 0).map { offset ->
        val c = cal.clone() as Calendar
        c.add(Calendar.DAY_OF_YEAR, -offset)
        fmt.format(c.time)
    }
}

fun shortDayLabel(dateKey: String): String = try {
    val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateKey)
    if (parsed != null) SimpleDateFormat("EEE", Locale.US).format(parsed) else dateKey
} catch (_: Exception) {
    dateKey
}

data class HealthUiState(
    val prefs: UserProfilePrefs = UserProfilePrefs(),
    val dailyLogs: List<DailyLogEntity> = emptyList(),
    val todayLog: DailyLogEntity = DailyLogEntity(dateKey = todayKey()),
    val workouts: List<WorkoutEntity> = emptyList(),
    val sleepRecords: List<SleepRecordEntity> = emptyList(),
    val meals: List<MealEntity> = emptyList(),
    val bodyMetrics: List<BodyMetricEntity> = emptyList(),
    val vitals: List<VitalRecordEntity> = emptyList(),
    val medicalDocs: List<MedicalDocEntity> = emptyList(),
    val reminders: List<ReminderEntity> = emptyList(),
    val habits: List<HabitEntity> = emptyList(),
    val moodEntries: List<MoodEntryEntity> = emptyList(),
    val familyMembers: List<FamilyMemberEntity> = emptyList(),
    val emergencyContacts: List<EmergencyContactEntity> = emptyList(),
    val notifications: List<AppNotificationEntity> = emptyList(),
    val chatMessages: List<ChatMessageEntity> = emptyList(),
    val selectedDateKey: String = todayKey(),
) {
    val todayMeals: List<MealEntity> get() = meals.filter { it.dateKey == selectedDateKey }
    val todayCaloriesConsumed: Int get() = todayMeals.sumOf { it.calories }
    val todayProteinG: Float get() = todayMeals.sumOf { it.proteinG.toDouble() }.toFloat()
    val todayCarbsG: Float get() = todayMeals.sumOf { it.carbsG.toDouble() }.toFloat()
    val todayFatG: Float get() = todayMeals.sumOf { it.fatG.toDouble() }.toFloat()

    val latestSleep: SleepRecordEntity? get() = sleepRecords.firstOrNull()
    val latestWeightKg: Float get() = bodyMetrics.firstOrNull()?.weightKg ?: prefs.currentWeightKg
    val latestHeartRate: Int? get() = vitals.firstOrNull { it.type == "HEART_RATE" }?.primaryValue?.roundToInt() ?: todayLog.restingHeartRate
    val latestSpO2: Int? get() = vitals.firstOrNull { it.type == "SPO2" }?.primaryValue?.roundToInt() ?: todayLog.spO2Percent
    val unreadNotificationsCount: Int get() = notifications.count { !it.read }

    val bmi: Float
        get() {
            val hMeters = prefs.heightCm / 100f
            return if (hMeters > 0f) latestWeightKg / (hMeters * hMeters) else 0f
        }

    val healthyWeightRangeKg: Pair<Float, Float>
        get() {
            val hMeters = prefs.heightCm / 100f
            val h2 = hMeters * hMeters
            return (18.5f * h2) to (24.9f * h2)
        }

    val dailyHealthScore: Int
        get() {
            val stepScore = (todayLog.steps.toFloat() / prefs.dailyStepGoal.coerceAtLeast(1)).coerceIn(0f, 1f) * 30f
            val waterScore = (todayLog.waterMl.toFloat() / prefs.dailyWaterGoalMl.coerceAtLeast(1)).coerceIn(0f, 1f) * 20f
            val sleepScore = ((latestSleep?.totalMinutes ?: 0).toFloat() / prefs.dailySleepGoalMinutes.coerceAtLeast(1)).coerceIn(0f, 1f) * 25f
            val activeScore = (todayLog.activeMinutes.toFloat() / prefs.dailyActiveMinutesGoal.coerceAtLeast(1)).coerceIn(0f, 1f) * 15f
            val nutritionScore = if (todayCaloriesConsumed > 0) 10f else 0f
            return (stepScore + waterScore + sleepScore + activeScore + nutritionScore).roundToInt().coerceIn(0, 100)
        }

    val readinessScore: Int
        get() {
            val sleepComponent = (latestSleep?.qualityScore ?: 70) * 0.5f
            val stressVal = moodEntries.firstOrNull()?.stressLevel ?: 4
            val stressComponent = ((11 - stressVal) * 10) * 0.3f
            val activityComponent = ((todayLog.steps.toFloat() / prefs.dailyStepGoal.coerceAtLeast(1)).coerceIn(0f, 1f) * 100f) * 0.2f
            return (sleepComponent + stressComponent + activityComponent).roundToInt().coerceIn(0, 100)
        }

    val estimatedHealthAge: Int
        get() {
            val offset = when {
                dailyHealthScore >= 85 -> -4
                dailyHealthScore >= 70 -> -2
                dailyHealthScore >= 50 -> 0
                dailyHealthScore >= 30 -> 1
                else -> 2
            }
            return (prefs.age + offset).coerceIn(18, 95)
        }

    val hasAnyLoggedData: Boolean
        get() = todayLog.steps > 0 || todayLog.waterMl > 0 || workouts.isNotEmpty() || sleepRecords.isNotEmpty() || meals.isNotEmpty() || vitals.isNotEmpty()

    fun toAiContext(): HealthContextSnapshot = HealthContextSnapshot(
        userName = prefs.userName.ifBlank { "there" },
        stepsToday = todayLog.steps,
        stepGoal = prefs.dailyStepGoal,
        waterMl = todayLog.waterMl,
        waterGoalMl = prefs.dailyWaterGoalMl,
        caloriesConsumed = todayCaloriesConsumed,
        caloriesBurned = todayLog.caloriesBurned,
        sleepMinutesLast = latestSleep?.totalMinutes,
        restingHeartRate = latestHeartRate,
        spO2Percent = latestSpO2,
        healthScore = dailyHealthScore,
        weightKg = latestWeightKg,
        workoutCountWeek = workouts.size,
    )
}

class HealthSyncViewModel(application: Application) : AndroidViewModel(application) {
    private val db = HealthSyncDatabase.getInstance(application)
    private val dao = db.healthDao()
    val prefsRepo = PreferencesRepository(application)
    val aiRepo: AiRepository = PlaceholderAiRepository()

    private val _selectedDateKey = MutableStateFlow(todayKey())
    private val _aiLoading = MutableStateFlow(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    private val _aiRecommendations = MutableStateFlow<List<String>>(emptyList())
    val aiRecommendations: StateFlow<List<String>> = _aiRecommendations.asStateFlow()

    private val _foodScanResult = MutableStateFlow<AiFoodEstimate?>(null)
    val foodScanResult: StateFlow<AiFoodEstimate?> = _foodScanResult.asStateFlow()

    private val _foodScanLoading = MutableStateFlow(false)
    val foodScanLoading: StateFlow<Boolean> = _foodScanLoading.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _prefsLoaded = MutableStateFlow(false)
    val prefsLoaded: StateFlow<Boolean> = _prefsLoaded.asStateFlow()

    private val baseFlowA = combine(
        prefsRepo.userPrefs,
        dao.observeDailyLogs(),
        dao.observeWorkouts(),
        dao.observeSleepRecords(),
        dao.observeMeals(),
    ) { prefs, logs, workouts, sleep, meals ->
        _prefsLoaded.value = true
        Tuple5(prefs, logs, workouts, sleep, meals)
    }

    private val baseFlowB = combine(
        dao.observeBodyMetrics(),
        dao.observeVitals(),
        dao.observeMedicalDocs(),
        dao.observeReminders(),
        dao.observeHabits(),
    ) { body, vitals, docs, reminders, habits ->
        Tuple5(body, vitals, docs, reminders, habits)
    }

    private val baseFlowC = combine(
        dao.observeMoodEntries(),
        dao.observeFamilyMembers(),
        dao.observeEmergencyContacts(),
        dao.observeNotifications(),
        dao.observeChatMessages(),
    ) { moods, family, contacts, notifications, messages ->
        Tuple5(moods, family, contacts, notifications, messages)
    }

    val uiState: StateFlow<HealthUiState> = combine(
        baseFlowA,
        baseFlowB,
        baseFlowC,
        _selectedDateKey,
    ) { a, b, c, selectedDate ->
        val activeLog = a.second.firstOrNull { it.dateKey == selectedDate } ?: DailyLogEntity(dateKey = selectedDate)
        HealthUiState(
            prefs = a.first,
            dailyLogs = a.second,
            todayLog = activeLog,
            workouts = a.third,
            sleepRecords = a.fourth,
            meals = a.fifth,
            bodyMetrics = b.first,
            vitals = b.second,
            medicalDocs = b.third,
            reminders = b.fourth,
            habits = b.fifth,
            moodEntries = c.first,
            familyMembers = c.second,
            emergencyContacts = c.third,
            notifications = c.fourth,
            chatMessages = c.fifth,
            selectedDateKey = selectedDate,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = HealthUiState(),
    )

    init {
        refreshAiRecommendations()
    }

    fun clearStatusMessage() { _statusMessage.value = null }
    fun selectDate(dateKey: String) { _selectedDateKey.value = dateKey }

    fun completeOnboarding() = viewModelScope.launch { prefsRepo.setOnboardingCompleted() }

    fun saveProfile(
        name: String,
        email: String,
        age: Int,
        gender: String,
        heightCm: Float,
        weightKg: Float,
        targetWeightKg: Float,
        bloodType: String,
        allergies: String,
        medicalConditions: String,
        stepGoal: Int,
        waterGoalMl: Int,
        calorieGoal: Int,
        sleepGoalMinutes: Int,
    ) = viewModelScope.launch {
        prefsRepo.saveProfile(
            name, email, age, gender, heightCm, weightKg, targetWeightKg,
            bloodType, allergies, medicalConditions, stepGoal, waterGoalMl, calorieGoal, sleepGoalMinutes
        )
        _statusMessage.value = "Profile saved locally"
        refreshAiRecommendations()
    }

    fun toggleDarkMode(dark: Boolean) = viewModelScope.launch { prefsRepo.setDarkMode(dark) }
    fun toggleMetricUnits(metric: Boolean) = viewModelScope.launch { prefsRepo.setUseMetricUnits(metric) }
    fun setConsent(analytics: Boolean, ai: Boolean) = viewModelScope.launch { prefsRepo.setConsent(analytics, ai) }
    fun setStepSensorEnabled(enabled: Boolean) = viewModelScope.launch { prefsRepo.setStepSensorEnabled(enabled) }
    fun setPlanTier(tier: String) = viewModelScope.launch {
        prefsRepo.setPlanTier(tier)
        _statusMessage.value = "Plan preview set to $tier"
    }

    fun updateFitnessGoals(steps: Int, burn: Int, activeMin: Int) = viewModelScope.launch {
        prefsRepo.setFitnessGoals(steps, burn, activeMin)
        _statusMessage.value = "Fitness goals updated"
    }

    fun updateSleepSchedule(bedtime: String, wake: String) = viewModelScope.launch {
        prefsRepo.setSleepSchedule(bedtime, wake)
        _statusMessage.value = "Sleep schedule saved"
    }

    fun addWater(amountMl: Int) = viewModelScope.launch {
        val key = _selectedDateKey.value
        val existing = dao.getDailyLog(key) ?: DailyLogEntity(dateKey = key)
        val newAmount = (existing.waterMl + amountMl).coerceAtLeast(0)
        dao.upsertDailyLog(existing.copy(waterMl = newAmount))
        val goal = uiState.value.prefs.dailyWaterGoalMl
        if (existing.waterMl < goal && newAmount >= goal) {
            dao.insertNotification(
                AppNotificationEntity(
                    title = "Hydration Goal Reached",
                    body = "You logged $newAmount ml of water today.",
                    category = "Goal",
                )
            )
        }
        refreshAiRecommendations()
    }

    fun addSteps(deltaSteps: Int) = viewModelScope.launch {
        val key = _selectedDateKey.value
        val existing = dao.getDailyLog(key) ?: DailyLogEntity(dateKey = key)
        val newSteps = (existing.steps + deltaSteps).coerceAtLeast(0)
        val addedBurn = (deltaSteps * 0.04).roundToInt().coerceAtLeast(0)
        val addedDist = deltaSteps * 0.00078
        dao.upsertDailyLog(
            existing.copy(
                steps = newSteps,
                caloriesBurned = (existing.caloriesBurned + addedBurn).coerceAtLeast(0),
                distanceKm = (existing.distanceKm + addedDist).coerceAtLeast(0.0),
                activeMinutes = existing.activeMinutes + (deltaSteps / 110).coerceAtLeast(0),
            )
        )
        val goal = uiState.value.prefs.dailyStepGoal
        if (existing.steps < goal && newSteps >= goal) {
            dao.insertNotification(
                AppNotificationEntity(
                    title = "Step Goal Achieved",
                    body = "Congratulations! You hit $newSteps steps today.",
                    category = "Goal",
                )
            )
        }
        refreshAiRecommendations()
    }

    fun syncHardwareStepDelta(stepsToday: Int) = viewModelScope.launch {
        if (stepsToday <= 0) return@launch
        val key = todayKey()
        val existing = dao.getDailyLog(key) ?: DailyLogEntity(dateKey = key)
        if (stepsToday > existing.steps) {
            val delta = stepsToday - existing.steps
            dao.upsertDailyLog(
                existing.copy(
                    steps = stepsToday,
                    caloriesBurned = existing.caloriesBurned + (delta * 0.04).roundToInt(),
                    distanceKm = existing.distanceKm + delta * 0.00078,
                )
            )
        }
    }

    fun logWorkout(type: String, durationMinutes: Int, distanceKm: Double, calories: Int, notes: String) = viewModelScope.launch {
        val key = _selectedDateKey.value
        val avgSpeed = if (durationMinutes > 0 && distanceKm > 0) distanceKm / (durationMinutes / 60.0) else 0.0
        dao.insertWorkout(
            WorkoutEntity(
                dateKey = key,
                type = type,
                durationMinutes = durationMinutes,
                distanceKm = distanceKm,
                calories = calories,
                avgSpeedKmh = avgSpeed,
                notes = notes.trim(),
            )
        )
        val existing = dao.getDailyLog(key) ?: DailyLogEntity(dateKey = key)
        dao.upsertDailyLog(
            existing.copy(
                caloriesBurned = existing.caloriesBurned + calories,
                activeMinutes = existing.activeMinutes + durationMinutes,
                distanceKm = existing.distanceKm + distanceKm,
                steps = existing.steps + if (type in listOf("Walking", "Running", "HIIT")) (distanceKm * 1300).roundToInt() else 0,
            )
        )
        _statusMessage.value = "$type workout logged"
        refreshAiRecommendations()
    }

    fun deleteWorkout(workout: WorkoutEntity) = viewModelScope.launch { dao.deleteWorkout(workout) }

    fun logSleep(bedtime: String, wake: String, totalMinutes: Int, deepMin: Int, lightMin: Int, remMin: Int, quality: Int, notes: String) = viewModelScope.launch {
        dao.insertSleep(
            SleepRecordEntity(
                dateKey = _selectedDateKey.value,
                bedtimeLabel = bedtime,
                wakeLabel = wake,
                totalMinutes = totalMinutes,
                deepMinutes = deepMin,
                lightMinutes = lightMin,
                remMinutes = remMin,
                qualityScore = quality.coerceIn(0, 100),
                notes = notes.trim(),
            )
        )
        _statusMessage.value = "Sleep record saved"
        refreshAiRecommendations()
    }

    fun deleteSleep(record: SleepRecordEntity) = viewModelScope.launch { dao.deleteSleep(record) }

    fun logMeal(mealType: String, name: String, calories: Int, protein: Float, carbs: Float, fat: Float, photoUri: String?, aiEstimated: Boolean) = viewModelScope.launch {
        dao.insertMeal(
            MealEntity(
                dateKey = _selectedDateKey.value,
                mealType = mealType,
                name = name.trim(),
                calories = calories,
                proteinG = protein,
                carbsG = carbs,
                fatG = fat,
                photoUri = photoUri,
                aiEstimated = aiEstimated,
            )
        )
        _foodScanResult.value = null
        _statusMessage.value = "Meal logged"
    }

    fun deleteMeal(meal: MealEntity) = viewModelScope.launch { dao.deleteMeal(meal) }

    fun scanFoodPhoto(photoUri: Uri?, hint: String) = viewModelScope.launch {
        _foodScanLoading.value = true
        _foodScanResult.value = aiRepo.analyzeFoodPhoto(photoUri, hint)
        _foodScanLoading.value = false
    }

    fun clearFoodScan() { _foodScanResult.value = null }

    fun logBodyMetric(weightKg: Float, bodyFat: Float?, chest: Float?, waist: Float?, hips: Float?, notes: String) = viewModelScope.launch {
        dao.insertBodyMetric(
            BodyMetricEntity(
                dateKey = _selectedDateKey.value,
                weightKg = weightKg,
                bodyFatPercent = bodyFat,
                chestCm = chest,
                waistCm = waist,
                hipsCm = hips,
                notes = notes.trim(),
            )
        )
        prefsRepo.updateCurrentWeight(weightKg)
        _statusMessage.value = "Body measurement logged"
    }

    fun deleteBodyMetric(metric: BodyMetricEntity) = viewModelScope.launch { dao.deleteBodyMetric(metric) }

    fun logVital(type: String, primary: Float, secondary: Float?, unit: String, notes: String) = viewModelScope.launch {
        val status = when (type) {
            "HEART_RATE" -> when {
                primary < 50f -> "Low"
                primary > 100f -> "Elevated"
                else -> "Normal"
            }
            "BLOOD_PRESSURE" -> when {
                primary >= 140f || (secondary ?: 0f) >= 90f -> "High"
                primary >= 120f -> "Elevated"
                else -> "Normal"
            }
            "SPO2" -> when {
                primary < 92f -> "Low"
                primary < 95f -> "Monitor"
                else -> "Normal"
            }
            "BLOOD_GLUCOSE" -> when {
                primary < 70f -> "Low"
                primary > 140f -> "Elevated"
                else -> "Normal"
            }
            "TEMPERATURE" -> when {
                primary >= 37.8f -> "Elevated"
                primary < 35.8f -> "Low"
                else -> "Normal"
            }
            else -> "Logged"
        }
        dao.insertVital(
            VitalRecordEntity(
                dateKey = _selectedDateKey.value,
                type = type,
                primaryValue = primary,
                secondaryValue = secondary,
                unit = unit,
                source = "Manual Entry",
                status = status,
                notes = notes.trim(),
            )
        )
        val existing = dao.getDailyLog(_selectedDateKey.value) ?: DailyLogEntity(dateKey = _selectedDateKey.value)
        if (type == "HEART_RATE") {
            dao.upsertDailyLog(existing.copy(restingHeartRate = primary.roundToInt()))
        } else if (type == "SPO2") {
            dao.upsertDailyLog(existing.copy(spO2Percent = primary.roundToInt()))
        }
        if (status == "Low" || status == "High") {
            dao.insertNotification(
                AppNotificationEntity(
                    title = "Reading Check: ${type.replace('_', ' ')}",
                    body = "Your manually logged value ($primary $unit) was marked $status. Re-check or consult a clinician if concerned.",
                    category = "Alert",
                )
            )
        }
        _statusMessage.value = "${type.replace('_', ' ')} saved"
    }

    fun deleteVital(vital: VitalRecordEntity) = viewModelScope.launch { dao.deleteVital(vital) }

    fun addMedicalDoc(title: String, category: String, fileUri: String, notes: String) = viewModelScope.launch {
        dao.insertMedicalDoc(
            MedicalDocEntity(title = title.trim(), category = category, fileUri = fileUri, notes = notes.trim())
        )
        _statusMessage.value = "Document added to Health Vault"
    }

    fun deleteMedicalDoc(doc: MedicalDocEntity) = viewModelScope.launch { dao.deleteMedicalDoc(doc) }

    fun addReminder(title: String, category: String, timeLabel: String, note: String) = viewModelScope.launch {
        dao.insertReminder(
            ReminderEntity(title = title.trim(), category = category, timeLabel = timeLabel.trim(), note = note.trim())
        )
        dao.insertNotification(
            AppNotificationEntity(title = "Reminder Scheduled", body = "$title at $timeLabel ($category)", category = "Reminder")
        )
        _statusMessage.value = "Reminder added"
    }

    fun toggleReminder(reminder: ReminderEntity) = viewModelScope.launch {
        dao.updateReminder(reminder.copy(enabled = !reminder.enabled))
    }

    fun deleteReminder(reminder: ReminderEntity) = viewModelScope.launch { dao.deleteReminder(reminder) }

    fun addHabit(title: String, targetLabel: String) = viewModelScope.launch {
        dao.insertHabit(HabitEntity(title = title.trim(), targetLabel = targetLabel.trim()))
    }

    fun toggleHabitToday(habit: HabitEntity) = viewModelScope.launch {
        val today = todayKey()
        val updated = if (habit.lastCompletedDate == today) {
            habit.copy(lastCompletedDate = "", streak = (habit.streak - 1).coerceAtLeast(0))
        } else {
            habit.copy(lastCompletedDate = today, streak = habit.streak + 1)
        }
        dao.updateHabit(updated)
    }

    fun deleteHabit(habit: HabitEntity) = viewModelScope.launch { dao.deleteHabit(habit) }

    fun logMood(mood: String, stressLevel: Int, note: String) = viewModelScope.launch {
        dao.insertMoodEntry(
            MoodEntryEntity(dateKey = _selectedDateKey.value, mood = mood, stressLevel = stressLevel, note = note.trim())
        )
        _statusMessage.value = "Mood journal entry saved"
    }

    fun deleteMood(entry: MoodEntryEntity) = viewModelScope.launch { dao.deleteMoodEntry(entry) }

    fun addFamilyMember(name: String, relation: String, age: Int, bloodGroup: String, allergies: String) = viewModelScope.launch {
        dao.insertFamilyMember(
            FamilyMemberEntity(
                name = name.trim(),
                relation = relation.trim(),
                age = age,
                bloodGroup = bloodGroup.trim(),
                allergies = allergies.trim(),
            )
        )
        _statusMessage.value = "Family profile added"
    }

    fun deleteFamilyMember(member: FamilyMemberEntity) = viewModelScope.launch { dao.deleteFamilyMember(member) }

    fun addEmergencyContact(name: String, relation: String, phone: String) = viewModelScope.launch {
        dao.insertEmergencyContact(EmergencyContactEntity(name = name.trim(), relation = relation.trim(), phone = phone.trim()))
        _statusMessage.value = "Emergency contact saved"
    }

    fun deleteEmergencyContact(contact: EmergencyContactEntity) = viewModelScope.launch { dao.deleteEmergencyContact(contact) }

    fun markAllNotificationsRead() = viewModelScope.launch { dao.markAllNotificationsRead() }
    fun clearNotifications() = viewModelScope.launch { dao.clearNotifications() }

    fun sendChatMessage(prompt: String) = viewModelScope.launch {
        val clean = prompt.trim()
        if (clean.isEmpty()) return@launch
        dao.insertChatMessage(ChatMessageEntity(fromUser = true, text = clean))
        _aiLoading.value = true
        val reply = aiRepo.chat(clean, uiState.value.toAiContext())
        dao.insertChatMessage(ChatMessageEntity(fromUser = false, text = reply.message, isSamplePreview = reply.isSamplePreview))
        _aiLoading.value = false
    }

    fun clearChat() = viewModelScope.launch { dao.clearChatMessages() }

    fun refreshAiRecommendations() = viewModelScope.launch {
        _aiRecommendations.value = aiRepo.dailyRecommendations(uiState.value.toAiContext())
    }

    fun exportPdf(uri: Uri) = viewModelScope.launch {
        val state = uiState.value
        val result = HealthReportExporter.exportPdfReport(
            context = getApplication(),
            uri = uri,
            profile = state.prefs,
            dailyLog = state.todayLog,
            workouts = state.workouts,
            sleepRecords = state.sleepRecords,
            vitals = state.vitals,
            healthScore = state.dailyHealthScore,
            readinessScore = state.readinessScore,
            healthAge = state.estimatedHealthAge,
        )
        _statusMessage.value = if (result.isSuccess) "PDF report exported successfully" else "Export failed: ${result.exceptionOrNull()?.localizedMessage}"
    }

    fun exportJson(uri: Uri) = viewModelScope.launch {
        val state = uiState.value
        val result = HealthReportExporter.exportJsonData(
            context = getApplication(),
            uri = uri,
            profile = state.prefs,
            dailyLogs = state.dailyLogs,
            workouts = state.workouts,
            sleepRecords = state.sleepRecords,
            meals = state.meals,
            bodyMetrics = state.bodyMetrics,
            vitals = state.vitals,
        )
        _statusMessage.value = if (result.isSuccess) "Data exported as JSON" else "Export failed: ${result.exceptionOrNull()?.localizedMessage}"
    }

    fun deleteAllLocalData() = viewModelScope.launch {
        dao.clearDailyLogs()
        dao.clearWorkouts()
        dao.clearSleep()
        dao.clearMeals()
        dao.clearBodyMetrics()
        dao.clearVitals()
        dao.clearMedicalDocs()
        dao.clearReminders()
        dao.clearHabits()
        dao.clearMoods()
        dao.clearFamilyMembers()
        dao.clearEmergencyContacts()
        dao.clearNotifications()
        dao.clearChatMessages()
        prefsRepo.resetAll()
        _statusMessage.value = "All local data deleted"
    }
}

private data class Tuple5<A, B, C, D, E>(val first: A, val second: B, val third: C, val fourth: D, val fifth: E)
