package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthDao {
    // Daily logs
    @Query("SELECT * FROM daily_logs ORDER BY dateKey DESC LIMIT 30")
    fun observeDailyLogs(): Flow<List<DailyLogEntity>>

    @Query("SELECT * FROM daily_logs WHERE dateKey = :dateKey LIMIT 1")
    fun observeDailyLog(dateKey: String): Flow<DailyLogEntity?>

    @Query("SELECT * FROM daily_logs WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getDailyLog(dateKey: String): DailyLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyLog(log: DailyLogEntity)

    // Workouts
    @Query("SELECT * FROM workouts ORDER BY timestamp DESC")
    fun observeWorkouts(): Flow<List<WorkoutEntity>>

    @Insert
    suspend fun insertWorkout(workout: WorkoutEntity): Long

    @Delete
    suspend fun deleteWorkout(workout: WorkoutEntity)

    // Sleep
    @Query("SELECT * FROM sleep_records ORDER BY timestamp DESC")
    fun observeSleepRecords(): Flow<List<SleepRecordEntity>>

    @Insert
    suspend fun insertSleep(record: SleepRecordEntity): Long

    @Delete
    suspend fun deleteSleep(record: SleepRecordEntity)

    // Meals
    @Query("SELECT * FROM meals ORDER BY timestamp DESC")
    fun observeMeals(): Flow<List<MealEntity>>

    @Insert
    suspend fun insertMeal(meal: MealEntity): Long

    @Delete
    suspend fun deleteMeal(meal: MealEntity)

    // Body metrics
    @Query("SELECT * FROM body_metrics ORDER BY timestamp DESC")
    fun observeBodyMetrics(): Flow<List<BodyMetricEntity>>

    @Insert
    suspend fun insertBodyMetric(metric: BodyMetricEntity): Long

    @Delete
    suspend fun deleteBodyMetric(metric: BodyMetricEntity)

    // Vitals
    @Query("SELECT * FROM vital_records ORDER BY timestamp DESC")
    fun observeVitals(): Flow<List<VitalRecordEntity>>

    @Insert
    suspend fun insertVital(vital: VitalRecordEntity): Long

    @Delete
    suspend fun deleteVital(vital: VitalRecordEntity)

    // Medical docs
    @Query("SELECT * FROM medical_docs ORDER BY timestamp DESC")
    fun observeMedicalDocs(): Flow<List<MedicalDocEntity>>

    @Insert
    suspend fun insertMedicalDoc(doc: MedicalDocEntity): Long

    @Delete
    suspend fun deleteMedicalDoc(doc: MedicalDocEntity)

    // Reminders
    @Query("SELECT * FROM reminders ORDER BY id DESC")
    fun observeReminders(): Flow<List<ReminderEntity>>

    @Insert
    suspend fun insertReminder(reminder: ReminderEntity): Long

    @Update
    suspend fun updateReminder(reminder: ReminderEntity)

    @Delete
    suspend fun deleteReminder(reminder: ReminderEntity)

    // Habits
    @Query("SELECT * FROM habits ORDER BY id ASC")
    fun observeHabits(): Flow<List<HabitEntity>>

    @Insert
    suspend fun insertHabit(habit: HabitEntity): Long

    @Update
    suspend fun updateHabit(habit: HabitEntity)

    @Delete
    suspend fun deleteHabit(habit: HabitEntity)

    // Mood entries
    @Query("SELECT * FROM mood_entries ORDER BY timestamp DESC")
    fun observeMoodEntries(): Flow<List<MoodEntryEntity>>

    @Insert
    suspend fun insertMoodEntry(entry: MoodEntryEntity): Long

    @Delete
    suspend fun deleteMoodEntry(entry: MoodEntryEntity)

    // Family members
    @Query("SELECT * FROM family_members ORDER BY id ASC")
    fun observeFamilyMembers(): Flow<List<FamilyMemberEntity>>

    @Insert
    suspend fun insertFamilyMember(member: FamilyMemberEntity): Long

    @Delete
    suspend fun deleteFamilyMember(member: FamilyMemberEntity)

    // Emergency contacts
    @Query("SELECT * FROM emergency_contacts ORDER BY id ASC")
    fun observeEmergencyContacts(): Flow<List<EmergencyContactEntity>>

    @Insert
    suspend fun insertEmergencyContact(contact: EmergencyContactEntity): Long

    @Delete
    suspend fun deleteEmergencyContact(contact: EmergencyContactEntity)

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun observeNotifications(): Flow<List<AppNotificationEntity>>

    @Insert
    suspend fun insertNotification(notification: AppNotificationEntity): Long

    @Query("UPDATE notifications SET read = 1")
    suspend fun markAllNotificationsRead()

    @Query("DELETE FROM notifications")
    suspend fun clearNotifications()

    // Chat messages
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun observeChatMessages(): Flow<List<ChatMessageEntity>>

    @Insert
    suspend fun insertChatMessage(message: ChatMessageEntity): Long

    @Query("DELETE FROM chat_messages")
    suspend fun clearChatMessages()

    // Clear all tables (Delete local account data)
    @Query("DELETE FROM daily_logs") suspend fun clearDailyLogs()
    @Query("DELETE FROM workouts") suspend fun clearWorkouts()
    @Query("DELETE FROM sleep_records") suspend fun clearSleep()
    @Query("DELETE FROM meals") suspend fun clearMeals()
    @Query("DELETE FROM body_metrics") suspend fun clearBodyMetrics()
    @Query("DELETE FROM vital_records") suspend fun clearVitals()
    @Query("DELETE FROM medical_docs") suspend fun clearMedicalDocs()
    @Query("DELETE FROM reminders") suspend fun clearReminders()
    @Query("DELETE FROM habits") suspend fun clearHabits()
    @Query("DELETE FROM mood_entries") suspend fun clearMoods()
    @Query("DELETE FROM family_members") suspend fun clearFamilyMembers()
    @Query("DELETE FROM emergency_contacts") suspend fun clearEmergencyContacts()
}
