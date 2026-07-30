package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DialyseDao {

    // Patient Profile
    @Query("SELECT * FROM patient_profile WHERE id = 1 LIMIT 1")
    fun getPatientProfile(): Flow<PatientProfileEntity?>

    @Query("SELECT * FROM patient_profile WHERE id = 1 LIMIT 1")
    suspend fun getPatientProfileDirect(): PatientProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: PatientProfileEntity)

    // Dialysis Sessions
    @Query("SELECT * FROM dialysis_sessions ORDER BY date DESC, startTime DESC")
    fun getAllSessions(): Flow<List<DialysisSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: DialysisSessionEntity)

    // Daily Logs
    @Query("SELECT * FROM daily_logs ORDER BY date DESC")
    fun getAllDailyLogs(): Flow<List<DailyLogEntity>>

    @Query("SELECT * FROM daily_logs WHERE date = :date LIMIT 1")
    suspend fun getDailyLogForDate(date: String): DailyLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyLog(log: DailyLogEntity)

    // Fistula Logs
    @Query("SELECT * FROM fistula_logs ORDER BY date DESC")
    fun getAllFistulaLogs(): Flow<List<FistulaLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFistulaLog(log: FistulaLogEntity)

    // Medications
    @Query("SELECT * FROM medications ORDER BY time ASC")
    fun getAllMedications(): Flow<List<MedicationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedication(med: MedicationEntity)

    @Update
    suspend fun updateMedication(med: MedicationEntity)

    @Query("DELETE FROM medications WHERE id = :id")
    suspend fun deleteMedication(id: Long)

    // Lab Results
    @Query("SELECT * FROM lab_results ORDER BY date DESC")
    fun getAllLabResults(): Flow<List<LabResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLabResult(lab: LabResultEntity)

    // Meals
    @Query("SELECT * FROM meal_items ORDER BY id DESC")
    fun getAllMeals(): Flow<List<MealItemEntity>>

    @Query("SELECT * FROM meal_items WHERE date = :date")
    fun getMealsForDate(date: String): Flow<List<MealItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealItem(meal: MealItemEntity)

    @Query("DELETE FROM meal_items WHERE id = :id")
    suspend fun deleteMealItem(id: Long)

    // Appointments
    @Query("SELECT * FROM appointments ORDER BY date ASC, time ASC")
    fun getAllAppointments(): Flow<List<AppointmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(app: AppointmentEntity)

    @Update
    suspend fun updateAppointment(app: AppointmentEntity)

    // Documents
    @Query("SELECT * FROM medical_documents ORDER BY date DESC")
    fun getAllDocuments(): Flow<List<DocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(doc: DocumentEntity)
}
