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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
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
import com.example.data.local.DialysisSessionEntity
import com.example.ui.theme.PrimaryOcean
import com.example.ui.theme.SecondaryWater
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import com.example.util.AppStrings

@Composable
fun SessionsScreen(
    viewModel: MainViewModel
) {
    val sessions by viewModel.sessions.collectAsState()
    val profile by viewModel.profile.collectAsState()
    val currentLang by viewModel.currentLanguage.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = PrimaryOcean,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = AppStrings.tr(currentLang, "Ajouter une séance", "إضافة حصة", "Add Session", "Añadir sesión", "Sitzung hinzufügen", "Aggiungi sessione"))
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = AppStrings.tr(currentLang, "Suivi des Séances d'Hémodialyse", "متابعة حصص غسيل الكلى", "Hemodialysis Sessions Tracking", "Seguimiento de Sesiones de Hemodiálisis", "Hämodialyse-Sitzungsverfolgung", "Monitoraggio Sessioni Emodialisi"),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = PrimaryOcean
                            )
                        )
                        Text(
                            text = AppStrings.tr(currentLang, "Registre médical des paramètres de dialyse", "السجل الطبي لمعايير الدياليز", "Medical record of dialysis parameters", "Registro médico de parámetros de diálisis", "Medizinisches Register der Dialyseparameter", "Registro medico dei parametri di dialisi"),
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                }
            }

            if (sessions.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(AppStrings.tr(currentLang, "Aucune séance enregistrée pour le moment.", "لا توجد حصص مسجلة حتى الآن.", "No sessions recorded yet.", "No hay sesiones registradas.", "Noch keine Sitzungen aufgezeichnet.", "Nessuna sessione registrata."))
                        }
                    }
                }
            } else {
                items(sessions) { session ->
                    SessionCard(session = session, currentLang = currentLang)
                }
            }

            item { Spacer(modifier = Modifier.height(60.dp)) }
        }

        if (showAddDialog) {
            AddSessionDialog(
                defaultDryWeight = profile?.dryWeightKg ?: 68.5,
                currentLang = currentLang,
                onDismiss = { showAddDialog = false },
                onSave = { newSession ->
                    viewModel.addSession(newSession)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun SessionCard(session: DialysisSessionEntity, currentLang: String) {
    val weightLoss = session.weightBefore - session.weightAfter

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Date & Duration
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(PrimaryOcean.copy(alpha = 0.12f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalHospital,
                            contentDescription = null,
                            tint = PrimaryOcean,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "${AppStrings.tr(currentLang, "Séance du", "جلسة يوم", "Session of", "Sesión del", "Sitzung vom", "Sessione del")} ${session.date}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${session.startTime} - ${session.endTime} (${session.durationHours}h)",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SuccessGreen.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "Kt/V = ${session.ktV}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = SuccessGreen
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Details Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(AppStrings.tr(currentLang, "Poids Avant/Après", "الوزن قبل/بعد", "Weight Before/After", "Peso Antes/Después", "Gewicht Vorher/Nachher", "Peso Prima/Dopo"), style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                    Text(
                        "${session.weightBefore} kg → ${session.weightAfter} kg",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text("${AppStrings.tr(currentLang, "Perte", "النقصان", "Loss", "Pérdida", "Verlust", "Perdita")}: ${String.format("%.1f", weightLoss)} kg", style = MaterialTheme.typography.labelSmall.copy(color = PrimaryOcean))
                }

                Column {
                    Text(AppStrings.tr(currentLang, "TA Avant/Après", "الضغط قبل/بعد", "BP Before/After", "PA Antes/Después", "Blutdruck Vorher/Nachher", "PA Prima/Dopo"), style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                    Text(
                        "${session.bpSystolicBefore}/${session.bpDiastolicBefore} → ${session.bpSystolicAfter}/${session.bpDiastolicAfter}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text("Pso: ${session.pulseBefore} bpm", style = MaterialTheme.typography.labelSmall)
                }

                Column {
                    Text(AppStrings.tr(currentLang, "UF (Ultrafiltration)", "التشريح ال فائق", "UF (Ultrafiltration)", "UF (Ultrafiltración)", "UF (Ultrafiltration)", "UF (Ultrafiltrazione)"), style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                    Text(
                        "${session.actualUf} L / ${session.targetUf} L",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = SecondaryWater)
                    )
                    Text("Qb: ${session.qb} ml/min", style = MaterialTheme.typography.labelSmall)
                }
            }

            if (session.observations.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Obs: ${session.observations}",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AddSessionDialog(
    defaultDryWeight: Double,
    currentLang: String,
    onDismiss: () -> Unit,
    onSave: (DialysisSessionEntity) -> Unit
) {
    var date by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())) }
    var startTime by remember { mutableStateOf("07:30") }
    var endTime by remember { mutableStateOf("11:30") }
    var weightBefore by remember { mutableStateOf("70.5") }
    var weightAfter by remember { mutableStateOf("68.5") }
    var bpBefore by remember { mutableStateOf("145/85") }
    var bpAfter by remember { mutableStateOf("125/78") }
    var targetUf by remember { mutableStateOf("2.0") }
    var actualUf by remember { mutableStateOf("2.0") }
    var qb by remember { mutableStateOf("320") }
    var ktV by remember { mutableStateOf("1.45") }
    var observations by remember { mutableStateOf(AppStrings.tr(currentLang, "Séance bien tolérée", "حصة جيدة التحمل", "Well tolerated session", "Sesión bien tolerada", "Gut vertragene Sitzung", "Sessione ben tollerata")) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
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
                        text = AppStrings.tr(currentLang, "Nouvelle Séance de Dialyse", "حصة دياليز جديدة", "New Dialysis Session", "Nueva Sesión de Diálisis", "Neue Dialysesitzung", "Nuova Sessione di Dialisi"),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = PrimaryOcean)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = AppStrings.tr(currentLang, "Fermer", "إغلاق", "Close", "Cerrar", "Schließen", "Chiudi"))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("Date (AAAA-MM-JJ)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = { startTime = it },
                        label = { Text(AppStrings.tr(currentLang, "Début", "البداية", "Start", "Inicio", "Start", "Inizio")) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = weightBefore,
                        onValueChange = { weightBefore = it },
                        label = { Text(AppStrings.tr(currentLang, "Poids Avant (kg)", "الوزن قبل (كغ)", "Weight Before (kg)", "Peso Antes (kg)", "Gewicht Vorher (kg)", "Peso Prima (kg)")) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = weightAfter,
                        onValueChange = { weightAfter = it },
                        label = { Text(AppStrings.tr(currentLang, "Poids Après (kg)", "الوزن بعد (كغ)", "Weight After (kg)", "Peso Después (kg)", "Gewicht Nachher (kg)", "Peso Dopo (kg)")) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = bpBefore,
                        onValueChange = { bpBefore = it },
                        label = { Text(AppStrings.tr(currentLang, "TA Avant (Syst/Diast)", "الضغط قبل", "BP Before", "PA Antes", "BD Vorher", "PA Prima")) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = bpAfter,
                        onValueChange = { bpAfter = it },
                        label = { Text(AppStrings.tr(currentLang, "TA Après (Syst/Diast)", "الضغط بعد", "BP After", "PA Después", "BD Nachher", "PA Dopo")) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = targetUf,
                        onValueChange = { targetUf = it },
                        label = { Text(AppStrings.tr(currentLang, "UF Prog (L)", "المستهدف (لتر)", "Target UF (L)", "UF Prog (L)", "UF Solldosis (L)", "UF Target (L)")) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = actualUf,
                        onValueChange = { actualUf = it },
                        label = { Text(AppStrings.tr(currentLang, "UF Réal (L)", "المستخرج (لتر)", "Actual UF (L)", "UF Real (L)", "UF Istwert (L)", "UF Effettiva (L)")) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = qb,
                        onValueChange = { qb = it },
                        label = { Text("Qb (ml/min)") },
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

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = observations,
                    onValueChange = { observations = it },
                    label = { Text(AppStrings.tr(currentLang, "Observations & Commentaires", "الملاحظات والتعليقات", "Observations & Notes", "Observaciones y Comentarios", "Beobachtungen & Hinweise", "Osservazioni & Note")) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        val wBefore = weightBefore.toDoubleOrNull() ?: 70.0
                        val wAfter = weightAfter.toDoubleOrNull() ?: 68.5
                        val bpBParts = bpBefore.split("/")
                        val sysB = bpBParts.getOrNull(0)?.toIntOrNull() ?: 145
                        val diaB = bpBParts.getOrNull(1)?.toIntOrNull() ?: 85

                        val bpAParts = bpAfter.split("/")
                        val sysA = bpAParts.getOrNull(0)?.toIntOrNull() ?: 125
                        val diaA = bpAParts.getOrNull(1)?.toIntOrNull() ?: 78

                        onSave(
                            DialysisSessionEntity(
                                date = date,
                                startTime = startTime,
                                endTime = endTime,
                                weightBefore = wBefore,
                                weightAfter = wAfter,
                                dryWeight = defaultDryWeight,
                                bpSystolicBefore = sysB,
                                bpDiastolicBefore = diaB,
                                bpSystolicAfter = sysA,
                                bpDiastolicAfter = diaA,
                                targetUf = targetUf.toDoubleOrNull() ?: 2.0,
                                actualUf = actualUf.toDoubleOrNull() ?: 2.0,
                                qb = qb.toIntOrNull() ?: 320,
                                ktV = ktV.toDoubleOrNull() ?: 1.45,
                                observations = observations
                            )
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOcean),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(AppStrings.tr(currentLang, "Enregistrer la Séance", "حفظ الحصة", "Save Session", "Guardar Sesión", "Sitzung Speichern", "Salva Sessione"), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
