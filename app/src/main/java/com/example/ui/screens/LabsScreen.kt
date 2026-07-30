package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.LabResultEntity
import com.example.ui.components.LineTrendChart
import com.example.ui.theme.DangerRed
import com.example.ui.theme.PrimaryOcean
import com.example.ui.theme.SecondaryWater
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import com.example.util.AppStrings

@Composable
fun LabsScreen(
    viewModel: MainViewModel
) {
    val labResults by viewModel.labResults.collectAsState()
    val currentLang by viewModel.currentLanguage.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    val latestLab = labResults.firstOrNull()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = PrimaryOcean,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = AppStrings.tr(currentLang, "Ajouter bilan", "إضافة تحليل", "Add Lab Test", "Añadir análisis", "Laborwert hinzufügen", "Aggiungi analisi"))
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }

            item {
                Text(
                    text = AppStrings.tr(currentLang, "Suivi des Analyses Biologiques (Bilan Dialyse)", "متابعة التحاليل البيولوجية (نتائج الدياليز)", "Biological Analysis Tracking (Dialysis Labs)", "Seguimiento de Análisis Biológicos (Diálisis)", "Überwachung der Laborwerte (Dialyse-Bilanzen)", "Monitoraggio Analisi Biologiche (Dialisi)"),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = PrimaryOcean
                    )
                )
            }

            // Potassium Trend Chart
            item {
                val potassiumPoints = labResults.map { Pair(it.date, it.potassium) }
                LineTrendChart(
                    title = AppStrings.tr(currentLang, "Évolution du Potassium (K+)", "تطور البوتاسيوم (K+)", "Potassium (K+) Trend", "Evolución de Potasio (K+)", "Kalium-Verlauf (K+)", "Andamento Potassio (K+)"),
                    dataPoints = potassiumPoints,
                    targetValue = 5.2,
                    targetLabel = AppStrings.tr(currentLang, "Cible Max Recommandée (5.2 mmol/L)", "الحد الأقصى الموصى به (5.2 mmol/L)", "Max Recommended Target (5.2 mmol/L)", "Objetivo Máx Recomendado (5.2 mmol/L)", "Empfohlener Max-Zielwert (5.2 mmol/L)", "Obiettivo Max Consigliato (5.2 mmol/L)"),
                    unit = "mmol/L",
                    lineColor = if ((latestLab?.potassium ?: 0.0) > 5.5) DangerRed else SecondaryWater
                )
            }

            // Hemoglobin Trend Chart
            item {
                val hbPoints = labResults.map { Pair(it.date, it.hemoglobin) }
                LineTrendChart(
                    title = AppStrings.tr(currentLang, "Évolution de l'Hémoglobine (Hb)", "تطور الهيموغلوبين (Hb)", "Hemoglobin (Hb) Trend", "Evolución de Hemoglobina (Hb)", "Hämoglobin-Verlauf (Hb)", "Andamento Emoglobina (Hb)"),
                    dataPoints = hbPoints,
                    targetValue = 11.0,
                    targetLabel = AppStrings.tr(currentLang, "Cible Anémie Dialyse (10.0 - 12.0 g/dL)", "هدف فقر الدم للدياليز (10.0 - 12.0 g/dL)", "Dialysis Anemia Target (10.0 - 12.0 g/dL)", "Objetivo Anemia Diálisis (10.0 - 12.0 g/dL)", "Dialyse-Anämie Ziel (10.0 - 12.0 g/dL)", "Obiettivo Anemia Dialisi (10.0 - 12.0 g/dL)"),
                    unit = "g/dL",
                    lineColor = SuccessGreen
                )
            }

            // Latest Lab Details Breakdown
            latestLab?.let { lab ->
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Dernier Bilan du ${lab.date}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = PrimaryOcean.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = "Kt/V: ${lab.ktV} | URR: ${lab.urr}%",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = PrimaryOcean),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Biology Metrics Grid
                            LabMetricRow(name = "Potassium (K+)", value = "${lab.potassium} mmol/L", range = "3.5 - 5.2", status = getPotassiumStatus(lab.potassium))
                            LabMetricRow(name = "Phosphore", value = "${lab.phosphorus} mmol/L", range = "1.1 - 1.8", status = getPhosphorusStatus(lab.phosphorus))
                            LabMetricRow(name = "Hémoglobine", value = "${lab.hemoglobin} g/dL", range = "10.0 - 12.0", status = getHbStatus(lab.hemoglobin))
                            LabMetricRow(name = "Calcium", value = "${lab.calcium} mmol/L", range = "2.15 - 2.55", status = LabStatus.NORMAL)
                            LabMetricRow(name = "Créatinine", value = "${lab.creatinine} µmol/L", range = "600 - 900", status = LabStatus.NORMAL)
                            LabMetricRow(name = "Urée", value = "${lab.urea} mmol/L", range = "15 - 25", status = LabStatus.NORMAL)
                            LabMetricRow(name = "Ferritine", value = "${lab.ferritin} µg/L", range = "200 - 500", status = LabStatus.NORMAL)
                            LabMetricRow(name = "PTH (Parathormone)", value = "${lab.pth} pg/mL", range = "150 - 300", status = LabStatus.NORMAL)
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(60.dp)) }
        }

        if (showAddDialog) {
            AddLabDialog(
                onDismiss = { showAddDialog = false },
                onSave = { newLab ->
                    viewModel.addLabResult(newLab)
                    showAddDialog = false
                }
            )
        }
    }
}

