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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.UploadFile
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
import com.example.data.local.AppointmentEntity
import com.example.data.local.DocumentEntity
import com.example.ui.theme.PrimaryOcean
import com.example.ui.theme.SecondaryWater
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.MainViewModel

import com.example.util.AppStrings

@Composable
fun CalendarScreen(
    viewModel: MainViewModel
) {
    val appointments by viewModel.appointments.collectAsState()
    val currentLang by viewModel.currentLanguage.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = AppStrings.tr(currentLang, "Calendrier Médical & Rendez-vous", "التقويم الطبي والمواعيد", "Medical Calendar & Appointments", "Calendario Médico y Citas", "Medizinischer Kalender & Termine", "Calendario Medico e Appuntamenti"),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = PrimaryOcean
                )
            )
        }

        items(appointments) { app ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(PrimaryOcean.copy(alpha = 0.12f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = PrimaryOcean)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = app.type, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text(text = "${app.date} ${AppStrings.tr(currentLang, "à", "على الساعة", "at", "a las", "um", "alle")} ${app.time} • ${app.doctorOrCenter}", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                        Text(text = app.location, style = MaterialTheme.typography.labelSmall.copy(color = SecondaryWater))
                    }
                }
            }
        }
    }
}

@Composable
fun DocumentsScreen(
    viewModel: MainViewModel
) {
    val documents by viewModel.documents.collectAsState()
    val currentLang by viewModel.currentLanguage.collectAsState()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    viewModel.addDocument(
                        DocumentEntity(
                            title = "Ordonnance Août 2026",
                            category = "Ordonnance",
                            date = "2026-07-29",
                            sizeKb = 320
                        )
                    )
                },
                containerColor = PrimaryOcean,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.UploadFile, contentDescription = AppStrings.tr(currentLang, "Ajouter document", "إضافة مستند", "Add Document", "Añadir documento", "Dokument hinzufügen", "Aggiungi documento"))
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = AppStrings.tr(currentLang, "Documents Médicaux & Ordonnances", "المستندات الطبية الوصفات", "Medical Documents & Prescriptions", "Documentos Médicos y Recetas", "Medizinische Dokumente & Rezepte", "Documenti Medici e Ricette"),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = PrimaryOcean
                    )
                )
            }

            items(documents) { doc ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(SecondaryWater.copy(alpha = 0.12f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Description, contentDescription = null, tint = SecondaryWater)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = doc.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            Text(text = "${doc.category} • ${doc.date} (${doc.sizeKb} KB)", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MessagesScreen(
    viewModel: MainViewModel
) {
    val currentLang by viewModel.currentLanguage.collectAsState()
    var messageText by remember { mutableStateOf("") }
    var chatLog by remember {
        mutableStateOf(
            listOf(
                Pair("Dr. Laurent Bernard", "Bonjour Mohamed, vos résultats biologiques de juillet sont très bons. Pensez à maintenir votre restriction d'eau à 750ml."),
                Pair("Vous", "Merci Docteur, je fais bien attention à ne pas saler les aliments.")
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = AppStrings.tr(currentLang, "Messagerie avec l'Équipe Médicale", "التواصل مع الفريق الطبي", "Messaging with Medical Team", "Mensajería con Equipo Médico", "Nachrichten an das Medizinische Team", "Messaggi con l'Equipe Medica"),
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = PrimaryOcean
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(chatLog) { msg ->
                val isMe = msg.first == "Vous"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isMe) PrimaryOcean else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.width(280.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (isMe) AppStrings.tr(currentLang, "Vous", "أنت", "You", "Usted", "Sie", "Tu") else msg.first,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isMe) Color.White.copy(alpha = 0.8f) else PrimaryOcean
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = msg.second,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = if (isMe) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = messageText,
                onValueChange = { messageText = it },
                placeholder = { Text(AppStrings.tr(currentLang, "Écrire au néphrologue...", "اكتب لطبيب الكلى...", "Write to nephrologist...", "Escribir al nefrólogo...", "An den Nephrologen schreiben...", "Scrivi al nefrologo...")) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (messageText.isNotBlank()) {
                        chatLog = chatLog + Pair("Vous", messageText)
                        messageText = ""
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .background(PrimaryOcean, CircleShape)
            ) {
                Icon(Icons.Default.Send, contentDescription = AppStrings.tr(currentLang, "Envoyer", "إرسال", "Send", "Enviar", "Senden", "Invia"), tint = Color.White)
            }
        }
    }
}
