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
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.example.data.local.FistulaLogEntity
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
fun FistulaScreen(
    viewModel: MainViewModel,
    onNavigateEmergency: () -> Unit
) {
    val fistulaLogs by viewModel.fistulaLogs.collectAsState()
    val profile by viewModel.profile.collectAsState()
    val currentLang by viewModel.currentLanguage.collectAsState()

    var isThrillPresent by remember { mutableStateOf(true) }
    var isBruitPresent by remember { mutableStateOf(true) }
    var hasRedness by remember { mutableStateOf(false) }
    var hasPain by remember { mutableStateOf(false) }
    var hasBleeding by remember { mutableStateOf(false) }
    var isArmSwollen by remember { mutableStateOf(false) }
    var isHandCold by remember { mutableStateOf(false) }
    var comments by remember { mutableStateOf("") }
    var photoSimulated by remember { mutableStateOf(false) }

    val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Text(
            text = AppStrings.tr(currentLang, "Surveillance de l'Accès Vasculaire (Fistule FAV)", "مراقبة الوصلة الوعائية (الفستول)", "Vascular Access Monitoring (AV Fistula)", "Monitoreo del Acceso Vascular (Fístula)", "Gefäßzugangsüberwachung (AV-Fistel)", "Monitoraggio Accesso Vascolare (Fistola FAV)"),
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = PrimaryOcean
            )
        )

        // FAV Status Hero Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(PrimaryOcean.copy(alpha = 0.12f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Healing,
                            contentDescription = null,
                            tint = PrimaryOcean,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = profile?.accessType ?: AppStrings.tr(currentLang, "Fistule Artério-Veineuse (FAV Gauche)", "ناصور شرياني وريدي (يسار)", "Arteriovenous Fistula (Left AVF)", "Fístula Arteriovenosa (FAV Izquierda)", "Arteriovenöse Fistel (AVF links)", "Fistola Arterovenosa (FAV Sinistra)"),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${AppStrings.tr(currentLang, "Créée le", "تاريخ الإنشاء", "Created on", "Creada el", "Erstellt am", "Creata il")} ${profile?.dialysisStartDate ?: "15 Septembre 2021"}",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Rule of Thumb Checklist
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = AppStrings.tr(currentLang, "📌 RÈGLE D'OR DE LA FISTULE :", "📌 القاعدة الذهبية للفستول:", "📌 GOLDEN RULE OF THE FISTULA:", "📌 REGLA DE ORO DE LA FÍSTULA:", "📌 GOLDENE REGEL DER FISTEL:", "📌 REGOLA D'ORO DELLA FISTOLA:"),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = PrimaryOcean)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = AppStrings.tr(currentLang,
                                "1. Palpez le Thrill (vibration) 2 fois par jour.\n2. NE JAMAIS prendre la tension ni faire une prise de sang sur ce bras.\n3. Évitez les vêtements serrés et les montres lourdes.",
                                "1. إفحص الإهتزاز (Thrill) مرتين يومياً.\n2. لا تقيس الضغط أو تأخذ دماً من هذا الذراع أبداً.\n3. تجنب الملابس الضيقة والساعات الثقيلة.",
                                "1. Palpate the Thrill (vibration) twice daily.\n2. NEVER take BP or blood samples on this arm.\n3. Avoid tight clothing and heavy watches.",
                                "1. Palpe el Thrill 2 veces al día.\n2. NUNCA tome la presión ni saque sangre de este brazo.\n3. Evite ropa apretada y relojes pesados.",
                                "1. Ertasten Sie das Schwirren 2x täglich.\n2. NIEMALS Blutdruck messen oder Blut abnehmen an diesem Arm.\n3. Vermeiden Sie enge Kleidung.",
                                "1. Palpare il Thrill 2 volte al giorno.\n2. MAI misurare la pressione o prelevare sangue su questo braccio.\n3. Evitare vestiti stretti."
                            ),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
                        )
                    }
                }
            }
        }

        // Daily Check Form
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "${AppStrings.tr(currentLang, "Contrôle Quotidien de la Fistule", "الفحص اليومي للفستول", "Daily Fistula Check", "Control Diario de la Fístula", "Tägliche Fistelkontrolle", "Controllo Giornaliero Fistola")} ($todayStr)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Thrill Switch (Vibration tactile)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AppStrings.tr(currentLang, "Thrill Présent (Vibration)", "الإهتزاز موجود (Thrill)", "Thrill Present (Vibration)", "Thrill Presente (Vibración)", "Schwirren vorhanden", "Thrill Presente (Vibrazione)"),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = AppStrings.tr(currentLang, "Signe vital d'une fistule perméable", "علامة حيوية لسلامة الفستول", "Vital sign of a working fistula", "Signo vital de fístula permeable", "Vitalzeichen einer intakten Fistel", "Segno vitale di una fistola pervia"),
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                    Switch(
                        checked = isThrillPresent,
                        onCheckedChange = { isThrillPresent = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = SuccessGreen,
                            uncheckedTrackColor = DangerRed
                        )
                    )
                }

                if (!isThrillPresent) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DangerRed.copy(alpha = 0.15f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = DangerRed)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = AppStrings.tr(currentLang, "⚠️ ALERTE : L'absence de thrill indique un risque de thrombose. Contactez d'urgence votre néphrologue !", "⚠️ تنبيه: غياب الإهتزاز يشير إلى خطر انسداد الفستول. اتصل بطبيبك فوراً!", "⚠️ ALERT: Absence of thrill indicates risk of thrombosis. Contact nephrologist immediately!", "⚠️ ALERTA: La falta de thrill indica riesgo de trombosis. ¡Contacte a su nefriólogo!", "⚠️ WARNUNG: Fehlen des Schwirrens deutet auf Thrombose hin. Sofort Arzt kontaktieren!", "⚠️ ALLERTA: L'assenza di thrill indica rischio di trombosi. Contatta subito il nefrologo!"),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = DangerRed)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Bruit Switch
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = AppStrings.tr(currentLang, "Souffle Audible (Stéthoscope)", "صوت الجريان مسموع", "Bruit Audible (Stethoscope)", "Soplido Audible (Estetoscopio)", "Strömungsgeräusch hörbar", "Soffio Udibile (Stetoscopio)"), style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = isBruitPresent,
                        onCheckedChange = { isBruitPresent = it }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(text = AppStrings.tr(currentLang, "Anomalies éventuelles :", "الأعراض غير الطبيعية:", "Possible abnormalities:", "Anomalías eventuales:", "Mögliche Auffälligkeiten:", "Eventuali anomalie:"), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = hasRedness, onCheckedChange = { hasRedness = it })
                    Text(AppStrings.tr(currentLang, "Rougeur ou chaleur locale", "احمرار أو حرارة مكان الفستول", "Redness or local heat", "Enrojecimiento o calor local", "Rötung oder lokale Wärme", "Arrossamento o calore locale"), style = MaterialTheme.typography.bodyMedium)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = hasPain, onCheckedChange = { hasPain = it })
                    Text(AppStrings.tr(currentLang, "Douleur ou sensibilité au toucher", "ألم عند اللمس", "Pain or tenderness", "Dolor o sensibilidad al tacto", "Schmerzen oder Empfindlichkeit", "Dolore o sensibilità al tatto"), style = MaterialTheme.typography.bodyMedium)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = hasBleeding, onCheckedChange = { hasBleeding = it })
                    Text(AppStrings.tr(currentLang, "Saignement au point de ponction", "نزيف من مكان الوخز", "Bleeding at puncture site", "Sangrado en punto de punción", "Blutung an der Einstichstelle", "Sanguinamento al punto di puntura"), style = MaterialTheme.typography.bodyMedium)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isArmSwollen, onCheckedChange = { isArmSwollen = it })
                    Text(AppStrings.tr(currentLang, "Bras gonflé ou œdème du membre", "انتفاخ الذراع", "Swollen arm or edema", "Brazo hinchado o edema", "Arm geschwollen oder Ödem", "Braccio gonfio o edema"), style = MaterialTheme.typography.bodyMedium)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isHandCold, onCheckedChange = { isHandCold = it })
                    Text(AppStrings.tr(currentLang, "Main froide ou engourdie (vol)", "برودة أو تنميل اليد", "Cold or numb hand (steal syndrome)", "Mano fría o entumecida", "Kalte oder taube Hand", "Mano fredda o intorpidita"), style = MaterialTheme.typography.bodyMedium)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Simulated Photo button
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { photoSimulated = !photoSimulated }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = PrimaryOcean)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (photoSimulated) AppStrings.tr(currentLang, "📷 Photo enregistrée", "📷 تم حفظ الصورة", "📷 Photo saved", "📷 Foto guardada", "📷 Foto gespeichert", "📷 Foto salvata") else AppStrings.tr(currentLang, "📸 Prendre une photo du point de ponction", "📸 التقاط صورة لمكان الوخز", "📸 Take a photo of puncture site", "📸 Tomar foto del punto de punción", "📸 Foto der Einstichstelle machen", "📸 Scatta foto al punto di puntura"),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = comments,
                    onValueChange = { comments = it },
                    label = { Text(AppStrings.tr(currentLang, "Commentaires ou observations", "ملاحظات أو تعليقات", "Comments or notes", "Comentarios u observaciones", "Kommentare oder Beobachtungen", "Commenti o osservazioni")) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        viewModel.addFistulaLog(
                            FistulaLogEntity(
                                date = todayStr,
                                isThrillPresent = isThrillPresent,
                                isBruitPresent = isBruitPresent,
                                hasRedness = hasRedness,
                                hasPain = hasPain,
                                hasBleeding = hasBleeding,
                                isArmSwollen = isArmSwollen,
                                isHandCold = isHandCold,
                                comments = comments
                            )
                        )
                        if (!isThrillPresent) {
                            onNavigateEmergency()
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!isThrillPresent) DangerRed else PrimaryOcean
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (!isThrillPresent) AppStrings.tr(currentLang, "ALERT NÉPHROLOGUE & SAUVEGARDER", "تنبيه الطبيب وحفظ", "ALERT NEPHROLOGIST & SAVE", "ALERTA NEFRÓLOGO Y GUARDAR", "NOTARZT ALARMIEREN & SPEICHERN", "ALLERTA NEFROLOGO & SALVA") else AppStrings.tr(currentLang, "Enregistrer le contrôle", "حفظ الفحص", "Save Check", "Guardar Control", "Kontrolle Speichern", "Salva Controllo"),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // History Log List
        Text(
            text = AppStrings.tr(currentLang, "Historique de Surveillance", "سجل المراقبة", "Monitoring History", "Historial de Monitoreo", "Überwachungsverlauf", "Cronologia Monitoraggio"),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )

        fistulaLogs.take(5).forEach { log ->
            FistulaLogItemCard(log = log, currentLang = currentLang)
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
fun FistulaLogItemCard(log: FistulaLogEntity, currentLang: String) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            if (log.isThrillPresent) SuccessGreen.copy(alpha = 0.15f) else DangerRed.copy(alpha = 0.15f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (log.isThrillPresent) Icons.Default.CheckCircle else Icons.Default.Warning,
                        contentDescription = null,
                        tint = if (log.isThrillPresent) SuccessGreen else DangerRed,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = log.date, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Text(
                        text = if (log.isThrillPresent) AppStrings.tr(currentLang, "Thrill normal", "الإهتزاز طبيعي", "Normal thrill", "Thrill normal", "Schwirren normal", "Thrill normale") else AppStrings.tr(currentLang, "⚠️ Thrill ABSENT", "⚠️ غياب الإهتزاز", "⚠️ Thrill ABSENT", "⚠️ Thrill AUSENTE", "⚠️ FEHLENDE Schwirren", "⚠️ Thrill ASSENTE"),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = if (log.isThrillPresent) SuccessGreen else DangerRed,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            if (log.comments.isNotBlank()) {
                Text(
                    text = log.comments,
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
            }
        }
    }
}
