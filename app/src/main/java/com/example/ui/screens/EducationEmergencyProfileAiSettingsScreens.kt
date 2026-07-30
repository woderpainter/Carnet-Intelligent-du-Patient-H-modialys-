package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.HelpCenter
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.util.ExportReportHelper
import com.example.data.local.PatientProfileEntity
import com.example.R
import com.example.ui.navigation.Screen
import com.example.ui.theme.DangerRed
import com.example.ui.theme.PrimaryOcean
import com.example.ui.theme.SecondaryWater
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.MainViewModel

import com.example.util.AppStrings

@Composable
fun EmergencyScreen(
    viewModel: MainViewModel
) {
    val profile by viewModel.profile.collectAsState()
    val currentLang by viewModel.currentLanguage.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Red Emergency Banner
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = DangerRed),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(Color.White.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = "SOS",
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = AppStrings.tr(currentLang, "MODE URGENCE MÉDICALE", "وضع الطوارئ الطبي", "MEDICAL EMERGENCY MODE", "MODO DE EMERGENCIA MÉDICA", "MEDIZINISCHER NOTFALLMODUS", "MODALITÀ EMERGENZA MEDICA"),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )

                Text(
                    text = AppStrings.tr(currentLang, "Appel rapide & transmission d'identité médicale", "اتصال سريع ونقل الهوية الطبية", "Quick call & medical identity transfer", "Llamada rápida y transmisión de identidad médica", "Schnellruf & Übertragung der medizinischen Identität", "Chiamata rapida e trasmissione identità medica"),
                    style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.85f))
                )
            }
        }

        // 1-Tap Emergency Call Triggers
        Text(
            text = AppStrings.tr(currentLang, "Boutons d'Appel Direct 1-Tap", "أزرار الاتصال المباشر بنقرة واحدة", "1-Tap Direct Call Buttons", "Botones de Llamada Directa 1-Tap", "1-Tap Direktruftasten", "Pulsanti Chiamata Diretta 1-Tap"),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            EmergencyCallButton(
                title = AppStrings.tr(currentLang, "SAMU (15)", "الإسعاف (15)", "SAMU / Emergency", "SAMU / Urgencias", "Notruf (15)", "SAMU / Emergenza"),
                subtitle = AppStrings.tr(currentLang, "Urgence vitale", "حالة طارئة جداً", "Life threatening", "Urgencia vital", "Lebensgefahr", "Emergenza vitale"),
                phone = "15",
                color = DangerRed,
                modifier = Modifier.weight(1f),
                context = context
            )
            EmergencyCallButton(
                title = AppStrings.tr(currentLang, "Centre Dialyse", "مركز الدياليز", "Dialysis Center", "Centro de Diálisis", "Dialysezentrum", "Centro Dialisi"),
                subtitle = profile?.dialysisCenterName ?: "Saint-Luc",
                phone = profile?.dialysisCenterPhone ?: "+33 1 42 68 00 00",
                color = PrimaryOcean,
                modifier = Modifier.weight(1f),
                context = context
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            EmergencyCallButton(
                title = AppStrings.tr(currentLang, "Néphrologue", "طبيب الكلى", "Nephrologist", "Nefrólogo", "Nephrologe", "Nefrologo"),
                subtitle = profile?.physicianName ?: "Dr. Dupont",
                phone = profile?.physicianPhone ?: "+33 1 42 68 00 15",
                color = SecondaryWater,
                modifier = Modifier.weight(1f),
                context = context
            )
            EmergencyCallButton(
                title = AppStrings.tr(currentLang, "Proche / Contact", "جهة اتصال طوارئ", "Emergency Contact", "Contacto de Emergencia", "Notfallkontakt", "Contatto di Emergenza"),
                subtitle = profile?.emergencyContactName ?: "Épouse",
                phone = profile?.emergencyContactPhone ?: "+33 6 98 76 54 32",
                color = WarningAmber,
                modifier = Modifier.weight(1f),
                context = context
            )
        }

        // Medical Passport Card (Passeport Médical d'Urgence)
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = AppStrings.tr(currentLang, "📋 PASSEPORT MÉDICAL DU PATIENT", "📋 الجواز الطبي للمريض", "📋 PATIENT MEDICAL PASSPORT", "📋 PASAPORTE MÉDICO DEL PACIENTE", "📋 MEDIZINISCHER PASS DES PATIENTEN", "📋 PASSAPORTO MEDICO DEL PAZIENTE"),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = PrimaryOcean)
                )

                Spacer(modifier = Modifier.height(12.dp))

                PassportItem(label = AppStrings.tr(currentLang, "Nom & Prénom", "الاسم واللقب", "Full Name", "Nombre y Apellido", "Name & Vorname", "Nome e Cognome"), value = "${profile?.firstName} ${profile?.lastName}")
                PassportItem(label = AppStrings.tr(currentLang, "Date de naissance", "تاريخ الميلاد", "Birth Date", "Fecha de nacimiento", "Geburtsdatum", "Data di nascita"), value = "${profile?.birthDate} (${profile?.gender})")
                PassportItem(label = AppStrings.tr(currentLang, "Groupe Sanguin", "فصيلة الدم", "Blood Type", "Grupo Sanguíneo", "Blutgruppe", "Gruppo Sanguigno"), value = profile?.bloodType ?: "O+")
                PassportItem(label = AppStrings.tr(currentLang, "Allergies Connues", "الحساسية المعروفة", "Known Allergies", "Alergias Conocidas", "Bekannte Allergien", "Allergie Note"), value = profile?.allergies ?: "Pénicilline", isWarning = true)
                PassportItem(label = AppStrings.tr(currentLang, "Voie d'accès (Dialyse)", "الصلة الوعائية", "Vascular Access", "Vía de acceso", "Gefäßzugang", "Accesso Vascolare"), value = profile?.accessType ?: "FAV Gauche")
                PassportItem(label = AppStrings.tr(currentLang, "Poids Sec de Référence", "الوزن الجاف المرجعي", "Reference Dry Weight", "Peso Seco de Referencia", "Referenz-Trockengewicht", "Peso Secco di Riferimento"), value = "${profile?.dryWeightKg} kg")
                PassportItem(label = AppStrings.tr(currentLang, "N° Sécurité Sociale", "رقم الضمان الاجتماعي", "Social Security No.", "Nº Seguridad Social", "Sozialversicherungsnummer", "N° Sicurezza Sociale"), value = profile?.insuranceNumber ?: "1 65 04 75 108 234 56")
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
fun EmergencyCallButton(
    title: String,
    subtitle: String,
    phone: String,
    color: Color,
    modifier: Modifier = Modifier,
    context: android.content.Context
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = color.copy(alpha = 0.12f),
        modifier = modifier.clickable {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
            context.startActivity(intent)
        }
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(color, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Phone, contentDescription = null, tint = Color.White)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = color))
            Text(text = subtitle, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), maxLines = 1)
        }
    }
}

