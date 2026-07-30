package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.domain.AlertEngine
import com.example.data.domain.DialysisRecipeSuggestion
import com.example.data.domain.FoodAiAnalysisResult
import com.example.data.domain.GeminiAiService
import com.example.data.domain.MedicalAlert
import com.example.data.local.AppDatabase
import com.example.data.local.AppointmentEntity
import com.example.data.local.DailyLogEntity
import com.example.data.local.DialyseRepository
import com.example.data.local.DialysisSessionEntity
import com.example.data.local.DocumentEntity
import com.example.data.local.FistulaLogEntity
import com.example.data.local.LabResultEntity
import com.example.data.local.MealItemEntity
import com.example.data.local.MedicationEntity
import com.example.data.local.PatientProfileEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AiMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: String, // "user" or "ai"
    val text: String,
    val timestamp: String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: DialyseRepository

    init {
        val dao = AppDatabase.getDatabase(application).dialyseDao()
        repository = DialyseRepository(dao)
        viewModelScope.launch {
            repository.prepopulateIfEmpty()
        }
    }

    // App Preferences
    private val _currentLanguage = MutableStateFlow("fr")
    val currentLanguage: StateFlow<String> = _currentLanguage.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(true)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _fontScaleMultiplier = MutableStateFlow(1.0f)
    val fontScaleMultiplier: StateFlow<Float> = _fontScaleMultiplier.asStateFlow()

    private val _isAuthenticated = MutableStateFlow(true)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    private val _isSecurityLocked = MutableStateFlow(false)
    val isSecurityLocked: StateFlow<Boolean> = _isSecurityLocked.asStateFlow()

    // Gemini Food AI Analysis State
    private val _foodAiResult = MutableStateFlow<FoodAiAnalysisResult?>(null)
    val foodAiResult: StateFlow<FoodAiAnalysisResult?> = _foodAiResult.asStateFlow()

    private val _isAnalyzingFood = MutableStateFlow(false)
    val isAnalyzingFood: StateFlow<Boolean> = _isAnalyzingFood.asStateFlow()

    // Gemini Dialysis Recipe Suggestions State
    private val _recipeSuggestions = MutableStateFlow<List<DialysisRecipeSuggestion>>(emptyList())
    val recipeSuggestions: StateFlow<List<DialysisRecipeSuggestion>> = _recipeSuggestions.asStateFlow()

    private val _isGeneratingRecipes = MutableStateFlow(false)
    val isGeneratingRecipes: StateFlow<Boolean> = _isGeneratingRecipes.asStateFlow()

    // Room Flows
    val profile: StateFlow<PatientProfileEntity?> = repository.patientProfile.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), null
    )
    val sessions: StateFlow<List<DialysisSessionEntity>> = repository.allSessions.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val dailyLogs: StateFlow<List<DailyLogEntity>> = repository.allDailyLogs.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val fistulaLogs: StateFlow<List<FistulaLogEntity>> = repository.allFistulaLogs.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val medications: StateFlow<List<MedicationEntity>> = repository.allMedications.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val labResults: StateFlow<List<LabResultEntity>> = repository.allLabResults.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val appointments: StateFlow<List<AppointmentEntity>> = repository.allAppointments.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val documents: StateFlow<List<DocumentEntity>> = repository.allDocuments.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val meals: StateFlow<List<MealItemEntity>> = repository.allMeals.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    // Reactive Medical Alerts
    val medicalAlerts: StateFlow<List<MedicalAlert>> = combine(
        profile,
        sessions,
        dailyLogs,
        fistulaLogs,
        labResults
    ) { flows: Array<Any?> ->
        val prof = flows[0] as? PatientProfileEntity
        @Suppress("UNCHECKED_CAST")
        val sessList = (flows[1] as? List<DialysisSessionEntity>) ?: emptyList()
        @Suppress("UNCHECKED_CAST")
        val dailyList = (flows[2] as? List<DailyLogEntity>) ?: emptyList()
        @Suppress("UNCHECKED_CAST")
        val fistList = (flows[3] as? List<FistulaLogEntity>) ?: emptyList()
        @Suppress("UNCHECKED_CAST")
        val labList = (flows[4] as? List<LabResultEntity>) ?: emptyList()

        val latestSess = sessList.firstOrNull()
        val latestDaily = dailyList.firstOrNull()
        val latestFistula = fistList.firstOrNull()
        val latestLab = labList.firstOrNull()
        val todayFluid = latestDaily?.fluidsDrunkMl ?: 550

        AlertEngine.generateAlerts(
            profile = prof,
            latestSession = latestSess,
            latestDailyLog = latestDaily,
            latestFistula = latestFistula,
            latestLab = latestLab,
            todayFluidMl = todayFluid
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // AI Chat State
    private val _aiMessages = MutableStateFlow(
        listOf(
            AiMessage(
                sender = "ai",
                text = "Bonjour Mohamed ! Je suis le Dr. Néphro-IA, votre assistant spécialisé en hémodialyse. Comment puis-je vous aider aujourd'hui ? Vous pouvez me poser des questions sur votre poids sec, votre alimentation ou votre fistule."
            )
        )
    )
    val aiMessages: StateFlow<List<AiMessage>> = _aiMessages.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    // Actions
    fun setLanguage(lang: String) {
        _currentLanguage.value = lang
    }

    fun toggleDarkTheme(isDark: Boolean) {
        _isDarkTheme.value = isDark
    }

    fun setFontScale(scale: Float) {
        _fontScaleMultiplier.value = scale
    }

    fun setSecurityLock(locked: Boolean) {
        _isSecurityLocked.value = locked
    }

    fun setAuthenticated(auth: Boolean) {
        _isAuthenticated.value = auth
    }

    fun saveProfile(profile: PatientProfileEntity) {
        viewModelScope.launch {
            repository.saveProfile(profile)
        }
    }

    fun addSession(session: DialysisSessionEntity) {
        viewModelScope.launch {
            repository.addSession(session)
        }
    }

    fun addDailyLog(log: DailyLogEntity) {
        viewModelScope.launch {
            repository.addDailyLog(log)
        }
    }

    fun addFistulaLog(log: FistulaLogEntity) {
        viewModelScope.launch {
            repository.addFistulaLog(log)
        }
    }

    fun addMedication(med: MedicationEntity) {
        viewModelScope.launch {
            repository.addMedication(med)
        }
    }

    fun toggleMedicationTaken(med: MedicationEntity) {
        viewModelScope.launch {
            repository.updateMedication(med.copy(isTakenToday = !med.isTakenToday))
        }
    }

    fun deleteMedication(id: Long) {
        viewModelScope.launch {
            repository.deleteMedication(id)
        }
    }

    fun addLabResult(lab: LabResultEntity) {
        viewModelScope.launch {
            repository.addLabResult(lab)
        }
    }

    fun addMeal(meal: MealItemEntity) {
        viewModelScope.launch {
            repository.addMeal(meal)
        }
    }

    fun deleteMeal(id: Long) {
        viewModelScope.launch {
            repository.deleteMeal(id)
        }
    }

    fun addAppointment(app: AppointmentEntity) {
        viewModelScope.launch {
            repository.addAppointment(app)
        }
    }

    fun addDocument(doc: DocumentEntity) {
        viewModelScope.launch {
            repository.addDocument(doc)
        }
    }

    fun sendAiQuestion(questionText: String) {
        if (questionText.isBlank()) return
        val userMsg = AiMessage(sender = "user", text = questionText)
        _aiMessages.value = _aiMessages.value + userMsg
        _isAiLoading.value = true

        viewModelScope.launch {
            val response = GeminiAiService.askAssistant(questionText, _currentLanguage.value)
            val aiMsg = AiMessage(sender = "ai", text = response)
            _aiMessages.value = _aiMessages.value + aiMsg
            _isAiLoading.value = false
        }
    }

    fun analyzeFoodItemWithGemini(foodName: String, portionGrams: Int) {
        if (foodName.isBlank()) return
        _isAnalyzingFood.value = true
        viewModelScope.launch {
            val result = GeminiAiService.analyzeFoodWithGemini(foodName, portionGrams, _currentLanguage.value)
            _foodAiResult.value = result
            _isAnalyzingFood.value = false
        }
    }

    fun clearFoodAiResult() {
        _foodAiResult.value = null
    }

    fun fetchRecipeSuggestions(
        remainingKMg: Int,
        remainingPMg: Int,
        remainingNaMg: Int,
        remainingFluidMl: Int
    ) {
        _isGeneratingRecipes.value = true
        viewModelScope.launch {
            val suggestions = GeminiAiService.suggestDialysisRecipes(
                remainingKMg = remainingKMg,
                remainingPMg = remainingPMg,
                remainingNaMg = remainingNaMg,
                remainingFluidMl = remainingFluidMl,
                languageCode = _currentLanguage.value
            )
            _recipeSuggestions.value = suggestions
            _isGeneratingRecipes.value = false
        }
    }
}
