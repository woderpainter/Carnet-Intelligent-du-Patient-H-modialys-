package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DailyLogEntity
import com.example.ui.components.LineTrendChart
import com.example.ui.theme.PrimaryOcean
import com.example.ui.theme.SecondaryWater
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import com.example.util.AppStrings

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyVitalsScreen(
    viewModel: MainViewModel,
    initialTab: String = "weight" // "weight", "bp", "vitals"
) {
    val dailyLogs by viewModel.dailyLogs.collectAsState()
    val profile by viewModel.profile.collectAsState()
    val currentLang by viewModel.currentLanguage.collectAsState()
    val latestLog = dailyLogs.firstOrNull()

    var weightInput by remember { mutableStateOf(latestLog?.weight?.toString() ?: "69.4") }
    var bpMatinInput by remember { mutableStateOf("${latestLog?.bpSystolicMorning ?: 128}/${latestLog?.bpDiastolicMorning ?: 80}") }
    var bpSoirInput by remember { mutableStateOf("${latestLog?.bpSystolicEvening ?: 130}/${latestLog?.bpDiastolicEvening ?: 82}") }
    var pulseInput by remember { mutableStateOf(latestLog?.pulse?.toString() ?: "72") }
    var tempInput by remember { mutableStateOf(latestLog?.temperature?.toString() ?: "36.6") }
    var diuresisInput by remember { mutableStateOf(latestLog?.diuresisMl?.toString() ?: "300") }
    var fluidsInput by remember { mutableStateOf(latestLog?.fluidsDrunkMl?.toString() ?: "550") }
    var fatigueLevel by remember { mutableFloatStateOf(latestLog?.fatigueLevel?.toFloat() ?: 2f) }
    var painLevel by remember { mutableFloatStateOf(latestLog?.painLevel?.toFloat() ?: 0f) }

    // Symptoms checkboxes
    var hasEdema by remember { mutableStateOf(latestLog?.hasEdema ?: false) }
    var hasBreathlessness by remember { mutableStateOf(latestLog?.hasShortnessOfBreath ?: false) }
    var hasNausea by remember { mutableStateOf(latestLog?.hasNausea ?: false) }
    var hasCramps by remember { mutableStateOf(latestLog?.hasCramps ?: false) }
    var hasPruritus by remember { mutableStateOf(latestLog?.hasPruritus ?: false) }

    val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title Header
        Text(
            text = AppStrings.tr(currentLang, "Suivi Quotidien des Constantes & Poids", "المتابعة اليومية للوزن والقياسات", "Daily Vitals & Weight Tracking", "Seguimiento Diario de Constantes y Peso", "Tägliche Überwachung von Vitalwerten & Gewicht", "Monitoraggio Giornaliero Costanti e Peso"),
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = PrimaryOcean
            )
        )

        // Trend Charts Section
        val weightPoints = dailyLogs.map { Pair(it.date, it.weight) }
        LineTrendChart(
            title = AppStrings.tr(currentLang, "Évolution du Poids vs Poids Sec", "تطور الوزن مقارنة بالوزن الجاف", "Weight Trend vs Dry Weight", "Evolución del Peso vs Peso Seco", "Gewichtsverlauf vs. Trockengewicht", "Evoluzione Peso vs Peso Secco"),
            dataPoints = weightPoints,
            targetValue = profile?.dryWeightKg ?: 68.5,
            targetLabel = "${AppStrings.tr(currentLang, "Poids Sec de Référence", "الوزن الجاف المرجعي", "Reference Dry Weight", "Peso Seco de Referencia", "Referenz-Trockengewicht", "Peso Secco di Riferimento")} (${profile?.dryWeightKg ?: 68.5} kg)",
            unit = "kg",
            lineColor = PrimaryOcean
        )

        // Input Form Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "${AppStrings.tr(currentLang, "Enregistrer les Constantes du Jour", "تسجيل قياسات اليوم", "Record Today's Vitals", "Registrar Constantes de Hoy", "Tageswerte erfassen", "Registra Costanti del Giorno")} ($todayStr)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = weightInput,
                        onValueChange = { weightInput = it },
                        label = { Text(AppStrings.tr(currentLang, "Poids (kg)", "الوزن (كغ)", "Weight (kg)", "Peso (kg)", "Gewicht (kg)", "Peso (kg)")) },
                        leadingIcon = { Icon(Icons.Default.MonitorWeight, contentDescription = null, tint = PrimaryOcean) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = tempInput,
                        onValueChange = { tempInput = it },
                        label = { Text(AppStrings.tr(currentLang, "Temp. (°C)", "الحرارة (°م)", "Temp. (°C)", "Temp. (°C)", "Temp. (°C)", "Temp. (°C)")) },
                        leadingIcon = { Icon(Icons.Default.Thermostat, contentDescription = null, tint = SecondaryWater) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = bpMatinInput,
                        onValueChange = { bpMatinInput = it },
                        label = { Text(AppStrings.tr(currentLang, "TA Matin (Syst/Diast)", "الضغط صباحاً", "Morning BP", "PA Mañana", "BD Morgens", "PA Mattina")) },
                        leadingIcon = { Icon(Icons.Default.Favorite, contentDescription = null, tint = SuccessGreen) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = bpSoirInput,
                        onValueChange = { bpSoirInput = it },
                        label = { Text(AppStrings.tr(currentLang, "TA Soir (Syst/Diast)", "الضغط مساءً", "Evening BP", "PA Tarde", "BD Abends", "PA Sera")) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = diuresisInput,
                        onValueChange = { diuresisInput = it },
                        label = { Text(AppStrings.tr(currentLang, "Diurèse (ml)", "كمية البول (مل)", "Diuresis (ml)", "Diuresis (ml)", "Diurese (ml)", "Diuresi (ml)")) },
                        leadingIcon = { Icon(Icons.Default.WaterDrop, contentDescription = null, tint = PrimaryOcean) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = fluidsInput,
                        onValueChange = { fluidsInput = it },
                        label = { Text(AppStrings.tr(currentLang, "Liquides bus (ml)", "السوائل (مل)", "Fluids drunk (ml)", "Líquidos tomados (ml)", "Flüssigkeit (ml)", "Liquidi assunti (ml)")) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Fatigue & Pain Sliders
                Text("${AppStrings.tr(currentLang, "Niveau de Fatigue", "مستوى التعب", "Fatigue Level", "Nivel de Fatiga", "Müdigkeitsgrad", "Livello di Affaticamento")} (${fatigueLevel.toInt()}/5)", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = fatigueLevel,
                    onValueChange = { fatigueLevel = it },
                    valueRange = 1f..5f,
                    steps = 3
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text("${AppStrings.tr(currentLang, "Niveau de Douleur", "مستوى الألم", "Pain Level", "Nivel de Dolor", "Schmerzgrad", "Livello di Dolore")} (${painLevel.toInt()}/10)", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = painLevel,
                    onValueChange = { painLevel = it },
                    valueRange = 0f..10f,
                    steps = 9
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Symptoms Filter Chips
                Text(AppStrings.tr(currentLang, "Symptômes & Signes d'Alerte :", "الأعراض وعلامات الخطر:", "Symptoms & Alert Signs:", "Síntomas y Signos de Alerta:", "Symptome & Warnzeichen:", "Sintomi e Segni di Allarme:"), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(6.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = hasEdema,
                        onClick = { hasEdema = !hasEdema },
                        label = { Text(AppStrings.tr(currentLang, "Œdèmes (jambes/visage)", "انتفاخ (الأرجل/الوجه)", "Edema (legs/face)", "Edemas (piernas/cara)", "Ödeme (Beine/Gesicht)", "Edemi (gambe/viso)")) }
                    )
                    FilterChip(
                        selected = hasBreathlessness,
                        onClick = { hasBreathlessness = !hasBreathlessness },
                        label = { Text(AppStrings.tr(currentLang, "Essoufflement", "ضيق التنفس", "Shortness of breath", "Dificultad respiratoria", "Atemnot", "Mancanza di respiro")) }
                    )
                    FilterChip(
                        selected = hasNausea,
                        onClick = { hasNausea = !hasNausea },
                        label = { Text(AppStrings.tr(currentLang, "Nausées / Vomissements", "غثيان / تقيؤ", "Nausea / Vomiting", "Náuseas / Vómitos", "Übelkeit / Erbrechen", "Nausea / Vomito")) }
                    )
                    FilterChip(
                        selected = hasCramps,
                        onClick = { hasCramps = !hasCramps },
                        label = { Text(AppStrings.tr(currentLang, "Crampes", "تقلصات عضلية", "Cramps", "Calambres", "Krämpfe", "Crampi")) }
                    )
                    FilterChip(
                        selected = hasPruritus,
                        onClick = { hasPruritus = !hasPruritus },
                        label = { Text(AppStrings.tr(currentLang, "Prurit (Démangeaisons)", "حكة جلدية", "Pruritus (Itching)", "Prurito (Picazón)", "Juckreiz", "Prurito (Prurito)")) }
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        val w = weightInput.toDoubleOrNull() ?: 69.4
                        val t = tempInput.toDoubleOrNull() ?: 36.6
                        val diur = diuresisInput.toIntOrNull() ?: 300
                        val fl = fluidsInput.toIntOrNull() ?: 550

                        val mParts = bpMatinInput.split("/")
                        val sysM = mParts.getOrNull(0)?.toIntOrNull() ?: 128
                        val diaM = mParts.getOrNull(1)?.toIntOrNull() ?: 80

                        val sParts = bpSoirInput.split("/")
                        val sysS = sParts.getOrNull(0)?.toIntOrNull() ?: 130
                        val diaS = sParts.getOrNull(1)?.toIntOrNull() ?: 82

                        viewModel.addDailyLog(
                            DailyLogEntity(
                                date = todayStr,
                                weight = w,
                                bpSystolicMorning = sysM,
                                bpDiastolicMorning = diaM,
                                bpSystolicEvening = sysS,
                                bpDiastolicEvening = diaS,
                                temperature = t,
                                diuresisMl = diur,
                                fluidsDrunkMl = fl,
                                fatigueLevel = fatigueLevel.toInt(),
                                painLevel = painLevel.toInt(),
                                hasEdema = hasEdema,
                                hasShortnessOfBreath = hasBreathlessness,
                                hasNausea = hasNausea,
                                hasCramps = hasCramps,
                                hasPruritus = hasPruritus
                            )
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOcean),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(AppStrings.tr(currentLang, "Enregistrer les données du jour", "حفظ بيانات اليوم", "Save Daily Data", "Guardar Datos del Día", "Tagesdaten Speichern", "Salva Dati del Giorno"), fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}
