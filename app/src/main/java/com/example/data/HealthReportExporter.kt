package com.example.data

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.OutputStreamWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object HealthReportExporter {
    suspend fun exportPdfReport(
        context: Context,
        uri: Uri,
        profile: UserProfilePrefs,
        dailyLog: DailyLogEntity?,
        workouts: List<WorkoutEntity>,
        sleepRecords: List<SleepRecordEntity>,
        vitals: List<VitalRecordEntity>,
        healthScore: Int,
        readinessScore: Int,
        healthAge: Int,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val pdf = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = pdf.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(5, 16, 36)
                textSize = 24f
                isFakeBoldText = true
            }
            val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(0, 140, 96)
                textSize = 14f
                isFakeBoldText = true
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(32, 42, 64)
                textSize = 11.5f
            }
            val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(100, 116, 139)
                textSize = 10f
            }

            val dateStr = SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.getDefault()).format(Date())
            var y = 52f
            canvas.drawText("HealthSync Personal Health Summary", 40f, y, titlePaint)
            y += 22f
            canvas.drawText("Generated: $dateStr", 40f, y, mutedPaint)
            y += 28f

            canvas.drawText("Profile & Scores", 40f, y, headerPaint)
            y += 18f
            canvas.drawText("Name: ${profile.userName.ifBlank { "Local User" }}   |   Age: ${profile.age}   |   Blood Group: ${profile.bloodType.ifBlank { "Not set" }}", 40f, y, bodyPaint)
            y += 18f
            val hMeters = profile.heightCm / 100f
            val bmi = if (hMeters > 0f) profile.currentWeightKg / (hMeters * hMeters) else 0f
            canvas.drawText(
                String.format(Locale.getDefault(), "Weight: %.1f kg   |   Height: %.0f cm   |   BMI: %.1f", profile.currentWeightKg, profile.heightCm, bmi),
                40f, y, bodyPaint
            )
            y += 18f
            canvas.drawText("Health Score: $healthScore/100   |   Readiness: $readinessScore/100   |   Est. Health Age: $healthAge", 40f, y, bodyPaint)
            y += 28f

            canvas.drawText("Today's Snapshot", 40f, y, headerPaint)
            y += 18f
            canvas.drawText(
                "Steps: ${dailyLog?.steps ?: 0} / ${profile.dailyStepGoal}   |   Water: ${dailyLog?.waterMl ?: 0} ml / ${profile.dailyWaterGoalMl} ml",
                40f, y, bodyPaint
            )
            y += 18f
            canvas.drawText(
                "Calories Burned: ${dailyLog?.caloriesBurned ?: 0} kcal   |   Active Minutes: ${dailyLog?.activeMinutes ?: 0} min",
                40f, y, bodyPaint
            )
            y += 28f

            canvas.drawText("Recent Workouts (${workouts.size} total)", 40f, y, headerPaint)
            y += 18f
            if (workouts.isEmpty()) {
                canvas.drawText("No workouts logged yet.", 40f, y, mutedPaint)
                y += 18f
            } else {
                workouts.take(6).forEach { w ->
                    canvas.drawText(
                        String.format(Locale.getDefault(), "• %s (%s): %d min, %.2f km, %d kcal", w.type, w.dateKey, w.durationMinutes, w.distanceKm, w.calories),
                        40f, y, bodyPaint
                    )
                    y += 16f
                }
            }
            y += 14f

            canvas.drawText("Recent Sleep Logs (${sleepRecords.size} total)", 40f, y, headerPaint)
            y += 18f
            if (sleepRecords.isEmpty()) {
                canvas.drawText("No sleep logs recorded yet.", 40f, y, mutedPaint)
                y += 18f
            } else {
                sleepRecords.take(5).forEach { s ->
                    canvas.drawText(
                        "• ${s.dateKey}: ${s.totalMinutes / 60}h ${s.totalMinutes % 60}m (Quality ${s.qualityScore}/100, Deep ${s.deepMinutes}m, REM ${s.remMinutes}m)",
                        40f, y, bodyPaint
                    )
                    y += 16f
                }
            }
            y += 14f

            canvas.drawText("Recent Medical Vitals (${vitals.size} total)", 40f, y, headerPaint)
            y += 18f
            if (vitals.isEmpty()) {
                canvas.drawText("No manual vitals recorded yet.", 40f, y, mutedPaint)
                y += 18f
            } else {
                vitals.take(8).forEach { v ->
                    val valStr = if (v.secondaryValue != null) "${v.primaryValue.toInt()}/${v.secondaryValue.toInt()}" else String.format(Locale.getDefault(), "%.1f", v.primaryValue)
                    canvas.drawText("• ${v.dateKey} · ${v.type.replace('_', ' ')}: $valStr ${v.unit} (${v.status})", 40f, y, bodyPaint)
                    y += 16f
                }
            }

            y += 26f
            canvas.drawText("Note: Educational personal summary only. Not a medical diagnosis or clinical record.", 40f, y.coerceAtMost(800f), mutedPaint)

            pdf.finishPage(page)
            context.contentResolver.openOutputStream(uri)?.use { out ->
                pdf.writeTo(out)
            } ?: error("Unable to open output stream for PDF export.")
            pdf.close()
        }
    }

    suspend fun exportJsonData(
        context: Context,
        uri: Uri,
        profile: UserProfilePrefs,
        dailyLogs: List<DailyLogEntity>,
        workouts: List<WorkoutEntity>,
        sleepRecords: List<SleepRecordEntity>,
        meals: List<MealEntity>,
        bodyMetrics: List<BodyMetricEntity>,
        vitals: List<VitalRecordEntity>,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val json = org.json.JSONObject().apply {
                put("app", "HealthSync")
                put("exportedAt", System.currentTimeMillis())
                put("userName", profile.userName)
                put("age", profile.age)
                put("heightCm", profile.heightCm.toDouble())
                put("currentWeightKg", profile.currentWeightKg.toDouble())
                put("dailyLogsCount", dailyLogs.size)
                put("workoutsCount", workouts.size)
                put("sleepRecordsCount", sleepRecords.size)
                put("mealsCount", meals.size)
                put("bodyMetricsCount", bodyMetrics.size)
                put("vitalsCount", vitals.size)
            }
            context.contentResolver.openOutputStream(uri)?.use { out ->
                OutputStreamWriter(out).use { writer ->
                    writer.write(json.toString(2))
                }
            } ?: error("Unable to open output stream for JSON export.")
        }
    }
}
