package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpCenter
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val titleFr: String, val titleEn: String, val titleAr: String, val titleEs: String, val titleDe: String, val titleIt: String, val icon: ImageVector) {
    object Dashboard : Screen("dashboard", "Accueil", "Home", "الرئيسية", "Inicio", "Startseite", "Home", Icons.Default.Dashboard)
    object Profile : Screen("profile", "Mon Profil", "My Profile", "ملفي الشخصي", "Mi Perfil", "Mein Profil", "Profilo", Icons.Default.Person)
    object Sessions : Screen("sessions", "Mes Séances", "My Sessions", "حصص غسيل الكلى", "Mis Sesiones", "Sitzungen", "Sessioni", Icons.Default.LocalHospital)
    object Weight : Screen("weight", "Mon Poids", "My Weight", "وزني", "Mi Peso", "Gewicht", "Peso", Icons.Default.MonitorWeight)
    object BP : Screen("bp", "Ma Tension", "Blood Pressure", "ضغط الدم", "Presión Arterial", "Blutdruck", "Pressione", Icons.Default.Favorite)
    object Medications : Screen("medications", "Mes Médicaments", "Medications", "أدويتي", "Mis Medicamentos", "Medikamente", "Farmaci", Icons.Default.Medication)
    object Labs : Screen("labs", "Mes Analyses", "Lab Results", "تحاليلي الطبية", "Mis Analíticas", "Laborwerte", "Esami", Icons.Default.Analytics)
    object Fistula : Screen("fistula", "Accès Vasculaire", "Vascular Access", "الوصول الوعائي", "Acceso Vascular", "Gefäßzugang", "Accesso", Icons.Default.Healing)
    object Nutrition : Screen("nutrition", "Mon Alimentation", "Nutrition", "تغذيتي", "Nutrición", "Ernährung", "Nutrizione", Icons.Default.Restaurant)
    object Hydration : Screen("hydration", "Mes Liquides", "Hydration", "السوائل", "Hidratación", "Flüssigkeit", "Idratazione", Icons.Default.WaterDrop)
    object Calendar : Screen("calendar", "Calendrier", "Calendar", "الروزنامة", "Calendario", "Kalender", "Calendario", Icons.Default.CalendarMonth)
    object Documents : Screen("documents", "Documents", "Documents", "وثائقي الطبية", "Documentos", "Dokumente", "Documenti", Icons.Default.Description)
    object History : Screen("history", "Historique", "History", "السجل الطبي", "Historial", "Verlauf", "Cronologia", Icons.Default.History)
    object Messages : Screen("messages", "Messages", "Messages", "الرسائل", "Mensajes", "Nachrichten", "Messaggi", Icons.Default.Message)
    object Education : Screen("education", "Éducation", "Education", "التثقيف الصحي", "Educación", "Schulung", "Educazione", Icons.AutoMirrored.Filled.HelpCenter)
    object Emergency : Screen("emergency", "Mode Urgence", "Emergency", "طوارئ", "Modo Emergencia", "Notfall", "Emergenza", Icons.Default.Warning)
    object AiAssistant : Screen("ai_assistant", "Assistant IA", "AI Assistant", "المساعد الذكي", "Asistente IA", "KI-Assistent", "Assistente IA", Icons.Default.Psychology)
    object Settings : Screen("settings", "Paramètres", "Settings", "الإعدادات", "Ajustes", "Einstellungen", "Impostazioni", Icons.Default.Settings)
    object Auth : Screen("auth", "Connexion", "Login", "تسجيل الدخول", "Iniciar Sesión", "Anmelden", "Accedi", Icons.Default.Lock)

    fun getTitle(lang: String): String {
        return when (lang) {
            "ar" -> titleAr
            "en" -> titleEn
            "es" -> titleEs
            "de" -> titleDe
            "it" -> titleIt
            else -> titleFr
        }
    }
}

val drawerScreens = listOf(
    Screen.Dashboard,
    Screen.Sessions,
    Screen.Weight,
    Screen.BP,
    Screen.Fistula,
    Screen.Medications,
    Screen.Labs,
    Screen.Hydration,
    Screen.Nutrition,
    Screen.Calendar,
    Screen.Education,
    Screen.Documents,
    Screen.History,
    Screen.Messages,
    Screen.Emergency,
    Screen.AiAssistant,
    Screen.Profile,
    Screen.Settings
)
