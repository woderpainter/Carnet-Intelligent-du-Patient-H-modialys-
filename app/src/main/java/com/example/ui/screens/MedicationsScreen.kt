package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.MedicationEntity
import com.example.ui.theme.PrimaryOcean
import com.example.ui.theme.SecondaryWater
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.MainViewModel

import com.example.util.AppStrings

@Composable
fun MedicationsScreen(
    viewModel: MainViewModel
) {
    val medications by viewModel.medications.collectAsState()
    val currentLang by viewModel.currentLanguage.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    val takenCount = medications.count { it.isTakenToday }
    val totalCount = medications.size

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = PrimaryOcean,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = AppStrings.tr(currentLang, "Ajouter médicament", "إضافة دواء", "Add Medication", "Añadir medicamento", "Medikament hinzufügen", "Aggiungi farmaco"))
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

            // Title & Progress Card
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
                            Column {
                                Text(
                                    text = AppStrings.tr(currentLang, "Mes Médicaments & Chélateurs", "أدويتي والممتصات", "My Medications & Binders", "Mis Medicamentos y Quelantes", "Meine Medikamente & Binder", "I Miei Farmaci & Cheanti"),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryOcean
                                    )
                                )
                                Text(
                                    text = AppStrings.tr(currentLang, "Suivi quotidien des prises et rappels", "المتابعة اليومية للجرعات والـتذكير", "Daily doses and reminders tracking", "Seguimiento diario de tomas y recordatorios", "Tägliche Einnahmeverfolgung & Erinnerungen", "Monitoraggio giornaliero assunzioni e promemoria"),
                                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (takenCount == totalCount && totalCount > 0) SuccessGreen.copy(alpha = 0.15f) else WarningAmber.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = "$takenCount / $totalCount ${AppStrings.tr(currentLang, "pris", "تم تناولها", "taken", "tomados", "eingenommen", "assunti")}",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (takenCount == totalCount && totalCount > 0) SuccessGreen else WarningAmber
                                    ),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = PrimaryOcean.copy(alpha = 0.08f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = PrimaryOcean)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = AppStrings.tr(currentLang, "💡 Rappel Chélateurs (ex: Renagel) : À prendre strict au MILIEU du repas pour fixer le phosphore alimentaire !", "💡 تذكير الممتصات: تناولها أثناء الوجبة تمامًا لربط الفوسفور!", "💡 Binders Reminder: Take strictly IN THE MIDDLE of meals to bind dietary phosphorus!", "💡 Recordatorio Quelantes: ¡Tomar estrictamente EN MEDIO de la comida para fijar el fósforo!", "💡 Binder-Erinnerung: Strikte Einnahme MITTEN in der Mahlzeit zur Phosphatbindung!", "💡 Promemoria Cheanti: Da assumere rigorosamente A METÀ pasto per legare il fosforo!"),
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                )
                            }
                        }
                    }
                }
            }

            // List of Medications
            items(medications) { med ->
                MedicationItemCard(
                    medication = med,
                    currentLang = currentLang,
                    onToggle = { viewModel.toggleMedicationTaken(med) },
                    onDelete = { viewModel.deleteMedication(med.id) }
                )
            }

            item { Spacer(modifier = Modifier.height(60.dp)) }
        }

        if (showAddDialog) {
            AddMedicationDialog(
                currentLang = currentLang,
                onDismiss = { showAddDialog = false },
                onSave = { newMed ->
                    viewModel.addMedication(newMed)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun MedicationItemCard(
    medication: MedicationEntity,
    currentLang: String,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (medication.isTakenToday) MaterialTheme.colorScheme.surface.copy(alpha = 0.7f) else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = medication.isTakenToday,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(checkedColor = SuccessGreen)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = medication.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        textDecoration = if (medication.isTakenToday) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (medication.isTakenToday) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                    )
                )
                Text(
                    text = "${medication.dose} • ${medication.time} (${medication.frequency})",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
                if (medication.notes.isNotBlank()) {
                    Text(
                        text = "${AppStrings.tr(currentLang, "Note", "ملاحظة", "Note", "Nota", "Hinweis", "Nota")}: ${medication.notes}",
                        style = MaterialTheme.typography.labelSmall.copy(color = PrimaryOcean, fontSize = 11.sp)
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = AppStrings.tr(currentLang, "Supprimer", "حذف", "Delete", "Eliminar", "Löschen", "Elimina"), tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f))
            }
        }
    }
}

@Composable
fun AddMedicationDialog(
    currentLang: String,
    onDismiss: () -> Unit,
    onSave: (MedicationEntity) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var dose by remember { mutableStateOf("1 comprimé") }
    var time by remember { mutableStateOf("08:00") }
    var frequency by remember { mutableStateOf("Quotidien") }
    var category by remember { mutableStateOf("Chélateur du phosphore") }
    var notes by remember { mutableStateOf("") }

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
                        text = AppStrings.tr(currentLang, "Nouveau Médicament", "دواء جديد", "New Medication", "Nuevo Medicamento", "Neues Medikament", "Nuovo Farmaco"),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = PrimaryOcean)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = AppStrings.tr(currentLang, "Fermer", "إغلاق", "Close", "Cerrar", "Schließen", "Chiudi"))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(AppStrings.tr(currentLang, "Nom du médicament", "اسم الدواء", "Medication Name", "Nombre del medicamento", "Medikamentenname", "Nome del farmaco")) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = dose,
                        onValueChange = { dose = it },
                        label = { Text(AppStrings.tr(currentLang, "Dosage", "الجرعة", "Dose", "Dosis", "Dosis", "Dosaggio")) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = time,
                        onValueChange = { time = it },
                        label = { Text(AppStrings.tr(currentLang, "Heure", "الوقت", "Time", "Hora", "Uhrzeit", "Ora")) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text(AppStrings.tr(currentLang, "Catégorie", "الفئة", "Category", "Categoría", "Kategorie", "Categoria")) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(AppStrings.tr(currentLang, "Consignes de prise", "تعليمات الاستعمال", "Instructions", "Instrucciones", "Hinweise", "Istruzioni")) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onSave(
                                MedicationEntity(
                                    name = name,
                                    dose = dose,
                                    time = time,
                                    frequency = frequency,
                                    category = category,
                                    notes = notes
                                )
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOcean),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(AppStrings.tr(currentLang, "Ajouter le médicament", "إضافة الدواء", "Add Medication", "Añadir medicamento", "Medikament hinzufügen", "Aggiungi farmaco"), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