@Composable
fun PassportItem(label: String, value: String, isWarning: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Bold,
                color = if (isWarning) DangerRed else MaterialTheme.colorScheme.onSurface
            )
        )
    }
}

@Composable
fun AiAssistantScreen(
    viewModel: MainViewModel
) {
    val aiMessages by viewModel.aiMessages.collectAsState()
    val isLoading by viewModel.isAiLoading.collectAsState()
    val currentLang by viewModel.currentLanguage.collectAsState()
    var inputText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // AI Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(PrimaryOcean, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Psychology, contentDescription = null, tint = Color.White)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = AppStrings.tr(currentLang, "Dr. Néphro-IA", "د. الذكاء الاصطناعي للكلى", "Dr. Nephro-AI", "Dr. Nefro-IA", "Dr. Nephro-KI", "Dr. Nefro-IA"),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = PrimaryOcean)
                )
                Text(
                    text = AppStrings.tr(currentLang, "Assistant virtuel expert en néphrologie & dialyse", "مساعد افتراضي خبير في الكلى والدياليز", "Virtual expert assistant in nephrology & dialysis", "Asistente virtual experto en nefrología y diálisis", "Virtueller Assistent für Nephrologie & Dialyse", "Assistente virtuale esperto in nefrologia e dialisi"),
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Quick Suggestion Pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SuggestionPill(AppStrings.tr(currentLang, "Fatigue dialyse ?", "التعب بعد الدياليز؟", "Dialysis fatigue?", "¿Fatiga diálisis?", "Müdigkeit Dialyse?", "Fatica dialisi?"), modifier = Modifier.weight(1f)) {
                viewModel.sendAiQuestion(AppStrings.tr(currentLang, "Pourquoi suis-je si fatigué après la dialyse ?", "لماذا أشعر بتعب شديد بعد غسيل الكلى؟", "Why am I so tired after dialysis?", "¿Por qué estoy tan cansado tras la diálisis?", "Warum bin ich nach der Dialyse so müde?", "Perché sono così stanco dopo la dialisi?"))
            }
            SuggestionPill(AppStrings.tr(currentLang, "Potassium ?", "البوتاسيوم؟", "Potassium?", "¿Potasio?", "Kalium?", "Potassio?"), modifier = Modifier.weight(1f)) {
                viewModel.sendAiQuestion(AppStrings.tr(currentLang, "Quels aliments éviter pour le potassium ?", "ما هي الأطعمة التي يجب تجنبها بسبب البوتاسيوم؟", "Which foods to avoid for high potassium?", "¿Qué alimentos evitar por el potasio?", "Welche Lebensmittel bei Kalium meiden?", "Quali cibi evitare per il potassio?"))
            }
            SuggestionPill(AppStrings.tr(currentLang, "Fistule thrill ?", "اهتزاز الفستول؟", "Fistula thrill?", "¿Thrill fístula?", "Fistel-Schwirren?", "Thrill fistola?"), modifier = Modifier.weight(1f)) {
                viewModel.sendAiQuestion(AppStrings.tr(currentLang, "Que faire si je ne sens plus le thrill de ma fistule ?", "ماذا أفعل إذا لم أعد أشعر باهتزاز الفستول؟", "What to do if I no longer feel fistula thrill?", "¿Qué hacer si no siento el thrill de la fístula?", "Was tun wenn das Fistel-Schwirren fehlt?", "Cosa fare se non sento più il thrill della fistola?"))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Messages Stream
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(aiMessages) { msg ->
                val isUser = msg.sender == "user"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isUser) PrimaryOcean else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth(0.85f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = if (isUser) AppStrings.tr(currentLang, "Vous", "أنت", "You", "Usted", "Sie", "Tu") else AppStrings.tr(currentLang, "Dr. Néphro-IA", "د. الذكاء الاصطناعي للكلى", "Dr. Nephro-AI", "Dr. Nefro-IA", "Dr. Nephro-KI", "Dr. Nefro-IA"),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isUser) Color.White.copy(alpha = 0.8f) else PrimaryOcean
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                    }
                }
            }

            if (isLoading) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(AppStrings.tr(currentLang, "Dr. Néphro-IA réfléchit...", "دكتور يفكر...", "Dr. Nephro-AI thinking...", "Dr. Nefro-IA pensando...", "Dr. Nephro-KI denkt nach...", "Dr. Nefro-IA sta pensando..."), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text(AppStrings.tr(currentLang, "Posez votre question...", "اطرح سؤالك هنا...", "Ask your question...", "Haz tu pregunta...", "Stellen Sie Ihre Frage...", "Fai la tua domanda...")) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (inputText.isNotBlank()) {
                        viewModel.sendAiQuestion(inputText)
                        inputText = ""
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .background(PrimaryOcean, CircleShape)
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = AppStrings.tr(currentLang, "Envoyer", "إرسال", "Send", "Enviar", "Senden", "Invia"), tint = Color.White)
            }
        }
    }
}

