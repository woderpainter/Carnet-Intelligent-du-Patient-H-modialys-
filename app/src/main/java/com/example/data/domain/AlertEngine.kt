package com.example.data.domain

import com.example.data.local.DailyLogEntity
import com.example.data.local.DialysisSessionEntity
import com.example.data.local.FistulaLogEntity
import com.example.data.local.LabResultEntity
import com.example.data.local.PatientProfileEntity

enum class AlertSeverity {
    INFO, WARNING, CRITICAL
}

data class MedicalAlert(
    val id: String,
    val title: String,
    val message: String,
    val severity: AlertSeverity,
    val category: String, // Poids, Tension, Fistule, Biologie, Hydratation, Urgent
    val actionText: String = "Voir détails"
)

object AlertEngine {

    fun generateAlerts(
        profile: PatientProfileEntity?,
        latestSession: DialysisSessionEntity?,
        latestDailyLog: DailyLogEntity?,
        latestFistula: FistulaLogEntity?,
        latestLab: LabResultEntity?,
        todayFluidMl: Int
    ): List<MedicalAlert> {
        val alerts = mutableListOf<MedicalAlert>()
        val dryWeight = profile?.dryWeightKg ?: 68.5
        val fluidTarget = profile?.targetDailyFluidMl ?: 750

        // 1. Weight Overload Alert (Prise de poids interdialytique)
        val currentWeight = latestDailyLog?.weight ?: (latestSession?.weightBefore ?: dryWeight)
        val weightOverload = currentWeight - dryWeight
        if (weightOverload > 2.0) {
            alerts.add(
                MedicalAlert(
                    id = "alert_weight_high",
                    title = "Surcharge Hydrique Détectée (+${String.format("%.1f", weightOverload)} kg)",
                    message = "Votre poids (${currentWeight} kg) dépasse votre poids sec (${dryWeight} kg) de plus de 2 kg. Attention au risque d'œdème et d'essoufflement.",
                    severity = AlertSeverity.CRITICAL,
                    category = "Poids",
                    actionText = "Réduire liquides"
                )
            )
        } else if (weightOverload > 1.2) {
            alerts.add(
                MedicalAlert(
                    id = "alert_weight_warn",
                    title = "Attention à la Prise de Poids (+${String.format("%.1f", weightOverload)} kg)",
                    message = "Vous approchez de la limite interdialytique recommandée (+1.5 kg à 2 kg maximum).",
                    severity = AlertSeverity.WARNING,
                    category = "Poids"
                )
            )
        }

        // 2. Blood Pressure Alerts
        val sysBP = latestDailyLog?.bpSystolicMorning ?: (latestSession?.bpSystolicBefore ?: 130)
        val diaBP = latestDailyLog?.bpDiastolicMorning ?: (latestSession?.bpDiastolicBefore ?: 80)
        if (sysBP > 180 || diaBP > 110) {
            alerts.add(
                MedicalAlert(
                    id = "alert_bp_high",
                    title = "Hypertension Sévère ($sysBP/$diaBP mmHg)",
                    message = "Tension artérielle très élevée. Prenez vos traitements anti-hypertenseurs et contactez votre centre de dialyse si des maux de tête persistent.",
                    severity = AlertSeverity.CRITICAL,
                    category = "Tension",
                    actionText = "Appeler Centre"
                )
            )
        } else if (sysBP < 90 || diaBP < 50) {
            alerts.add(
                MedicalAlert(
                    id = "alert_bp_low",
                    title = "Hypotension ($sysBP/$diaBP mmHg)",
                    message = "Tension artérielle basse. Reposez-vous, surélevez les jambes et buvez une gorge d'eau.",
                    severity = AlertSeverity.WARNING,
                    category = "Tension"
                )
            )
        }

        // 3. Fistula Vascular Access Alerts (CRITICAL EMERGENCY IF THRILL ABSENT)
        if (latestFistula != null) {
            if (!latestFistula.isThrillPresent) {
                alerts.add(
                    MedicalAlert(
                        id = "alert_fistula_no_thrill",
                        title = "URGENCE FISTULE : Thrill Absent !",
                        message = "Aucun souffle ou vibration détecté sur votre fistule. Risque de thrombose ! Contactez IMMÉDIATEMENT votre néphrologue ou les urgences !",
                        severity = AlertSeverity.CRITICAL,
                        category = "Fistule",
                        actionText = "URGENCE SAMU"
                    )
                )
            }
            if (latestFistula.hasBleeding || latestFistula.hasRedness) {
                alerts.add(
                    MedicalAlert(
                        id = "alert_fistula_bleeding",
                        title = "Alerte Fistule : Saignement ou Rougeur",
                        message = "Complication locale suspectée sur le bras de dialyse. Surveillez et ne comprimez pas excessivement.",
                        severity = AlertSeverity.WARNING,
                        category = "Fistule"
                    )
                )
            }
        }

        // 4. Fever / Infection Alert
        val temp = latestDailyLog?.temperature ?: 36.6
        if (temp >= 38.0) {
            alerts.add(
                MedicalAlert(
                    id = "alert_fever",
                    title = "Fièvre (${temp}°C) - Risque d'Infection",
                    message = "Signe potentiel d'infection sur la fistule ou la voie centrale. Prenez contact avec l'équipe de néphrologie.",
                    severity = AlertSeverity.CRITICAL,
                    category = "Urgent"
                )
            )
        }

        // 5. Biology Alerts (Potassium & Phosphorus)
        if (latestLab != null) {
            if (latestLab.potassium > 5.5) {
                alerts.add(
                    MedicalAlert(
                        id = "alert_potassium_high",
                        title = "Hyperkaliémie (${latestLab.potassium} mmol/L)",
                        message = "Le potassium sanguin est élevé. Évitez strictement les bananes, chocolats, fruits secs et jus de fruits aujourd'hui.",
                        severity = AlertSeverity.CRITICAL,
                        category = "Biologie",
                        actionText = "Conseils régime"
                    )
                )
            }
            if (latestLab.phosphorus > 1.8) {
                alerts.add(
                    MedicalAlert(
                        id = "alert_phos_high",
                        title = "Hyperphosphorémie (${latestLab.phosphorus} mmol/L)",
                        message = "Le phosphore est élevé. N'oubliez pas de prendre vos chélateurs (ex: Renagel/Velphoro) au milieu de chaque repas.",
                        severity = AlertSeverity.WARNING,
                        category = "Biologie"
                    )
                )
            }
        }

        // 6. Daily Fluid Limit Alert
        if (todayFluidMl > fluidTarget) {
            val exceed = todayFluidMl - fluidTarget
            alerts.add(
                MedicalAlert(
                    id = "alert_fluid_exceeded",
                    title = "Restriction Hydrique Dépassée (+${exceed} ml)",
                    message = "Vous avez consommé ${todayFluidMl} ml de liquides sur votre objectif quotidien de ${fluidTarget} ml.",
                    severity = AlertSeverity.WARNING,
                    category = "Hydratation"
                )
            )
        }

        // 7. Symptoms alert
        if (latestDailyLog?.hasShortnessOfBreath == true) {
            alerts.add(
                MedicalAlert(
                    id = "alert_dyspnea",
                    title = "Essoufflement Déclaré",
                    message = "La difficulté respiratoire au repos ou à l'effort peut s'expliquer par un œdème aigu du poumon. Restez assis et prévenez un médecin.",
                    severity = AlertSeverity.CRITICAL,
                    category = "Urgent",
                    actionText = "Mode Urgence"
                )
            )
        }

        return alerts
    }
}
