package com.example.data

import android.net.Uri

data class HealthContextSnapshot(
    val userName: String,
    val stepsToday: Int,
    val stepGoal: Int,
    val waterMl: Int,
    val waterGoalMl: Int,
    val caloriesConsumed: Int,
    val caloriesBurned: Int,
    val sleepMinutesLast: Int?,
    val restingHeartRate: Int?,
    val spO2Percent: Int?,
    val healthScore: Int,
    val weightKg: Float,
    val workoutCountWeek: Int,
)

data class AiFoodEstimate(
    val mealName: String,
    val calories: Int,
    val proteinG: Float,
    val carbsG: Float,
    val fatG: Float,
    val notes: String,
    val isSamplePreview: Boolean = true,
)

data class AiChatResponse(
    val message: String,
    val isSamplePreview: Boolean = true,
)

/**
 * Single AI gateway interface. Every AI feature in HealthSync routes through here.
 * Backed by [PlaceholderAiRepository] until Firebase AI Logic is enabled.
 */
interface AiRepository {
    val isLiveAiConnected: Boolean
    suspend fun chat(prompt: String, context: HealthContextSnapshot): AiChatResponse
    suspend fun analyzeFoodPhoto(photoUri: Uri?, descriptionHint: String): AiFoodEstimate
    suspend fun dailyRecommendations(context: HealthContextSnapshot): List<String>
}

class PlaceholderAiRepository : AiRepository {
    override val isLiveAiConnected: Boolean = false

    override suspend fun chat(prompt: String, context: HealthContextSnapshot): AiChatResponse {
        val lower = prompt.lowercase()
        val body = when {
            "sleep" in lower -> buildString {
                appendLine("[Sample Preview — Firebase AI Logic required for live Gemini]")
                val sleepInfo = context.sleepMinutesLast?.let { "${it / 60}h ${it % 60}m" } ?: "no sleep logged yet"
                appendLine("Your latest sleep log shows $sleepInfo. General educational habits to support sleep quality:")
                appendLine("• Keep a consistent wind-down window 45 minutes before bed.")
                appendLine("• Dim screens and reduce caffeine 6–8 hours prior to bedtime.")
                appendLine("• Log tonight's sleep in Health → Sleep to track deep/REM trends.")
            }
            "meal" in lower || "nutrition" in lower || "diet" in lower || "eat" in lower -> buildString {
                appendLine("[Sample Preview — Firebase AI Logic required for live Gemini]")
                appendLine("Today you have logged ${context.caloriesConsumed} kcal. Sample balanced ideas:")
                appendLine("• Breakfast: Greek yogurt with berries, chia seeds & oats.")
                appendLine("• Lunch: Grilled tofu or chicken bowl with quinoa & leafy greens.")
                appendLine("• Snack: Apple slices with natural almond butter.")
                appendLine("Educational guidance only — adjust portions for your goals.")
            }
            "workout" in lower || "exercise" in lower || "run" in lower || "step" in lower -> buildString {
                appendLine("[Sample Preview — Firebase AI Logic required for live Gemini]")
                appendLine("Steps today: ${context.stepsToday} / ${context.stepGoal} | Weekly workouts: ${context.workoutCountWeek}.")
                appendLine("Sample session idea: 25-min brisk walk or intervals (5 min warm-up, 15 min moderate effort, 5 min cool-down) plus mobility stretching.")
            }
            "summary" in lower || "week" in lower || "score" in lower -> buildString {
                appendLine("[Sample Preview — Firebase AI Logic required for live Gemini]")
                appendLine("Current Daily Health Score: ${context.healthScore}/100")
                appendLine("• Steps: ${context.stepsToday} / ${context.stepGoal}")
                appendLine("• Hydration: ${context.waterMl} ml / ${context.waterGoalMl} ml")
                appendLine("• Burned: ${context.caloriesBurned} kcal | Consumed: ${context.caloriesConsumed} kcal")
                appendLine("Connect Firebase AI Logic for tailored trend analysis from Gemini.")
            }
            else -> buildString {
                appendLine("[Sample Preview — Firebase AI Logic required for live Gemini]")
                appendLine("Thanks for asking about \"$prompt\".")
                appendLine("Right now, HealthSync is running offline with placeholder AI guidance because Firebase setup was declined.")
                appendLine("Once connected to Firebase AI Logic, this assistant will answer with live personalized Gemini insights based on your logs.")
                appendLine("Educational guidance only — always consult a qualified clinician for medical concerns.")
            }
        }
        return AiChatResponse(message = body.trim(), isSamplePreview = true)
    }

    override suspend fun analyzeFoodPhoto(photoUri: Uri?, descriptionHint: String): AiFoodEstimate {
        val label = descriptionHint.trim().ifEmpty {
            if (photoUri != null) "Balanced Meal (Sample Estimate)" else "Mixed Bowl (Sample Estimate)"
        }
        return AiFoodEstimate(
            mealName = label,
            calories = 460,
            proteinG = 28f,
            carbsG = 48f,
            fatG = 16f,
            notes = "Sample preview estimate — enable Firebase AI Logic for live Gemini photo nutrition analysis. You can edit all values before saving.",
            isSamplePreview = true,
        )
    }

    override suspend fun dailyRecommendations(context: HealthContextSnapshot): List<String> {
        val tips = mutableListOf<String>()
        if (context.waterMl < context.waterGoalMl) {
            val remaining = (context.waterGoalMl - context.waterMl).coerceAtLeast(250)
            tips.add("Hydration: Log roughly $remaining ml more water to meet today's target. (Sample tip)")
        }
        if (context.stepsToday < context.stepGoal) {
            val left = context.stepGoal - context.stepsToday
            tips.add("Movement: A 15-minute walk can help chip away at your remaining $left steps. (Sample tip)")
        }
        if (context.sleepMinutesLast == null) {
            tips.add("Sleep: Record last night's sleep duration to unlock stage insights and readiness trends. (Sample tip)")
        } else if (context.sleepMinutesLast < 420) {
            tips.add("Recovery: Last sleep was under 7 hours — consider an earlier wind-down tonight. (Sample tip)")
        }
        if (tips.isEmpty()) {
            tips.add("Great consistency today! Keep logging meals, hydration, and rest for richer weekly analytics. (Sample tip)")
        }
        return tips
    }
}