@Composable
fun SuggestionPill(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SecondaryWater.copy(alpha = 0.12f),
        modifier = modifier.clickable { onClick() }
    ) {
        Box(modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp), contentAlignment = Alignment.Center) {
            Text(text = text, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp), maxLines = 1)
        }
    }
}

@Composable
fun EducationScreen(viewModel: MainViewModel) {
    val currentLang by viewModel.currentLanguage.collectAsState()
    val topics = listOf(
        Pair(
            AppStrings.tr(currentLang, "🩺 Protection de la Fistule Artério-Veineuse", "🩺 حماية الناصور الشرياني الوريدي", "🩺 Arteriovenous Fistula Care", "🩺 Cuidado de la Fístula Arteriovenosa", "🩺 Schutz der Arteriovenösen Fistel", "🩺 Protezione della Fistola Arterovenosa"),
            AppStrings.tr(currentLang, "La fistule est votre accès vasculaire vital. Apprenez à palper le thrill matin et soir, à repérer les signes d'infection (rougeur, chaleur) et évitez toute prise de tension sur ce bras.", "الفستول هي وصلتك الوعائية الحيوية. تعلم فحص الإهتزاز صباحاً ومساءً، ومعرفة علامات الالتهاب وتجنب قياس الضغط في هذا الذراع.", "The fistula is your vital vascular access. Learn to check the thrill twice daily, spot signs of infection, and NEVER take BP on this arm.", "La fístula es su acceso vascular vital. Aprenda a palpar el thrill mañana y noche, detecte signos de infección y evite medir la presión en este brazo.", "Die Fistel ist Ihr lebenswichtiger Gefäßzugang. Ertasten Sie das Schwirren 2x täglich und vermeiden Sie Blutdruckmessen an diesem Arm.", "La fistola è il tuo accesso vascolare vitale. Impara a palpare il thrill mattina e sera e evita di misurare la pressione su questo braccio.")
        ),
        Pair(
            AppStrings.tr(currentLang, "🍉 Nutrition & Contrôle du Potassium", "🍉 التغذية والتحكم في البوتاسيوم", "🍉 Nutrition & Potassium Control", "🍉 Nutrición y Control de Potasio", "🍉 Ernährung & Kaliumkontrolle", "🍉 Nutrizione e Controllo del Potassio"),
            AppStrings.tr(currentLang, "Un excès de potassium (K+ > 5.5 mmol/L) peut provoquer des troubles du rythme cardiaque. Évitez les bananes, melons, chocolats et faites cuire les pommes de terre à l'eau.", "ارتفاع البوتاسيوم قد يسبب اضطرابات في ضربات القلب. تجنب الموز والبطيخ والشوكولاتة وقم بغلي البطاطس في الماء.", "High potassium (K+ > 5.5 mmol/L) can cause heart rhythm disorders. Avoid bananas, melons, chocolates, and boil potatoes in water.", "El exceso de potasio (K+ > 5.5 mmol/L) puede causar arritmias. Evite plátanos, melones, chocolates y hierva las patatas.", "Hohes Kalium kann Herzrhythmusstörungen verursachen. Vermeiden Sie Bananen, Melonen, Schokolade und kochen Sie Kartoffeln im Wasser.", "L'eccesso di potassio può causare aritmie cardiache. Evita banane, meloni, cioccolato e bolli le patate in acqua.")
        ),
        Pair(
            AppStrings.tr(currentLang, "💧 Maîtrise de la Restriction Hydrique", "💧 التحكم في السوائل", "💧 Fluid Restriction Mastery", "💧 Control de la Restricción Hídrica", "💧 Flüssigkeitsbeschränkung", "💧 Controllo Restrizione Idrica"),
            AppStrings.tr(currentLang, "Limitez vos boissons à 500-750 ml/jour selon les conseils de votre néphrologue. Utilisez des glaçons au citron pour apaiser la soif sans charger votre organisme en eau.", "حدد السوائل بـ 500-750 مل/يوم حسب استشارة الطبيب. استخدم مكعبات ثلج مع الليمون لتهدئة العطش.", "Limit drinks to 500-750 ml/day as advised by your doctor. Use lemon ice cubes to ease thirst without overloading fluid.", "Limite sus líquidos a 500-750 ml/día según su médico. Use cubitos de hielo con limón para calmar la sed sin sobrecargar agua.", "Beschränken Sie die Flüssigkeit auf 500-750 ml/Tag. Nutzen Sie Zitroneneiswürfel gegen den Durst.", "Limita i liquidi a 500-750 ml/giorno secondo il nefrologo. Usa cubetti di ghiaccio al limone per la sete.")
        ),
        Pair(
            AppStrings.tr(currentLang, "✈️ Voyages & Dialyse Hors Centre", "✈️ السفر والغسيل خارج المركز", "✈️ Travel & Holiday Dialysis", "✈️ Viajes y Diálisis en Vacaciones", "✈️ Reisen & Dialyse unterwegs", "✈️ Viaggi e Dialisi in Vacanza"),
            AppStrings.tr(currentLang, "Vous pouvez voyager ! Contactez votre assistant social 2 mois avant le départ pour réserver un centre de dialyse d'accueil sur votre lieu de vacances.", "يمكنك السفر! تواصل مع المساعد الاجتماعي قبل شهرين لحجز مركز غسيل في مكان عطلتك.", "You can travel! Contact social worker 2 months in advance to book a guest dialysis center at your holiday destination.", "¡Puede viajar! Contacte a su asistente social 2 meses antes para reservar un centro de diálisis de acogida.", "Sie können reisen! Kontaktieren Sie 2 Monate vorher den Sozialdienst für ein Gastdialysezentrum.", "Puoi viaggiare! Contatta l'assistente sociale 2 mesi prima per prenotare un centro dialisi vacanze.")
        ),
        Pair(
            AppStrings.tr(currentLang, "💉 Vaccination & Prévention Infections", "💉 التلقيح والوقاية من العدوى", "💉 Vaccination & Infection Control", "💉 Vacunación y Prevención de Infecciones", "💉 Impfung & Infektionsschutz", "💉 Vaccinazione e Prevenzione Infezioni"),
            AppStrings.tr(currentLang, "Les patients en hémodialyse doivent être vaccinés contre la Grippe, le Pneumocoque et l'Hépatite B. Protégez votre santé.", "يجب على مرضى غسيل الكلى التطعيم ضد الأنفلونزا والمكورات الرئوية والتهاب الكبد ب. احمِ صحتك.", "Hemodialysis patients must be vaccinated against Flu, Pneumococcus, and Hepatitis B. Protect your health.", "Los pacientes en hemodiálisis deben vacunarse contra Gripe, Neumococo y Hepatitis B. Proteja su salud.", "Hämodialyse-Patienten sollten gegen Grippe, Pneumokokken und Hepatitis B geimpft sein.", "I pazienti in emodialisi devono vaccinarsi contro Influenza, Pneumococco ed Epatite B.")
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = AppStrings.tr(currentLang, "Éducation Thérapeutique du Patient", "التثقيف الصحي للمريض", "Patient Therapeutic Education", "Educación Terapéutica del Paciente", "Patientenschulung & Aufklärung", "Educazione Terapeutica del Paziente"),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = PrimaryOcean
                )
            )
        }

        items(topics) { topic ->
            var expanded by remember { mutableStateOf(false) }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = topic.first, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1f))
                        Icon(if (expanded) Icons.Default.ExpandMore else Icons.Default.ChevronRight, contentDescription = null)
                    }

                    if (expanded) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = topic.second, style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(viewModel: MainViewModel) {
    val profile by viewModel.profile.collectAsState()
    val currentLang by viewModel.currentLanguage.collectAsState()
    val prof = profile ?: PatientProfileEntity()

    var lastName by remember { mutableStateOf(prof.lastName) }
    var firstName by remember { mutableStateOf(prof.firstName) }
    var dryWeight by remember { mutableStateOf(prof.dryWeightKg.toString()) }
    var fluidTarget by remember { mutableStateOf(prof.targetDailyFluidMl.toString()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = AppStrings.tr(currentLang, "Mon Profil & Informations Médicales", "ملفي الشخصي والمعلومات الطبية", "My Profile & Medical Information", "Mi Perfil e Información Médica", "Mein Profil & Medizinische Daten", "Il Mio Profilo e Info Mediche"),
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = PrimaryOcean
            )
        )

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it },
                    label = { Text(AppStrings.tr(currentLang, "Prénom", "الاسم الأول", "First Name", "Nombre", "Vorname", "Nome")) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = lastName,
                    onValueChange = { lastName = it },
                    label = { Text(AppStrings.tr(currentLang, "Nom", "اللقب", "Last Name", "Apellido", "Nachname", "Cognome")) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = dryWeight,
                    onValueChange = { dryWeight = it },
                    label = { Text(AppStrings.tr(currentLang, "Poids Sec de Référence (kg)", "الوزن الجاف المرجعي (كغ)", "Reference Dry Weight (kg)", "Peso Seco de Referencia (kg)", "Referenz-Trockengewicht (kg)", "Peso Secco di Riferimento (kg)")) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = fluidTarget,
                    onValueChange = { fluidTarget = it },
                    label = { Text(AppStrings.tr(currentLang, "Objectif Hydrique Quotidien (ml)", "الهدف اليومي للسوائل (مل)", "Daily Fluid Target (ml)", "Objetivo Hídrico Diario (ml)", "Tägliches Flüssigkeitsziel (ml)", "Obiettivo Idrico Giornaliero (ml)")) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        val dw = dryWeight.toDoubleOrNull() ?: 68.5
                        val ft = fluidTarget.toIntOrNull() ?: 750
                        viewModel.saveProfile(
                            prof.copy(
                                firstName = firstName,
                                lastName = lastName,
                                dryWeightKg = dw,
                                targetDailyFluidMl = ft
                            )
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOcean),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(AppStrings.tr(currentLang, "Enregistrer les modifications", "حفظ التغييرات", "Save Changes", "Guardar cambios", "Änderungen speichern", "Salva modifiche"), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(viewModel: MainViewModel) {
    val currentLang by viewModel.currentLanguage.collectAsState()
    val isDark by viewModel.isDarkTheme.collectAsState()
    val fontScale by viewModel.fontScaleMultiplier.collectAsState()

    val profile by viewModel.profile.collectAsState()
    val sessions by viewModel.sessions.collectAsState()
    val dailyLogs by viewModel.dailyLogs.collectAsState()
    val labs by viewModel.labResults.collectAsState()
    val medications by viewModel.medications.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = AppStrings.tr(currentLang, "Paramètres & Export Médical", "الإعدادات وتصدير التقارير", "Settings & Medical Export", "Ajustes y Exportación Médica", "Einstellungen & Medizinischer Export", "Impostazioni & Esportazione Medica"),
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = PrimaryOcean
            )
        )

        // Preferences Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(AppStrings.tr(currentLang, "Langue de l'application", "لغة التطبيق", "App Language", "Idioma de la aplicación", "App-Sprache", "Lingua dell'applicazione"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.setLanguage("fr") },
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = if (currentLang == "fr") PrimaryOcean.copy(alpha = 0.15f) else Color.Transparent),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp),
                        modifier = Modifier.weight(1f)
                    ) { Text("Français", fontSize = 11.sp) }

                    OutlinedButton(
                        onClick = { viewModel.setLanguage("ar") },
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = if (currentLang == "ar") PrimaryOcean.copy(alpha = 0.15f) else Color.Transparent),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp),
                        modifier = Modifier.weight(1f)
                    ) { Text("العربية", fontSize = 11.sp) }

                    OutlinedButton(
                        onClick = { viewModel.setLanguage("en") },
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = if (currentLang == "en") PrimaryOcean.copy(alpha = 0.15f) else Color.Transparent),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp),
                        modifier = Modifier.weight(1f)
                    ) { Text("English", fontSize = 11.sp) }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.setLanguage("es") },
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = if (currentLang == "es") PrimaryOcean.copy(alpha = 0.15f) else Color.Transparent),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp),
                        modifier = Modifier.weight(1f)
                    ) { Text("Español", fontSize = 11.sp) }

                    OutlinedButton(
                        onClick = { viewModel.setLanguage("de") },
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = if (currentLang == "de") PrimaryOcean.copy(alpha = 0.15f) else Color.Transparent),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp),
                        modifier = Modifier.weight(1f)
                    ) { Text("Deutsch", fontSize = 11.sp) }

                    OutlinedButton(
                        onClick = { viewModel.setLanguage("it") },
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = if (currentLang == "it") PrimaryOcean.copy(alpha = 0.15f) else Color.Transparent),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp),
                        modifier = Modifier.weight(1f)
                    ) { Text("Italiano", fontSize = 11.sp) }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(AppStrings.tr(currentLang, "Mode Sombre / Nuit", "الوضع الليلي / الداكن", "Dark / Night Mode", "Modo Oscuro / Noche", "Dunkelmodus / Nacht", "Modalità Scura / Notte"), style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isDark, onCheckedChange = { viewModel.toggleDarkTheme(it) })
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("${AppStrings.tr(currentLang, "Taille du texte (Adapté seniors)", "حجم الخط (مناسب لكبار السن)", "Text Size (Senior Friendly)", "Tamaño de texto (Seniors)", "Textgröße (Seniorenfreundlich)", "Dimensione Testo (Seniors)")}: ${(fontScale * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = fontScale,
                    onValueChange = { viewModel.setFontScale(it) },
                    valueRange = 1.0f..1.4f,
                    steps = 3
                )
            }
        }

        // Export Report Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(AppStrings.tr(currentLang, "Exportation du Rapport de Santé", "تصدير التقرير الطبي", "Health Report Export", "Exportación del Informe de Salud", "Gesundheitsbericht-Export", "Esportazione Report Salute"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = AppStrings.tr(currentLang, "Générez un bilan complet des séances, constantes et analyses pour votre néphrologue.", "أنشئ تقريراً كاملاً للجلسات والقياسات والتحاليل لطبيب الكلى.", "Generate a complete summary of sessions, vitals, and lab tests for your doctor.", "Genere un informe completo de sesiones, constantes y análisis para su nefrólogo.", "Erstellen Sie einen vollständigen Bericht für Ihren Nephrologen.", "Genera un report completo di sessioni, costanti e analisi per il tuo nefrologo."),
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        val report = ExportReportHelper.generateTextSummary(profile, sessions, dailyLogs, labs, medications, currentLang)
                        ExportReportHelper.shareViaWhatsApp(context, report, profile?.physicianPhone)
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        AppStrings.tr(
                            currentLang,
                            "💬 Envoyer au Médecin sur WhatsApp",
                            "💬 إرسال التقرير للطبيب عبر واتساب",
                            "💬 Send to Doctor via WhatsApp",
                            "💬 Enviar al Médico por WhatsApp",
                            "💬 An Arzt per WhatsApp senden",
                            "💬 Invia al Medico su WhatsApp"
                        ),
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = {
                        val report = ExportReportHelper.generateTextSummary(profile, sessions, dailyLogs, labs, medications, currentLang)
                        ExportReportHelper.shareReport(context, report)
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(AppStrings.tr(currentLang, "Autres options de partage / PDF", "خيارات مشاركة أخرى / PDF", "Other Share Options / PDF", "Otras opciones de compartir / PDF", "Weitere Freigabeoptionen / PDF", "Altre opzioni di condivisione / PDF"), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
