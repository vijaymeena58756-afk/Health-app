package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        DailyLogEntity::class,
        WorkoutEntity::class,
        SleepRecordEntity::class,
        MealEntity::class,
        BodyMetricEntity::class,
        VitalRecordEntity::class,
        MedicalDocEntity::class,
        ReminderEntity::class,
        HabitEntity::class,
        MoodEntryEntity::class,
        FamilyMemberEntity::class,
        EmergencyContactEntity::class,
        AppNotificationEntity::class,
        ChatMessageEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class HealthSyncDatabase : RoomDatabase() {
    abstract fun healthDao(): HealthDao

    companion object {
        @Volatile
        private var INSTANCE: HealthSyncDatabase? = null

        fun getInstance(context: Context): HealthSyncDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HealthSyncDatabase::class.java,
                    "healthsync_local.db",
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
