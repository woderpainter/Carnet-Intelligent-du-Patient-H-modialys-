package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dialysis_sessions")
data class DialysisSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String, // YYYY-MM-DD
    val startTime: String, // HH:mm
    val endTime: String, // HH:mm
    val durationHours: Double = 4.0,
    val machineNumber: String = "B.Braun Dialog+ #4",
    val nurseName: String = "Inf. Sophie Martin",
    val doctorName: String = "Dr. Laurent Bernard",
    val weightBefore: Double, // kg
    val weightAfter: Double, // kg
    val dryWeight: Double, // kg
    val bpSystolicBefore: Int, // mmHg
    val bpDiastolicBefore: Int,
    val bpSystolicAfter: Int,
    val bpDiastolicAfter: Int,
    val pulseBefore: Int = 72,
    val pulseAfter: Int = 70,
    val tempBefore: Double = 36.6,
    val tempAfter: Double = 36.7,
    val targetUf: Double, // L (Ultrafiltration programmée)
    val actualUf: Double, // L (Ultrafiltration réalisée)
    val qb: Int = 300, // Débit sang ml/min
    val qd: Int = 500, // Débit dialysat ml/min
    val ktV: Double = 1.4, // Efficacité de dialyse
    val observations: String = "",
    val incidents: String = "Aucun",
    val comments: String = ""
)

@Entity(tableName = "daily_logs")
data class DailyLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val weight: Double,
    val bpSystolicMorning: Int = 125,
    val bpDiastolicMorning: Int = 78,
    val bpSystolicEvening: Int = 128,
    val bpDiastolicEvening: Int = 80,
    val pulse: Int = 72,
    val temperature: Double = 36.6,
    val spo2: Int = 98,
    val diuresisMl: Int = 300,
    val fluidsDrunkMl: Int = 800,
    val glycemiaMgDl: Int = 95,
    val fatigueLevel: Int = 2, // 1 to 5
    val painLevel: Int = 0, // 0 to 10
    val hasEdema: Boolean = false,
    val hasShortnessOfBreath: Boolean = false,
    val hasNausea: Boolean = false,
    val hasVomiting: Boolean = false,
    val hasCramps: Boolean = false,
    val hasPruritus: Boolean = false,
    val notes: String = ""
)

@Entity(tableName = "fistula_logs")
data class FistulaLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val isThrillPresent: Boolean = true, // Vibration tactile
    val isBruitPresent: Boolean = true, // Souffle audible
    val hasRedness: Boolean = false,
    val hasPain: Boolean = false,
    val hasBleeding: Boolean = false,
    val isArmSwollen: Boolean = false,
    val isHandCold: Boolean = false,
    val photoUri: String? = null,
    val comments: String = ""
)

@Entity(tableName = "medications")
data class MedicationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val dose: String,
    val time: String, // HH:mm
    val frequency: String = "Quotidien",
    val category: String = "Chelateur du phosphore", // e.g., Anti-hypertenseur, Chélateur, Érythropoïétine
    val isTakenToday: Boolean = false,
    val lastTakenTimestamp: Long = 0L,
    val notes: String = ""
)

@Entity(tableName = "lab_results")
data class LabResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val hemoglobin: Double = 11.2, // g/dL (Target 10-12)
    val creatinine: Double = 720.0, // µmol/L
    val urea: Double = 18.5, // mmol/L
    val sodium: Double = 138.0, // mmol/L
    val potassium: Double = 4.8, // mmol/L (Target 3.5-5.2)
    val calcium: Double = 2.25, // mmol/L
    val phosphorus: Double = 1.45, // mmol/L (Target 1.1-1.8)
    val albumin: Double = 40.0, // g/L
    val ferritin: Double = 350.0, // µg/L
    val crp: Double = 3.2, // mg/L
    val pth: Double = 220.0, // pg/mL
    val vitaminD: Double = 45.0, // nmol/L
    val ktV: Double = 1.45,
    val urr: Double = 72.0 // % Urea Reduction Ratio
)

@Entity(tableName = "meal_items")
data class MealItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val mealType: String, // Petit-déjeuner, Déjeuner, Dîner, Collation
    val foodName: String,
    val potassiumMg: Int = 0,
    val phosphorusMg: Int = 0,
    val sodiumMg: Int = 0,
    val fluidMl: Int = 0,
    val calories: Int = 0
)

@Entity(tableName = "appointments")
data class AppointmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val time: String,
    val type: String, // Séance Dialyse, Consultation, Prise de sang, Vaccination, Hospitalisation
    val doctorOrCenter: String,
    val location: String = "Centre de Néphrologie Saint-Luc",
    val isCompleted: Boolean = false,
    val notes: String = ""
)

@Entity(tableName = "medical_documents")
data class DocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String, // Ordonnance, Bilan Biologique, Compte Rendu, Radio/Scanner
    val date: String,
    val fileUri: String = "",
    val fileType: String = "PDF",
    val sizeKb: Int = 512
)

@Entity(tableName = "patient_profile")
data class PatientProfileEntity(
    @PrimaryKey val id: Int = 1,
    val lastName: String = "Benali",
    val firstName: String = "Mohamed",
    val birthDate: String = "1965-04-12",
    val gender: String = "Homme",
    val bloodType: String = "O+",
    val phone: String = "+33 6 12 34 56 78",
    val address: String = "14 Avenue de la République, Paris",
    val emergencyContactName: String = "Karima Benali (Épouse)",
    val emergencyContactPhone: String = "+33 6 98 76 54 32",
    val allergies: String = "Pénicilline, Produits iodés",
    val insuranceNumber: String = "1 65 04 75 108 234 56",
    val physicianName: String = "Dr. Jean Dupont (Néphrologue)",
    val physicianPhone: String = "+33 1 42 68 00 15",
    val dialysisCenterName: String = "Centre d'Hémodialyse Saint-Luc",
    val dialysisCenterPhone: String = "+33 1 42 68 00 00",
    val dialysisStartDate: String = "2021-09-15",
    val accessType: String = "Fistule Artério-Veineuse (FAV Gauche)",
    val comorbidities: String = "Hypertension Artérielle, Diabète Type 2",
    val dryWeightKg: Double = 68.5,
    val targetDailyFluidMl: Int = 750,
    val pinCode: String = "1234",
    val isBiometricEnabled: Boolean = true
)
