package com.example.util

object AppStrings {
    fun tr(lang: String, fr: String, ar: String, en: String, es: String = fr, de: String = en, it: String = en): String {
        return when (lang) {
            "ar" -> ar
            "en" -> en
            "es" -> es
            "de" -> de
            "it" -> it
            else -> fr
        }
    }

    fun getLanguageName(lang: String): String = when (lang) {
        "ar" -> "العربية"
        "en" -> "English"
        "es" -> "Español"
        "de" -> "Deutsch"
        "it" -> "Italiano"
        else -> "Français"
    }

    fun dailyNutrientSummary(lang: String): String = when (lang) {
        "ar" -> "📊 الملخص الغذائي اليومي"
        "en" -> "📊 Daily Nutrient Summary"
        else -> "📊 Bilan Nutritionnel du Jour"
    }

    fun circularGaugeSubtitle(lang: String): String = when (lang) {
        "ar" -> "مؤشرات دائرية لمتابعة الحدود اليومية القصوى"
        "en" -> "Circular gauges tracking maximum daily limits"
        else -> "Jauges circulaires de suivi des limites maximales"
    }

    fun hemodialysisTag(lang: String): String = when (lang) {
        "ar" -> "غسيل الكلى"
        "en" -> "Hemodialysis"
        else -> "Hémodialyse"
    }

    fun potassium(lang: String): String = when (lang) {
        "ar" -> "البوتاسيوم K+"
        "en" -> "Potassium K+"
        else -> "Potassium K+"
    }

    fun phosphorus(lang: String): String = when (lang) {
        "ar" -> "الفوسفور P"
        "en" -> "Phosphorus P"
        else -> "Phosphore P"
    }

    fun sodium(lang: String): String = when (lang) {
        "ar" -> "الصوديوم (الملح)"
        "en" -> "Sodium Na"
        else -> "Sodium Na"
    }

    fun exceeded(lang: String): String = when (lang) {
        "ar" -> "تم التجاوز!"
        "en" -> "EXCEEDED!"
        else -> "DÉPASSÉ!"
    }

    fun appLanguage(lang: String): String = when (lang) {
        "ar" -> "لغة التطبيق"
        "en" -> "App Language"
        else -> "Langue de l'application"
    }

    fun aiAssistantTitle(lang: String): String = when (lang) {
        "ar" -> "د. نيفرو-ذكاء اصطناعي"
        "en" -> "Dr. Nephro-AI"
        else -> "Dr. Néphro-IA"
    }

    fun hydrationTitle(lang: String): String = when (lang) {
        "ar" -> "💧 تسجيل ومتابعة استهلاك السوائل اليومي"
        "en" -> "💧 Daily Water & Fluid Intake Logger"
        else -> "💧 Journal d'Hydratation & Suivi des Liquides"
    }

    fun hydrationSubtitle(lang: String): String = when (lang) {
        "ar" -> "الحد اليومي والقيود الهيدروليكية لمرضى غسيل الكلى"
        "en" -> "Daily fluid allowance & goal tracking for hemodialysis patients"
        else -> "Objectifs et restriction hydrique quotidienne pour dialysés"
    }

    fun dailyGoal(lang: String): String = when (lang) {
        "ar" -> "الهدف اليومي"
        "en" -> "Daily Goal"
        else -> "Objectif Quotidien"
    }

    fun remainingAllowance(lang: String): String = when (lang) {
        "ar" -> "المتبقي المسموح به"
        "en" -> "Remaining Allowance"
        else -> "Reste Autorisé"
    }

    fun totalConsumed(lang: String): String = when (lang) {
        "ar" -> "إجمالي المستهلك"
        "en" -> "Total Consumed"
        else -> "Total Consommé"
    }

    fun quickAddDrink(lang: String): String = when (lang) {
        "ar" -> "⚡ إضافة rápida للسوائل"
        "en" -> "⚡ Quick Add Beverage"
        else -> "⚡ Ajout Rapide de Boisson"
    }

    fun customLog(lang: String): String = when (lang) {
        "ar" -> "➕ تسجيل سائل مخصص"
        "en" -> "➕ Custom Fluid Log"
        else -> "➕ Saisie Personnalisée de Boisson"
    }

    fun todayLogs(lang: String): String = when (lang) {
        "ar" -> "📜 سجل المشروبات اليومية"
        "en" -> "📜 Today's Drink History"
        else -> "📜 Saisie des Boissons du Jour"
    }

    fun fluidBreakdown(lang: String): String = when (lang) {
        "ar" -> "📊 توزيع أنواع السوائل"
        "en" -> "📊 Fluid Type Breakdown"
        else -> "📊 Répartition par Type de Liquide"
    }

    fun editGoal(lang: String): String = when (lang) {
        "ar" -> "تعديل الهدف"
        "en" -> "Edit Goal"
        else -> "Modifier l'objectif"
    }

    fun thirstControlTips(lang: String): String = when (lang) {
        "ar" -> "💡 نصائح للسيطرة على العطش الشديد"
        "en" -> "💡 Thirst Control Tips for Hemodialysis"
        else -> "💡 Astuces Anti-Soif pour la Dialyse"
    }

