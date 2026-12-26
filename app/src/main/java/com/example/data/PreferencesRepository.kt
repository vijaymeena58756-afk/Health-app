package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "healthsync_prefs")

data class UserProfilePrefs(
    val onboardingCompleted: Boolean = false,
    val profileCompleted: Boolean = false,
    val darkMode: Boolean = true,
    val useMetricUnits: Boolean = true,
    val userName: String = "",
    val userEmail: String = "",
    val age: Int = 28,
    val gender: String = "Prefer not to say",
    val heightCm: Float = 172f,
    val currentWeightKg: Float = 70f,
    val targetWeightKg: Float = 68f,
    val bloodType: String = "",
    val allergies: String = "",
    val medicalConditions: String = "",
    val dailyStepGoal: Int = 10000,
    val dailyWaterGoalMl: Int = 2500,
    val dailyCalorieGoal: Int = 2100,
    val dailyBurnGoal: Int = 550,
    val dailySleepGoalMinutes: Int = 480,
    val dailyActiveMinutesGoal: Int = 45,
    val sleepBedtime: String = "10:30 PM",
    val sleepWakeTime: String = "06:30 AM",
    val planTier: String = "Free",
    val analyticsConsent: Boolean = true,
    val aiConsent: Boolean = true,
    val stepSensorEnabled: Boolean = false,
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val PROFILE_COMPLETED = booleanPreferencesKey("profile_completed")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val USE_METRIC = booleanPreferencesKey("use_metric")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val AGE = intPreferencesKey("age")
        val GENDER = stringPreferencesKey("gender")
        val HEIGHT_CM = floatPreferencesKey("height_cm")
        val CURRENT_WEIGHT_KG = floatPreferencesKey("current_weight_kg")
        val TARGET_WEIGHT_KG = floatPreferencesKey("target_weight_kg")
        val BLOOD_TYPE = stringPreferencesKey("blood_type")
        val ALLERGIES = stringPreferencesKey("allergies")
        val MEDICAL_CONDITIONS = stringPreferencesKey("medical_conditions")
        val STEP_GOAL = intPreferencesKey("step_goal")
        val WATER_GOAL = intPreferencesKey("water_goal")
        val CALORIE_GOAL = intPreferencesKey("calorie_goal")
        val BURN_GOAL = intPreferencesKey("burn_goal")
        val SLEEP_GOAL = intPreferencesKey("sleep_goal")
        val ACTIVE_GOAL = intPreferencesKey("active_goal")
        val BEDTIME = stringPreferencesKey("bedtime")
        val WAKE_TIME = stringPreferencesKey("wake_time")
        val PLAN_TIER = stringPreferencesKey("plan_tier")
        val ANALYTICS_CONSENT = booleanPreferencesKey("analytics_consent")
        val AI_CONSENT = booleanPreferencesKey("ai_consent")
        val STEP_SENSOR = booleanPreferencesKey("step_sensor")
    }

    val userPrefs: Flow<UserProfilePrefs> = context.dataStore.data.map { p ->
        UserProfilePrefs(
            onboardingCompleted = p[Keys.ONBOARDING_COMPLETED] ?: false,
            profileCompleted = p[Keys.PROFILE_COMPLETED] ?: false,
            darkMode = p[Keys.DARK_MODE] ?: true,
            useMetricUnits = p[Keys.USE_METRIC] ?: true,
            userName = p[Keys.USER_NAME] ?: "",
            userEmail = p[Keys.USER_EMAIL] ?: "",
            age = p[Keys.AGE] ?: 28,
            gender = p[Keys.GENDER] ?: "Prefer not to say",
            heightCm = p[Keys.HEIGHT_CM] ?: 172f,
            currentWeightKg = p[Keys.CURRENT_WEIGHT_KG] ?: 70f,
            targetWeightKg = p[Keys.TARGET_WEIGHT_KG] ?: 68f,
            bloodType = p[Keys.BLOOD_TYPE] ?: "",
            allergies = p[Keys.ALLERGIES] ?: "",
            medicalConditions = p[Keys.MEDICAL_CONDITIONS] ?: "",
            dailyStepGoal = p[Keys.STEP_GOAL] ?: 10000,
            dailyWaterGoalMl = p[Keys.WATER_GOAL] ?: 2500,
            dailyCalorieGoal = p[Keys.CALORIE_GOAL] ?: 2100,
            dailyBurnGoal = p[Keys.BURN_GOAL] ?: 550,
            dailySleepGoalMinutes = p[Keys.SLEEP_GOAL] ?: 480,
            dailyActiveMinutesGoal = p[Keys.ACTIVE_GOAL] ?: 45,
            sleepBedtime = p[Keys.BEDTIME] ?: "10:30 PM",
            sleepWakeTime = p[Keys.WAKE_TIME] ?: "06:30 AM",
            planTier = p[Keys.PLAN_TIER] ?: "Free",
            analyticsConsent = p[Keys.ANALYTICS_CONSENT] ?: true,
            aiConsent = p[Keys.AI_CONSENT] ?: true,
            stepSensorEnabled = p[Keys.STEP_SENSOR] ?: false,
        )
    }

    suspend fun setOnboardingCompleted() {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = true }
    }

    suspend fun saveProfile(
        name: String,
        email: String,
        age: Int,
        gender: String,
        heightCm: Float,
        weightKg: Float,
        targetWeightKg: Float,
        bloodType: String = "",
        allergies: String = "",
        medicalConditions: String = "",
        stepGoal: Int = 10000,
        waterGoalMl: Int = 2500,
        calorieGoal: Int = 2100,
        sleepGoalMinutes: Int = 480,
    ) {
        context.dataStore.edit {
            it[Keys.PROFILE_COMPLETED] = true
            it[Keys.ONBOARDING_COMPLETED] = true
            it[Keys.USER_NAME] = name.trim()
            it[Keys.USER_EMAIL] = email.trim()
            it[Keys.AGE] = age.coerceIn(5, 120)
            it[Keys.GENDER] = gender
            it[Keys.HEIGHT_CM] = heightCm.coerceIn(80f, 250f)
            it[Keys.CURRENT_WEIGHT_KG] = weightKg.coerceIn(20f, 350f)
            it[Keys.TARGET_WEIGHT_KG] = targetWeightKg.coerceIn(20f, 350f)
            it[Keys.BLOOD_TYPE] = bloodType.trim()
            it[Keys.ALLERGIES] = allergies.trim()
            it[Keys.MEDICAL_CONDITIONS] = medicalConditions.trim()
            it[Keys.STEP_GOAL] = stepGoal.coerceIn(1000, 50000)
            it[Keys.WATER_GOAL] = waterGoalMl.coerceIn(500, 8000)
            it[Keys.CALORIE_GOAL] = calorieGoal.coerceIn(1000, 6000)
            it[Keys.SLEEP_GOAL] = sleepGoalMinutes.coerceIn(240, 720)
        }
    }

    suspend fun updateCurrentWeight(weightKg: Float) {
        context.dataStore.edit { it[Keys.CURRENT_WEIGHT_KG] = weightKg }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setUseMetricUnits(metric: Boolean) {
        context.dataStore.edit { it[Keys.USE_METRIC] = metric }
    }

    suspend fun setSleepSchedule(bedtime: String, wakeTime: String) {
        context.dataStore.edit {
            it[Keys.BEDTIME] = bedtime
            it[Keys.WAKE_TIME] = wakeTime
        }
    }

    suspend fun setFitnessGoals(steps: Int, burn: Int, activeMinutes: Int) {
        context.dataStore.edit {
            it[Keys.STEP_GOAL] = steps.coerceIn(1000, 50000)
            it[Keys.BURN_GOAL] = burn.coerceIn(100, 5000)
            it[Keys.ACTIVE_GOAL] = activeMinutes.coerceIn(10, 300)
        }
    }

    suspend fun setConsent(analytics: Boolean, ai: Boolean) {
        context.dataStore.edit {
            it[Keys.ANALYTICS_CONSENT] = analytics
            it[Keys.AI_CONSENT] = ai
        }
    }

    suspend fun setStepSensorEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.STEP_SENSOR] = enabled }
    }

    suspend fun setPlanTier(tier: String) {
        context.dataStore.edit { it[Keys.PLAN_TIER] = tier }
    }

    suspend fun resetAll() {
        context.dataStore.edit { it.clear() }
    }
}
