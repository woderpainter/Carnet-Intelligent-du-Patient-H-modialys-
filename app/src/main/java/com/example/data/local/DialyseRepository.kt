package com.example.data.local

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DialyseRepository(private val dao: DialyseDao) {

    val patientProfile: Flow<PatientProfileEntity?> = dao.getPatientProfile()
    val allSessions: Flow<List<DialysisSessionEntity>> = dao.getAllSessions()
    val allDailyLogs: Flow<List<DailyLogEntity>> = dao.getAllDailyLogs()
    val allFistulaLogs: Flow<List<FistulaLogEntity>> = dao.getAllFistulaLogs()
    val allMedications: Flow<List<MedicationEntity>> = dao.getAllMedications()
    val allLabResults: Flow<List<LabResultEntity>> = dao.getAllLabResults()
    val allAppointments: Flow<List<AppointmentEntity>> = dao.getAllAppointments()
    val allDocuments: Flow<List<DocumentEntity>> = dao.getAllDocuments()
    val allMeals: Flow<List<MealItemEntity>> = dao.getAllMeals()

    fun getMealsForDate(date: String): Flow<List<MealItemEntity>> = dao.getMealsForDate(date)

    suspend fun saveProfile(profile: PatientProfileEntity) {
        dao.insertOrUpdateProfile(profile)
    }

    suspend fun addSession(session: DialysisSessionEntity) {
        dao.insertSession(session)
    }

    suspend fun addDailyLog(log: DailyLogEntity) {
        dao.insertDailyLog(log)
    }

    suspend fun addFistulaLog(log: FistulaLogEntity) {
        dao.insertFistulaLog(log)
    }

    suspend fun addMedication(med: MedicationEntity) {
        dao.insertMedication(med)
    }

    suspend fun updateMedication(med: MedicationEntity) {
        dao.updateMedication(med)
    }

    suspend fun deleteMedication(id: Long) {
        dao.deleteMedication(id)
    }

    suspend fun addLabResult(lab: LabResultEntity) {
        dao.insertLabResult(lab)
    }

    suspend fun addMeal(meal: MealItemEntity) {
        dao.insertMealItem(meal)
    }

    suspend fun deleteMeal(id: Long) {
        dao.deleteMealItem(id)
    }

    suspend fun addAppointment(app: AppointmentEntity) {
        dao.insertAppointment(app)
    }

    suspend fun updateAppointment(app: AppointmentEntity) {
        dao.updateAppointment(app)
    }

    suspend fun addDocument(doc: DocumentEntity) {
        dao.insertDocument(doc)
    }

    suspend fun prepopulateIfEmpty() {
        val existingProfile = dao.getPatientProfileDirect()
        if (existingProfile == null) {
            dao.insertOrUpdateProfile(PatientProfileEntity())

            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

            // Sample Dialysis Sessions
            dao.insertSession(
                DialysisSessionEntity(
                    date = today,
                    startTime = "07:30",
                    endTime = "11:30",
                    durationHours = 4.0,
                    weightBefore = 70.8,
                    weightAfter = 68.6,
                    dryWeight = 68.5,
                    bpSystolicBefore = 148,
                    bpDiastolicBefore = 88,
                    bpSystolicAfter = 126,
                    bpDiastolicAfter = 76,
                    targetUf = 2.3,
                    actualUf = 2.2,
                    qb = 320,
                    qd = 500,
                    ktV = 1.48,
                    observations = "Séance très bien tolérée. Bon débit sanguin de la fistule."
                )
            )
            dao.insertSession(
                DialysisSessionEntity(
                    date = "2026-07-27",
                    startTime = "07:30",
                    endTime = "11:30",
                    weightBefore = 70.2,
                    weightAfter = 68.5,
                    dryWeight = 68.5,
                    bpSystolicBefore = 142,
                    bpDiastolicBefore = 84,
                    bpSystolicAfter = 124,
                    bpDiastolicAfter = 78,
                    targetUf = 1.7,
                    actualUf = 1.7,
                    ktV = 1.42
                )
            )
            dao.insertSession(
                DialysisSessionEntity(
                    date = "2026-07-25",
                    startTime = "07:30",
                    endTime = "11:30",
                    weightBefore = 70.5,
                    weightAfter = 68.7,
                    dryWeight = 68.5,
                    bpSystolicBefore = 150,
                    bpDiastolicBefore = 90,
                    bpSystolicAfter = 128,
                    bpDiastolicAfter = 80,
                    targetUf = 2.0,
                    actualUf = 1.8,
                    ktV = 1.39
                )
            )

            // Sample Daily Logs
            dao.insertDailyLog(
                DailyLogEntity(
                    date = today,
                    weight = 69.4,
                    bpSystolicMorning = 132,
                    bpDiastolicMorning = 82,
                    fluidsDrunkMl = 550,
                    diuresisMl = 250,
                    fatigueLevel = 2,
                    painLevel = 1,
                    hasEdema = false,
                    hasCramps = false
                )
            )

            // Sample Fistula Logs
            dao.insertFistulaLog(
                FistulaLogEntity(
                    date = today,
                    isThrillPresent = true,
                    isBruitPresent = true,
                    comments = "Thrill très net et continu à la palpation. Pas de rougeur."
                )
            )

            // Sample Medications
            dao.insertMedication(
                MedicationEntity(
                    name = "Renagel (Sevelamer) 800mg",
                    dose = "1 comprimé",
                    time = "08:00",
                    frequency = "Chaque repas",
                    category = "Chélateur du Phosphore",
                    isTakenToday = true,
                    notes = "À prendre AU MILIEU du repas"
                )
            )
            dao.insertMedication(
                MedicationEntity(
                    name = "Amlodipine 5mg",
                    dose = "1 comprimé",
                    time = "09:00",
                    frequency = "Quotidien",
                    category = "Anti-hypertenseur",
                    isTakenToday = true,
                    notes = "Pour le contrôle de la tension"
                )
            )
            dao.insertMedication(
                MedicationEntity(
                    name = "Mircera (Érythropoïétine EPO) 50µg",
                    dose = "1 injection SC",
                    time = "10:00",
                    frequency = "Toutes les 2 semaines",
                    category = "Stimulant de l'Érythropoïèse",
                    isTakenToday = false,
                    notes = "Injection pendant la séance de dialyse"
                )
            )
            dao.insertMedication(
                MedicationEntity(
                    name = "Un-Alfa (Alfacalcidol) 0.5µg",
                    dose = "1 capsule",
                    time = "20:00",
                    frequency = "Quotidien",
                    category = "Vitamine D active",
                    isTakenToday = false,
                    notes = "Prévient l'ostéodystrophie rénale"
                )
            )

            // Sample Lab Results
            dao.insertLabResult(
                LabResultEntity(
                    date = today,
                    hemoglobin = 11.4,
                    creatinine = 710.0,
                    urea = 17.8,
                    potassium = 4.7,
                    calcium = 2.28,
                    phosphorus = 1.42,
                    albumin = 41.0,
                    ferritin = 380.0,
                    crp = 2.8,
                    pth = 210.0,
                    ktV = 1.48,
                    urr = 74.0
                )
            )
            dao.insertLabResult(
                LabResultEntity(
                    date = "2026-06-15",
                    hemoglobin = 10.8,
                    creatinine = 740.0,
                    urea = 19.2,
                    potassium = 5.1,
                    calcium = 2.20,
                    phosphorus = 1.65,
                    albumin = 39.5,
                    ferritin = 310.0,
                    crp = 4.1,
                    pth = 245.0,
                    ktV = 1.40,
                    urr = 71.0
                )
            )

            // Sample Meal Items
            dao.insertMealItem(
                MealItemEntity(
                    date = today,
                    mealType = "Petit-déjeuner",
                    foodName = "Pain grillé + beurre doux + 1 café (50ml)",
                    potassiumMg = 180,
                    phosphorusMg = 90,
                    sodiumMg = 220,
                    fluidMl = 120,
                    calories = 280
                )
            )
            dao.insertMealItem(
                MealItemEntity(
                    date = today,
                    mealType = "Déjeuner",
                    foodName = "Filet de poulet poêlé + riz blanc + compote",
                    potassiumMg = 340,
                    phosphorusMg = 210,
                    sodiumMg = 380,
                    fluidMl = 150,
                    calories = 520
                )
            )

            // Sample Appointments
            dao.insertAppointment(
                AppointmentEntity(
                    date = today,
                    time = "07:30",
                    type = "Séance Dialyse",
                    doctorOrCenter = "Dr. Laurent Bernard",
                    location = "Poste 4 - Centre Saint-Luc",
                    isCompleted = true
                )
            )
            dao.insertAppointment(
                AppointmentEntity(
                    date = "2026-07-31",
                    time = "07:30",
                    type = "Séance Dialyse",
                    doctorOrCenter = "Dr. Laurent Bernard",
                    location = "Poste 4 - Centre Saint-Luc"
                )
            )
            dao.insertAppointment(
                AppointmentEntity(
                    date = "2026-08-05",
                    time = "14:00",
                    type = "Consultation Néphrologique",
                    doctorOrCenter = "Dr. Jean Dupont",
                    location = "Cabinet Consultation St-Luc"
                )
            )

            // Sample Documents
            dao.insertDocument(
                DocumentEntity(
                    title = "Ordonnance Médicamenteuse Juillet 2026",
                    category = "Ordonnance",
                    date = today,
                    fileType = "PDF",
                    sizeKb = 245
                )
            )
            dao.insertDocument(
                DocumentEntity(
                    title = "Bilan Biologique Mensuel - Juillet",
                    category = "Bilan Biologique",
                    date = today,
                    fileType = "PDF",
                    sizeKb = 412
                )
            )
            dao.insertDocument(
                DocumentEntity(
                    title = "Doppler Fistule Artério-Veineuse",
                    category = "Radio/Scanner",
                    date = "2026-05-10",
                    fileType = "PDF",
                    sizeKb = 1024
                )
            )
        }
    }
}