    fun idwgWeightGainImpact(lang: String, gainKg: Double): String = when (lang) {
        "ar" -> "تقدير زيادة الوزن بين الجلسات: +%.2f كجم".format(gainKg)
        "en" -> "Estimated interdialytic weight gain: +%.2f kg".format(gainKg)
        "es" -> "Ganancia de peso interdialítica estimada: +%.2f kg".format(gainKg)
        else -> "Prise de poids interdialytique estimée : +%.2f kg".format(gainKg)
    }

    // Dashboard translations
    fun nextSession(lang: String): String = tr(lang, "PROCHAINE SÉANCE", "الجلسة القادمة", "NEXT SESSION", "PRÓXIMA SESIÓN", "NÄCHSTE SITZUNG", "PROSSIMA SESSIONE")
    fun tomorrowTime(lang: String): String = tr(lang, "Demain, 08:30", "غداً، 08:30", "Tomorrow, 08:30", "Mañana, 08:30", "Morgen, 08:30", "Domani, 08:30")
    fun timeRemaining(lang: String): String = tr(lang, "Temps restant", "الوقت المتبقي", "Time Remaining", "Tiempo restante", "Verbleibende Zeit", "Tempo rimasto")
    fun details(lang: String): String = tr(lang, "Détails", "التفاصيل", "Details", "Detalles", "Details", "Dettagli")
    fun notificationsAlerts(lang: String): String = tr(lang, "Notifications Médicales & Alertes", "الإشعارات الطبية والتنبيهات", "Medical Alerts & Notifications", "Notificaciones y Alertas Médicas", "Medizinische Warnungen", "Notifiche e Avvisi Medici")
    fun weight(lang: String): String = tr(lang, "Poids", "الوزن", "Weight", "Peso", "Gewicht", "Peso")
    fun target(lang: String): String = tr(lang, "Cible", "الهدف", "Target", "Objetivo", "Ziel", "Obiettivo")
    fun fluids(lang: String): String = tr(lang, "Liquides", "السوائل", "Fluids", "Líquidos", "Flüssigkeiten", "Liquidi")
    fun limit(lang: String): String = tr(lang, "Limite", "الحد اليومي", "Limit", "Límite", "Limit", "Limite")
    fun bloodPressure(lang: String): String = tr(lang, "Tension Artérielle", "ضغط الدم", "Blood Pressure", "Presión Arterial", "Blutdruck", "Pressione Arteriosa")
    fun pulse(lang: String): String = tr(lang, "Pouls", "النبض", "Pulse", "Pulso", "Puls", "Pulsazioni")
    fun medications(lang: String): String = tr(lang, "Médicaments", "الأدوية", "Medications", "Medicamentos", "Medikamente", "Farmaci")
    fun taken(lang: String): String = tr(lang, "pris", "تم تناولها", "taken", "tomados", "genommen", "presi")
    fun dailyReminders(lang: String): String = tr(lang, "Rappels quotidiens", "تذكيرات يومية", "Daily reminders", "Recordatorios diarios", "Tägliche Erinnerungen", "Promemoria giornalieri")
    fun dailyTasks(lang: String): String = tr(lang, "Tâches du Jour", "مهام اليوم", "Today's Tasks", "Tareas del Día", "Tagesaufgaben", "Compiti del Giorno")
    fun pendingCount(lang: String): String = tr(lang, "2 EN ATTENTE", "2 في الانتظار", "2 PENDING", "2 PENDIENTES", "2 AUSSTEHEND", "2 IN ATTESA")
    fun morningMeds(lang: String): String = tr(lang, "Médicaments (Matin)", "أدوية (الصباح)", "Medications (Morning)", "Medicamentos (Mañana)", "Medikamente (Morgen)", "Farmaci (Mattina)")
    fun validatedAt(lang: String): String = tr(lang, "Validé à 08:15", "تم التأكيد الساعة 08:15", "Validated at 08:15", "Validado a las 08:15", "Bestätigt um 08:15", "Confermato alle 08:15")
    fun done(lang: String): String = tr(lang, "Fait", "تم", "Done", "Hecho", "Erledigt", "Fatto")
    fun checkFistula(lang: String): String = tr(lang, "Vérifier la Fistule (Thrill)", "فحص النواسير (Thrill)", "Check Fistula (Thrill)", "Comprobar Fístula (Thrill)", "Fistel prüfen (Thrill)", "Controlla Fistola (Thrill)")
    fun doNow(lang: String): String = tr(lang, "À faire maintenant", "يجب القيام به الآن", "Due now", "Hacer ahora", "Jetzt fällig", "Da fare ora")
    fun open(lang: String): String = tr(lang, "Ouvrir", "فتح", "Open", "Abrir", "Öffnen", "Apri")
    fun quickAccess(lang: String): String = tr(lang, "Accès Rapide aux Fonctions", "وصول سريع للخدمات", "Quick Feature Access", "Acceso Rápido a Funciones", "Schnellzugriff", "Accesso Rapido")
    fun aiGreeting(lang: String, name: String): String = tr(
        lang,
        "\"Votre tension est stable aujourd'hui, continuez ainsi $name.\"",
        "\"ضغط دمك مستقر اليوم، واصل على هذا النحو يا $name.\"",
        "\"Your blood pressure is stable today, keep it up $name.\"",
        "\"Tu presión arterial está estable hoy, sigue así $name.\""
    )
}
