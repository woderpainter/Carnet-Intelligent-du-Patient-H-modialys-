package com.example.data.domain

import android.content.Context
import android.content.Intent
import com.example.data.local.DailyLogEntity
import com.example.data.local.DialysisSessionEntity
import com.example.data.local.LabResultEntity
import com.example.data.local.PatientProfileEntity

object ExportReportHelper {

    fun generateTextSummary(
        profile: PatientProfileEntity?,
        sessions: List<DialysisSessionEntity>,
        dailyLogs: List<DailyLogEntity>,
        labResults: List<LabResultEntity>
    ): String {
        val name = "${profile?.firstName ?: "Mohamed"} ${profile?.lastName ?: "Benali"}"
        val center = profile?.dialysisCenterName ?: "Centre d'Hémodialyse Saint-Luc"
        val dryWeight = profile?.dryWeightKg ?: 68.5

        val sb = StringBuilder()
        sb.append("=========================================\n")
        sb.append("CARNET INTELLIGENT DU PATIENT HÉMODIALYSÉ\n")
        sb.append("RAPPORT DE SANTÉ HEDOMADAIRE & MENSUEL\n")
        sb.append("=========================================\n\n")
        sb.append("PATIENT : $name\n")
        sb.append("Centre de dialyse : $center\n")
        sb.append("Poids sec de référence : $dryWeight kg\n")
        sb.append("Voie d'accès : ${profile?.accessType ?: "FAV Gauche"}\n")
        sb.append("Groupe sanguin : ${profile?.bloodType ?: "O+"}\n")
        sb.append("Médecin réf. : ${profile?.physicianName ?: "Dr. Jean Dupont"}\n\n")

        sb.append("--- DERNIÈRES SÉANCES DE DIALYSE ---\n")
        sessions.take(5).forEach { s ->
            sb.append("• Date: ${s.date} | ${s.startTime}-${s.endTime} (${s.durationHours}h)\n")
            sb.append("  Poids avant: ${s.weightBefore} kg -> Poids après: ${s.weightAfter} kg (Poids sec: ${s.dryWeight} kg)\n")
            sb.append("  TA avant: ${s.bpSystolicBefore}/${s.bpDiastolicBefore} -> TA après: ${s.bpSystolicAfter}/${s.bpDiastolicAfter}\n")
            sb.append("  UF réalisée: ${s.actualUf} L / ${s.targetUf} L | Kt/V: ${s.ktV}\n")
            if (s.observations.isNotBlank()) sb.append("  Obs: ${s.observations}\n")
            sb.append("\n")
        }

        sb.append("--- DERNIERS DOSAGES BIOLOGIQUES ---\n")
        labResults.take(3).forEach { l ->
            sb.append("• Date: ${l.date}\n")
            sb.append("  Hémoglobine: ${l.hemoglobin} g/dL | Créatinine: ${l.creatinine} µmol/L | Urée: ${l.urea} mmol/L\n")
            sb.append("  Potassium (K+): ${l.potassium} mmol/L | Phosphore: ${l.phosphorus} mmol/L | Calcium: ${l.calcium} mmol/L\n")
            sb.append("  Kt/V: ${l.ktV} | URR: ${l.urr}%\n\n")
        }

        sb.append("--- SUIVI QUOTIDIEN RÉCENT ---\n")
        dailyLogs.take(5).forEach { d ->
            sb.append("• Date: ${d.date} | Poids: ${d.weight} kg | TA Matin: ${d.bpSystolicMorning}/${d.bpDiastolicMorning}\n")
            sb.append("  Liquides bus: ${d.fluidsDrunkMl} ml | Diurèse: ${d.diuresisMl} ml\n")
        }

        sb.append("\n=========================================\n")
        sb.append("Généré par l'application Carnet Dialyse\n")
        return sb.toString()
    }

    fun shareReport(context: Context, reportText: String) {
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, reportText)
            putExtra(Intent.EXTRA_SUBJECT, "Rapport de Santé Hémodialyse - Carnet Intelligent")
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Partager le rapport médical (PDF / Texte)")
        context.startActivity(shareIntent)
    }
}
