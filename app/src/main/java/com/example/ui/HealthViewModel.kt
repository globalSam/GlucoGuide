package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiClient
import com.example.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class HealthViewModel(private val repository: HealthRepository) : ViewModel() {

    private val TAG = "HealthViewModel"

    // Backing UI states from Room
    val glucoseEntries: StateFlow<List<GlucoseEntry>> = repository.glucoseEntries
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val foodEntries: StateFlow<List<FoodEntry>> = repository.foodEntries
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val medicationEntries: StateFlow<List<MedicationEntry>> = repository.medicationEntries
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val messages: StateFlow<List<MessageEntry>> = repository.messages
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val wearableDevices: StateFlow<List<WearableDevice>> = repository.wearableDevices
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val bloodPressureEntries: StateFlow<List<BloodPressureEntry>> = repository.bloodPressureEntries
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Report generation states
    private val _reportState = MutableStateFlow<ReportState>(ReportState.Idle)
    val reportState: StateFlow<ReportState> = _reportState.asStateFlow()

    // Chat loading state
    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    // Dashboard Quick Insight state (cached small summary)
    private val _quickInsight = MutableStateFlow("Loading your wellness guidance...")
    val quickInsight: StateFlow<String> = _quickInsight.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedInitialDataIfNeeded()
            generateQuickInsight()
        }
    }

    // Refresh dynamic quick insight on dashboard
    fun generateQuickInsight() {
        viewModelScope.launch {
            val glucoses = glucoseEntries.value
            if (glucoses.isEmpty()) {
                _quickInsight.value = "Log your first blood glucose reading to get customized clinical insights."
                return@launch
            }

            val latest = glucoses.first()
            val readingsText = glucoses.take(5).joinToString(", ") { "${it.reading} mg/dL (${it.mealContext})" }
            
            val prompt = """
                Based on the user's latest glucose reading of ${latest.reading} mg/dL (${latest.mealContext}) and recent history [ $readingsText ], 
                provide a single-sentence friendly, highly encouraging, actionable tip or wellness advisory. Keep it under 25 words. Do not sound generic.
            """.trimIndent()

            val systemInstruction = "You are a warm, helpful diabetes health educator coaching a patient."
            val response = GeminiClient.generateContent(prompt, systemInstruction)
            
            // Clean up formatting
            _quickInsight.value = response.replace(Regex("[*#\\n]"), "").trim()
        }
    }

    // Glucose Operations
    fun addGlucoseEntry(reading: Float, context: String, notes: String?) {
        viewModelScope.launch {
            repository.insertGlucose(
                GlucoseEntry(
                    timestamp = System.currentTimeMillis(),
                    reading = reading,
                    mealContext = context,
                    notes = notes
                )
            )
            generateQuickInsight()
        }
    }

    fun deleteGlucoseEntry(id: Int) {
        viewModelScope.launch {
            repository.deleteGlucoseById(id)
            generateQuickInsight()
        }
    }

    // Food Operations
    fun addFoodEntry(name: String, carbsGrams: Float, calories: Float?, notes: String?) {
        viewModelScope.launch {
            repository.insertFood(
                FoodEntry(
                    timestamp = System.currentTimeMillis(),
                    name = name,
                    carbsGrams = carbsGrams,
                    calories = calories,
                    notes = notes
                )
            )
        }
    }

    fun deleteFoodEntry(id: Int) {
        viewModelScope.launch {
            repository.deleteFoodById(id)
        }
    }

    // Medication Operations
    fun addMedicationEntry(name: String, dosage: String, type: String, reminderTime: String?) {
        viewModelScope.launch {
            repository.insertMedication(
                MedicationEntry(
                    timestamp = System.currentTimeMillis(),
                    name = name,
                    dosage = dosage,
                    type = type,
                    reminderTime = reminderTime,
                    isTaken = false
                )
            )
        }
    }

    fun toggleMedicationTaken(medication: MedicationEntry) {
        viewModelScope.launch {
            repository.updateMedication(medication.copy(isTaken = !medication.isTaken))
        }
    }

    fun deleteMedicationEntry(id: Int) {
        viewModelScope.launch {
            repository.deleteMedicationById(id)
        }
    }

    // Message Operations (Secure Message Portal)
    fun sendMessage(userMessage: String) {
        if (userMessage.isBlank()) return
        viewModelScope.launch {
            // Save user message in database
            repository.insertMessage(
                MessageEntry(
                    timestamp = System.currentTimeMillis(),
                    sender = "user",
                    message = userMessage
                )
            )

            _isChatLoading.value = true

            // Gather context to help the AI answer accurately
            val glucoses = glucoseEntries.value.take(5)
            val foods = foodEntries.value.take(5)
            val meds = medicationEntries.value
            val bps = bloodPressureEntries.value.take(5)

            val contextBuilder = StringBuilder()
            contextBuilder.append("Patient Health Profile:\n")
            if (glucoses.isNotEmpty()) {
                contextBuilder.append("- Recent Glucose Readings (mg/dL):\n")
                glucoses.forEach {
                    val dateStr = SimpleDateFormat("MMM dd HH:mm", Locale.getDefault()).format(Date(it.timestamp))
                    contextBuilder.append("  * $dateStr: ${it.reading} (${it.mealContext}) - Notes: ${it.notes ?: "None"}\n")
                }
            }
            if (foods.isNotEmpty()) {
                contextBuilder.append("- Recent Food Intake:\n")
                foods.forEach {
                    val dateStr = SimpleDateFormat("MMM dd HH:mm", Locale.getDefault()).format(Date(it.timestamp))
                    contextBuilder.append("  * $dateStr: ${it.name} - ${it.carbsGrams}g Carbs, ${it.calories ?: 0} kcal\n")
                }
            }
            if (meds.isNotEmpty()) {
                contextBuilder.append("- Scheduled Medications:\n")
                meds.forEach {
                    contextBuilder.append("  * ${it.name} (${it.dosage}) - Type: ${it.type} - Daily reminder: ${it.reminderTime ?: "None"} - Done today: ${if (it.isTaken) "Yes" else "No"}\n")
                }
            }
            if (bps.isNotEmpty()) {
                contextBuilder.append("- Recent Blood Pressure Readings (mmHg):\n")
                bps.forEach {
                    val dateStr = SimpleDateFormat("MMM dd HH:mm", Locale.getDefault()).format(Date(it.timestamp))
                    contextBuilder.append("  * $dateStr: ${it.systolic}/${it.diastolic} mmHg - Pulse: ${it.pulse ?: "N/A"} bpm - Notes: ${it.notes ?: "None"}\n")
                }
            }

            val devices = wearableDevices.value
            if (devices.isNotEmpty()) {
                contextBuilder.append("- Connected Wearables & Medical Devices:\n")
                devices.forEach {
                    contextBuilder.append("  * ${it.name} (${it.id}): Connected = ${it.isConnected}\n")
                }
                val dexConnected = devices.any { it.id == "dexcom" && it.isConnected }
                val podConnected = devices.any { it.id == "omnipod" && it.isConnected }
                if (dexConnected && podConnected) {
                    contextBuilder.append("  * Dexcom G7 & Omnipod 5 Link Status: ACTIVE CLOSED-LOOP AUTOMATED INSULIN DELIVERY (AID) MODE. The system adjusts basal rates every 5 minutes based on live G7 CGM glucose readings.\n")
                } else {
                    contextBuilder.append("  * Dexcom G7 & Omnipod 5 Link Status: SUSPENDED / MANUAL MODE (Either Dexcom G7 or Omnipod 5 is disconnected. Guide the user on how to turn both on in the Wireless Device Registry tab).\n")
                }
            }

            val prompt = """
                Patient's Message: "$userMessage"

                Current Health Metrics Context:
                ${contextBuilder.toString()}

                Please respond professionally, addressing the user's message with medical compassion. Maintain security, give useful diabetes-focused suggestions, and help them interpret their metrics if asked. Always maintain a warm, encouraging clinic-doctor/educator tone. Keep the answer readable and clear.
            """.trimIndent()

            val systemInstruction = """
                You are Dr. Sarah Miller, MD, an expert Endocrinologist and Certified Diabetes Care and Education Specialist (CDCES). 
                You are chatting through GlucoGuide, a secure portal. Provide accurate, evidence-based, compassionate clinical feedback.
                Always append a brief medical disclaimer indicating that this advice is educational and patients should consult their in-person doctor for urgent issues.
            """.trimIndent()

            val response = GeminiClient.generateContent(prompt, systemInstruction)

            // Save AI reply in database
            repository.insertMessage(
                MessageEntry(
                    timestamp = System.currentTimeMillis(),
                    sender = "ai",
                    message = response
                )
            )
            _isChatLoading.value = false
        }
    }

    fun clearChat() {
        viewModelScope.launch {
            repository.clearMessages()
            // Put welcome message back
            repository.insertMessage(
                MessageEntry(
                    timestamp = System.currentTimeMillis(),
                    sender = "ai",
                    message = "Hello! I am your AI health companion, Dr. Sarah Miller, MD. I'm here to analyze your glucose trends, food logs, and insulin doses to provide personalized guidance. How can I help you manage your diabetes today?"
                )
            )
        }
    }

    // Wearable Device Operations
    fun toggleWearableConnection(id: String, isConnected: Boolean) {
        viewModelScope.launch {
            repository.updateDeviceConnection(id, isConnected)
            if (isConnected) {
                // If connecting Dexcom or Omnipod, simulate importing a reading
                if (id == "dexcom") {
                    val currentGlucose = (110..150).random().toFloat()
                    repository.insertGlucose(
                        GlucoseEntry(
                            timestamp = System.currentTimeMillis(),
                            reading = currentGlucose,
                            mealContext = "Other",
                            notes = "Imported from Dexcom G7 CGM"
                        )
                    )
                    generateQuickInsight()
                } else if (id == "omnipod") {
                    repository.insertMedication(
                        MedicationEntry(
                            timestamp = System.currentTimeMillis(),
                            name = "Omnipod Bolus (Simulated)",
                            dosage = "2.5 Units",
                            type = "Insulin",
                            reminderTime = null,
                            isTaken = true
                        )
                    )
                }
            }
        }
    }

    // Generate Healthcare Provider Report
    fun generateHealthcareReport() {
        viewModelScope.launch {
            _reportState.value = ReportState.Loading

            val glucoses = glucoseEntries.value
            val foods = foodEntries.value
            val meds = medicationEntries.value
            val bps = bloodPressureEntries.value

            if (glucoses.isEmpty() && foods.isEmpty() && meds.isEmpty() && bps.isEmpty()) {
                _reportState.value = ReportState.Error("No data logged. Please log your glucose, foods, medications, or blood pressure to build a clinical report.")
                return@launch
            }

            // Calculate simple math to feed into prompt
            val averageGlucose = if (glucoses.isNotEmpty()) glucoses.map { it.reading }.average() else 0.0
            val estimatedA1c = if (averageGlucose > 0.0) (averageGlucose + 46.7) / 28.7 else 0.0
            val highCount = glucoses.count { it.reading > 180f }
            val lowCount = glucoses.count { it.reading < 70f }

            val avgSystolic = if (bps.isNotEmpty()) bps.map { it.systolic }.average() else 0.0
            val avgDiastolic = if (bps.isNotEmpty()) bps.map { it.diastolic }.average() else 0.0
            val highBpCount = bps.count { it.systolic >= 130 || it.diastolic >= 80 }

            val dataSummary = StringBuilder()
            dataSummary.append("COMPILATION OF RECORDED HEALTH LOGS:\n\n")

            dataSummary.append("1. GLUCOSE LOGS:\n")
            if (glucoses.isEmpty()) {
                dataSummary.append("- No glucose readings recorded.\n")
            } else {
                dataSummary.append("- Total logs: ${glucoses.size}\n")
                dataSummary.append("- Average Glucose: ${"%.1f".format(averageGlucose)} mg/dL\n")
                dataSummary.append("- Estimated HbA1c: ${"%.2f".format(estimatedA1c)}%\n")
                dataSummary.append("- Elevated (>180 mg/dL) count: $highCount\n")
                dataSummary.append("- Hypoglycemia (<70 mg/dL) count: $lowCount\n")
                dataSummary.append("- Last 10 Readings:\n")
                glucoses.take(10).forEach {
                    val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(it.timestamp))
                    dataSummary.append("  * $dateStr: ${it.reading} mg/dL (${it.mealContext}) - Notes: ${it.notes ?: "None"}\n")
                }
            }

            dataSummary.append("\n2. DIETARY NUTRITION LOGS:\n")
            if (foods.isEmpty()) {
                dataSummary.append("- No dietary entries recorded.\n")
            } else {
                val avgCarbs = foods.map { it.carbsGrams }.average()
                dataSummary.append("- Average Carbohydrate Intake: ${"%.1f".format(avgCarbs)}g per logged meal\n")
                dataSummary.append("- Recent Food Entries:\n")
                foods.take(10).forEach {
                    val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(it.timestamp))
                    dataSummary.append("  * $dateStr: ${it.name} (${it.carbsGrams}g carbs, ${it.calories ?: 0f} kcal) - Notes: ${it.notes ?: "None"}\n")
                }
            }

            dataSummary.append("\n3. MEDICATION ADHERENCE:\n")
            if (meds.isEmpty()) {
                dataSummary.append("- No scheduled medications recorded.\n")
            } else {
                dataSummary.append("- Logged medications:\n")
                meds.forEach {
                    dataSummary.append("  * ${it.name} (${it.dosage}) [${it.type}] - Reminder: ${it.reminderTime ?: "None"} - Status: ${if (it.isTaken) "Taken today" else "Pending"}\n")
                }
            }

            dataSummary.append("\n4. CARDIOVASCULAR / BLOOD PRESSURE MONITORING:\n")
            if (bps.isEmpty()) {
                dataSummary.append("- No blood pressure measurements recorded.\n")
            } else {
                dataSummary.append("- Total logs: ${bps.size}\n")
                dataSummary.append("- Average Blood Pressure: ${"%.0f".format(avgSystolic)}/${"%.0f".format(avgDiastolic)} mmHg\n")
                dataSummary.append("- Elevated/Hypertensive check count: $highBpCount\n")
                dataSummary.append("- Recent Blood Pressure Entries:\n")
                bps.take(10).forEach {
                    val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(it.timestamp))
                    dataSummary.append("  * $dateStr: ${it.systolic}/${it.diastolic} mmHg (Pulse: ${it.pulse ?: "N/A"} bpm) - Notes: ${it.notes ?: "None"}\n")
                }
            }

            val prompt = """
                You are a senior clinical endocrinologist. Review the following patient self-management telemetry data:

                $dataSummary

                Please generate a formal, high-quality "Clinical Diabetes & Cardiovascular Progress Summary Report" formatted as a letter or clinical chart review for the primary care physician or specialist.

                Include these sections:
                1. CLINICAL OVERVIEW & PATIENT INFORMATION (Generate a placeholder name and report date: ${SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault()).format(Date())})
                2. GLYCEMIC METRIC EVALUATION (Discuss average glucose, estimated A1c, hyper/hypoglycemia frequency, and stability trends)
                3. DIETARY CARBOHYDRATE ASSESSMENT (Analyze average carbs, identify potential food triggers, and make nutritional remarks)
                4. CARDIOVASCULAR & BLOOD PRESSURE METRICS (Discuss the average BP of ${"%.0f".format(avgSystolic)}/${"%.0f".format(avgDiastolic)}, analyze hypertensive stage risk, pulse trends, and the cardiorenal connection to diabetes)
                5. MEDICATION & INSULIN REVIEW (Evaluate compliance and consistency based on the logged states)
                6. PHARMACEUTICAL & LIFESTYLE ADVISORIES (Make formal medical suggestions, such as basal/bolus adjustments, BP monitors, lifestyle/exercise tips, or sensor alarms)
                7. COLLABORATIVE CLINIC TALKING POINTS (Provide 3 direct bullet points for the patient to discuss in their next visit)

                Format the report beautifully, utilizing elegant Markdown headings, clean separators, tables or indented bullet points, and high clinical density. Wrap it in a professional sign-off by 'GlucoGuide Medical AI Engine, in affiliation with Dr. Sarah Miller, MD'.
            """.trimIndent()

            val systemInstruction = "You are an elite clinical endocrinologist assistant creating healthcare provider documentation."
            val response = GeminiClient.generateContent(prompt, systemInstruction)

            if (response.startsWith("Error")) {
                _reportState.value = ReportState.Error(response)
            } else {
                _reportState.value = ReportState.Success(response)
            }
        }
    }

    fun resetReportState() {
        _reportState.value = ReportState.Idle
    }

    // Blood Pressure Operations
    fun addBloodPressureEntry(systolic: Int, diastolic: Int, pulse: Int?, notes: String?) {
        viewModelScope.launch {
            repository.insertBloodPressure(
                BloodPressureEntry(
                    timestamp = System.currentTimeMillis(),
                    systolic = systolic,
                    diastolic = diastolic,
                    pulse = pulse,
                    notes = notes
                )
            )
        }
    }

    fun deleteBloodPressureEntry(id: Int) {
        viewModelScope.launch {
            repository.deleteBloodPressureById(id)
        }
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val database = AppDatabase.getDatabase(application)
            val repository = HealthRepository(database)
            return HealthViewModel(repository) as T
        }
    }
}

sealed interface ReportState {
    object Idle : ReportState
    object Loading : ReportState
    data class Success(val reportText: String) : ReportState
    data class Error(val message: String) : ReportState
}
