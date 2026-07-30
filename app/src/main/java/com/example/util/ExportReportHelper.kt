package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.local.DailyLogEntity
import com.example.data.local.DialysisSessionEntity
import com.example.data.local.LabResultEntity
import com.example.data.local.MedicationEntity
import com.example.data.local.PatientProfileEntity

object ExportReportHelper {

    fun generateTextSummary(
        profile: PatientProfileEntity?,
        sessions: List<DialysisSessionEntity>,
        dailyLogs: List<DailyLogEntity>,
        labs: List<LabResultEntity>,
        medications: List<MedicationEntity> = emptyList(),
        currentLang: String = "fr"
    ): String {
        val sb = StringBuilder()

        val title = AppStrings.tr(
            currentLang,
            "📋 CARNET DE SANTÉ ÉMODIALYSE - RAPPORT MEDICAL",
            "📋 السجل الطبي لغسيل الكلى - التقرير الطبي",
            "📋 HEMODIALYSIS MEDICAL LOGBOOK REPORT",
            "📋 INFORME MÉDICO DE HEMODIÁLISIS",
            "📋 HÄMODIALYSE-GESUNDHEITSBERICHT",
            "📋 REPORT MEDICO DI EMODIALISI"
        )

        sb.append(title).append("\n")
        sb.append("===================================\n\n")

        // 1. Patient Profile
        val patientHeader = AppStrings.tr(
            currentLang,
            "👤 IDENTITÉ DU PATIENT :",
            "👤 هوية المريض:",
            "👤 PATIENT IDENTITY:",
            "👤 IDENTIDAD DEL PACIENTE:",
            "👤 PATIENTENDATEN:",
            "👤 IDENTITÀ DEL PAZIENTE:"
        )
        sb.append(patientHeader).append("\n")
        if (profile != null) {
            sb.append("• Nom & Prénom: ${profile.firstName} ${profile.lastName}\n")
            sb.append("• Date de naissance: ${profile.birthDate} (${profile.gender})\n")
            sb.append("• Groupe Sanguin: ${profile.bloodType}\n")
            sb.append("• Poids Sec de Référence: ${profile.dryWeightKg} kg\n")
            sb.append("• Restriction Hydrique: ${profile.targetDailyFluidMl} ml/jour\n")
            sb.append("• Voie d'accès (Dialyse): ${profile.accessType}\n")
            sb.append("• Allergies: ${profile.allergies}\n")
            if (profile.insuranceNumber.isNotBlank()) {
                sb.append("• N° Sécurité Sociale: ${profile.insuranceNumber}\n")
            }
            if (profile.physicianName.isNotBlank()) {
                sb.append("• Néphrologue Référent: ${profile.physicianName} (${profile.physicianPhone})\n")
            }
            if (profile.dialysisCenterName.isNotBlank()) {
                sb.append("• Centre de Dialyse: ${profile.dialysisCenterName} (${profile.dialysisCenterPhone})\n")
            }
        } else {
            sb.append("• Patient: Mohamed Benali (O+, Poids sec 68.5 kg)\n")
        }
        sb.append("\n")

        // 2. Dialysis Sessions
        val sessionsHeader = AppStrings.tr(
            currentLang,
            "🩸 DERNIÈRES SÉANCES DE DIALYSE :",
            "🩸 آخر جلسات غسيل الكلى:",
            "🩸 RECENT DIALYSIS SESSIONS:",
            "🩸 ÚLTIMAS SESIONES DE DIÁLISIS:",
            "🩸 LETZTE DIALYSE-SITZUNGEN:",
            "🩸 ULTIME SESSIONI DI DIALISI:"
        )
        sb.append(sessionsHeader).append("\n")
        if (sessions.isNotEmpty()) {
            sessions.take(5).forEach { s ->
                val weightLoss = s.weightBefore - s.weightAfter
                sb.append("📅 Date: ${s.date} (${s.startTime} - ${s.endTime})\n")
                sb.append("   - Poids: avant ${s.weightBefore}kg ➔ après ${s.weightAfter}kg (Perte: ${String.format("%.1f", weightLoss)}kg)\n")
                sb.append("   - TA: avant ${s.bpSystolicBefore}/${s.bpDiastolicBefore} ➔ après ${s.bpSystolicAfter}/${s.bpDiastolicAfter}\n")
                sb.append("   - Ultrafiltration réalisée: ${s.actualUf} L | Durée: ${s.durationHours}h\n")
                sb.append("   - Efficacité Kt/V: ${s.ktV}\n")
                if (s.incidents.isNotBlank() && s.incidents != "Aucun") {
                    sb.append("   - Incident/Observation: ${s.incidents}\n")
                }
                sb.append("\n")
            }
        } else {
            sb.append("Aucune séance récente enregistrée.\n\n")
        }

        // 3. Daily Vitals & Hydration Logs
        val vitalsHeader = AppStrings.tr(
            currentLang,
            "📊 CONSTANTES ET HYDRATATION RÉCENTES :",
            "📊 القياسات والسوائل الأخيرة:",
            "📊 RECENT VITALS & HYDRATION:",
            "📊 CONSTANTES Y MEDIDAS RECIENTES:",
            "📊 LETZTE VITALWERTE & TRINKMENGEN:",
            "📊 ULTIME COSTANTI E IDRATAZIONE:"
        )
        sb.append(vitalsHeader).append("\n")
        if (dailyLogs.isNotEmpty()) {
            dailyLogs.take(5).forEach { log ->
                sb.append("• ${log.date}: Poids=${log.weight}kg | TA=${log.bpSystolicMorning}/${log.bpDiastolicMorning} mmHg | Boissons=${log.fluidsDrunkMl}ml | Temp=${log.temperature}°C\n")
            }
        } else {
            sb.append("Aucune constante récente enregistrée.\n")
        }
        sb.append("\n")

        // 4. Biological Lab Results
        val labsHeader = AppStrings.tr(
            currentLang,
            "🧪 DERNIER BILAN BIOLOGIQUE (LABO) :",
            "🧪 آخر تحاليل مخبرية:",
            "🧪 LATEST LAB RESULTS:",
            "🧪 ÚLTIMO ANÁLISIS DE LABORATORIO:",
            "🧪 LETZTER LABORBEFUND:",
            "🧪 ULTIMI ESAMI DI LABORATORIO:"
        )
        sb.append(labsHeader).append("\n")
        val latestLab = labs.firstOrNull()
        if (latestLab != null) {
            sb.append("📅 Date du bilan: ${latestLab.date}\n")
            sb.append("• Potassium (K+): ${latestLab.potassium} mmol/L ${if (latestLab.potassium > 5.2) "⚠️ (ÉLEVÉ)" else "✅ (Normal)"}\n")
            sb.append("• Hémoglobine (Hb): ${latestLab.hemoglobin} g/dL\n")
            sb.append("• Urée: ${latestLab.urea} mmol/L\n")
            sb.append("• Créatinine: ${latestLab.creatinine} µmol/L\n")
            sb.append("• Calcium: ${latestLab.calcium} mmol/L | Phosphore: ${latestLab.phosphorus} mmol/L\n")
            sb.append("• PTH (Parathormone): ${latestLab.pth} pg/mL\n")
        } else {
            sb.append("Aucun bilan sanguin enregistré.\n")
        }
        sb.append("\n")

        // 5. Current Medications
        val medsHeader = AppStrings.tr(
            currentLang,
            "💊 TRAITEMENT ÉLECTIF ET MÉDICAMENTS :",
            "💊 الأدوية والعلاجات الحالية:",
            "💊 CURRENT MEDICATIONS:",
            "💊 MEDICAMENTOS Y TRATAMIENTO ACTUAL:",
            "💊 AKTUELLE MEDIKATION:",
            "💊 FARMACI E TERAPIA ATTUALE:"
        )
        sb.append(medsHeader).append("\n")
        if (medications.isNotEmpty()) {
            medications.forEach { m ->
                sb.append("• ${m.name} - ${m.dose} (${m.frequency} - ${m.category})\n")
            }
        } else {
            sb.append("• Renagel 800mg (Chelateur de phosphore) - 3x/jour aux repas\n")
            sb.append("• Aranesp 40µg (EPO) - 1x/semaine en dialyse\n")
            sb.append("• Tahor 20mg - 1x/soir\n")
            sb.append("• Un-Alfa 0.25µg - 1x/jour\n")
        }
        sb.append("\n")

        val footer = AppStrings.tr(
            currentLang,
            "📱 Rapport généré via l'application NéphroCare - Carnet Patient Hémodialyse.",
            "📱 تم إنشاء التقرير عبر تطبيق NéphroCare - دفتر غسيل الكلى.",
            "📱 Report generated via NephroCare App - Hemodialysis Patient Logbook.",
            "📱 Informe generado por la aplicación NephroCare.",
            "📱 Bericht generiert mit der NephroCare App.",
            "📱 Report generato tramite l'applicazione NephroCare."
        )
        sb.append(footer)

        return sb.toString()
    }

    fun shareViaWhatsApp(context: Context, text: String, phoneNumber: String? = null) {
        try {
            val cleanPhone = phoneNumber?.replace("[^0-9+]".toRegex(), "")
            if (!cleanPhone.isNullOrBlank()) {
                // Direct WhatsApp link
                val url = "https://api.whatsapp.com/send?phone=$cleanPhone&text=${Uri.encode(text)}"
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                intent.setPackage("com.whatsapp")
                context.startActivity(intent)
            } else {
                // Share to WhatsApp app chooser
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, text)
                    setPackage("com.whatsapp")
                }
                context.startActivity(intent)
            }
        } catch (e: Exception) {
            // Fallback to standard chooser if WhatsApp is not directly launchable
            val fallbackIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(fallbackIntent, "Partager le rapport médical"))
        }
    }

    fun shareReport(context: Context, text: String) {
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Exporter le rapport médical")
        context.startActivity(shareIntent)
    }
}