enum class LabStatus { NORMAL, WARNING, DANGER }

@Composable
fun LabMetricRow(
    name: String,
    value: String,
    range: String,
    status: LabStatus
) {
    val (statusColor, statusText) = when (status) {
        LabStatus.NORMAL -> Pair(SuccessGreen, "OK")
        LabStatus.WARNING -> Pair(WarningAmber, "Attention")
        LabStatus.DANGER -> Pair(DangerRed, "Élevé")
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(text = name, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
            Text(text = "Cible : $range", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = statusColor.copy(alpha = 0.15f)
            ) {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = statusColor),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

fun getPotassiumStatus(k: Double): LabStatus = when {
    k > 5.5 -> LabStatus.DANGER
    k > 5.2 -> LabStatus.WARNING
    else -> LabStatus.NORMAL
}

fun getPhosphorusStatus(p: Double): LabStatus = when {
    p > 1.8 -> LabStatus.WARNING
    else -> LabStatus.NORMAL
}

fun getHbStatus(hb: Double): LabStatus = when {
    hb < 10.0 -> LabStatus.WARNING
    else -> LabStatus.NORMAL
}

@Composable
fun AddLabDialog(
    onDismiss: () -> Unit,
    onSave: (LabResultEntity) -> Unit
) {
    var date by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())) }
    var hb by remember { mutableStateOf("11.4") }
    var pot by remember { mutableStateOf("4.8") }
    var phos by remember { mutableStateOf("1.45") }
    var urea by remember { mutableStateOf("18.0") }
    var creat by remember { mutableStateOf("710") }
    var ktV by remember { mutableStateOf("1.45") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Nouveaux Résultats Biologiques",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = PrimaryOcean)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Date du bilan") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = pot,
                        onValueChange = { pot = it },
                        label = { Text("Potassium (mmol/L)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = phos,
                        onValueChange = { phos = it },
                        label = { Text("Phosphore (mmol/L)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = hb,
                        onValueChange = { hb = it },
                        label = { Text("Hémoglobine (g/dL)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = ktV,
                        onValueChange = { ktV = it },
                        label = { Text("Kt/V") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        onSave(
                            LabResultEntity(
                                date = date,
                                potassium = pot.toDoubleOrNull() ?: 4.8,
                                phosphorus = phos.toDoubleOrNull() ?: 1.45,
                                hemoglobin = hb.toDoubleOrNull() ?: 11.4,
                                urea = urea.toDoubleOrNull() ?: 18.0,
                                creatinine = creat.toDoubleOrNull() ?: 710.0,
                                ktV = ktV.toDoubleOrNull() ?: 1.45
                            )
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOcean),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Enregistrer les résultats", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
