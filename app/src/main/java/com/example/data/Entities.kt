package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_logs")
data class DailyLogEntity(
    @PrimaryKey val dateKey: String,
    val steps: Int = 0,
    val caloriesBurned: Int = 0,
    val waterMl: Int = 0,
    val activeMinutes: Int = 0,
    val distanceKm: Double = 0.0,
    val restingHeartRate: Int? = null,
    val spO2Percent: Int? = null,
)

@Entity(tableName = "workouts")
data class WorkoutEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val type: String,
    val durationMinutes: Int,
    val distanceKm: Double,
    val calories: Int,
    val avgSpeedKmh: Double,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis(),
)

@Entity(tableName = "sleep_records")
data class SleepRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val bedtimeLabel: String,
    val wakeLabel: String,
    val totalMinutes: Int,
    val deepMinutes: Int,
    val lightMinutes: Int,
    val remMinutes: Int,
    val qualityScore: Int,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis(),
)

@Entity(tableName = "meals")
data class MealEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val mealType: String,
    val name: String,
    val calories: Int,
    val proteinG: Float,
    val carbsG: Float,
    val fatG: Float,
    val photoUri: String? = null,
    val aiEstimated: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
)

@Entity(tableName = "body_metrics")
data class BodyMetricEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val weightKg: Float,
    val bodyFatPercent: Float? = null,
    val chestCm: Float? = null,
    val waistCm: Float? = null,
    val hipsCm: Float? = null,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis(),
)

@Entity(tableName = "vital_records")
data class VitalRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val type: String, // HEART_RATE, BLOOD_PRESSURE, BLOOD_GLUCOSE, SPO2, TEMPERATURE
    val primaryValue: Float,
    val secondaryValue: Float? = null,
    val unit: String,
    val source: String = "Manual Entry",
    val status: String = "Normal",
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis(),
)

@Entity(tableName = "medical_docs")
data class MedicalDocEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String,
    val fileUri: String,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis(),
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String, // Medicine, Water, Walk, Workout, Sleep, Summary
    val timeLabel: String,
    val note: String = "",
    val enabled: Boolean = true,
    val timestamp: Long = System.currentTimeMillis(),
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val targetLabel: String,
    val streak: Int = 0,
    val lastCompletedDate: String = "",
    val timestamp: Long = System.currentTimeMillis(),
)

@Entity(tableName = "mood_entries")
data class MoodEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val mood: String, // Great, Good, Okay, Stressed, Low
    val stressLevel: Int, // 1..10
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis(),
)

@Entity(tableName = "family_members")
data class FamilyMemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val relation: String,
    val age: Int,
    val bloodGroup: String = "",
    val allergies: String = "",
    val notes: String = "",
)

@Entity(tableName = "emergency_contacts")
data class EmergencyContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val relation: String,
    val phone: String,
)

@Entity(tableName = "notifications")
data class AppNotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val category: String,
    val read: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fromUser: Boolean,
    val text: String,
    val isSamplePreview: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
)
