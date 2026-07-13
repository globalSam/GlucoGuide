package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class HealthRepository(private val database: AppDatabase) {

    private val glucoseDao = database.glucoseDao()
    private val foodDao = database.foodDao()
    private val medicationDao = database.medicationDao()
    private val messageDao = database.messageDao()
    private val wearableDao = database.wearableDao()
    private val bloodPressureDao = database.bloodPressureDao()

    // Flows
    val glucoseEntries: Flow<List<GlucoseEntry>> = glucoseDao.getAll()
    val foodEntries: Flow<List<FoodEntry>> = foodDao.getAll()
    val medicationEntries: Flow<List<MedicationEntry>> = medicationDao.getAll()
    val messages: Flow<List<MessageEntry>> = messageDao.getAll()
    val wearableDevices: Flow<List<WearableDevice>> = wearableDao.getAll()
    val bloodPressureEntries: Flow<List<BloodPressureEntry>> = bloodPressureDao.getAll()

    // Seeds initial static data
    suspend fun seedInitialDataIfNeeded() = withContext(Dispatchers.IO) {
        // Pre-seed wearable devices if none exist
        val existingDevices = wearableDao.getAll().firstOrNull() ?: emptyList()
        if (existingDevices.isEmpty()) {
            wearableDao.insert(WearableDevice("dexcom", "Dexcom G7 CGM", isConnected = false))
            wearableDao.insert(WearableDevice("omnipod", "Omnipod 5 Insulin Pump", isConnected = false))
            wearableDao.insert(WearableDevice("fitbit", "Fitbit Smartwatch", isConnected = false))
        }

        // Pre-seed some mock glucose readings for beautiful initial graphs (past 12 hours)
        val existingGlucose = glucoseDao.getAll().firstOrNull() ?: emptyList()
        if (existingGlucose.isEmpty()) {
            val now = System.currentTimeMillis()
            val hourMs = 3600000L
            val initialGlucose = listOf(
                GlucoseEntry(timestamp = now - 12 * hourMs, reading = 110f, mealContext = "Fasting", notes = "Woke up feeling good"),
                GlucoseEntry(timestamp = now - 9 * hourMs, reading = 145f, mealContext = "After Meal", notes = "After light breakfast"),
                GlucoseEntry(timestamp = now - 6 * hourMs, reading = 120f, mealContext = "Before Meal", notes = "Pre-lunch check"),
                GlucoseEntry(timestamp = now - 4 * hourMs, reading = 165f, mealContext = "After Meal", notes = "Post-lunch (sandwich)"),
                GlucoseEntry(timestamp = now - 2 * hourMs, reading = 105f, mealContext = "Other", notes = "Mid-afternoon check after walk"),
                GlucoseEntry(timestamp = now, reading = 130f, mealContext = "Before Meal", notes = "Current reading")
            )
            initialGlucose.forEach { glucoseDao.insert(it) }

            // Pre-seed some mock foods
            val initialFood = listOf(
                FoodEntry(timestamp = now - 9 * hourMs, name = "Oatmeal with berries", carbsGrams = 45f, calories = 320f, notes = "Breakfast"),
                FoodEntry(timestamp = now - 4 * hourMs, name = "Turkey Sandwich & Apple", carbsGrams = 55f, calories = 480f, notes = "Lunch")
            )
            initialFood.forEach { foodDao.insert(it) }

            // Pre-seed some typical medications / insulin reminders
            val initialMeds = listOf(
                MedicationEntry(timestamp = now, name = "Basal Insulin (Glargine)", dosage = "20 Units", type = "Insulin", reminderTime = "22:00", isTaken = false),
                MedicationEntry(timestamp = now, name = "Rapid Insulin (Humalog)", dosage = "1 Unit per 10g Carbs", type = "Insulin", reminderTime = "08:00", isTaken = true),
                MedicationEntry(timestamp = now, name = "Metformin", dosage = "500 mg", type = "Oral Medication", reminderTime = "12:00", isTaken = true)
            )
            initialMeds.forEach { medicationDao.insert(it) }

            // Pre-seed some blood pressure entries
            val initialBp = listOf(
                BloodPressureEntry(timestamp = now - 10 * hourMs, systolic = 125, diastolic = 82, pulse = 72, notes = "Felt active during work"),
                BloodPressureEntry(timestamp = now - 6 * hourMs, systolic = 118, diastolic = 78, pulse = 68, notes = "Resting in afternoon"),
                BloodPressureEntry(timestamp = now - 2 * hourMs, systolic = 122, diastolic = 80, pulse = 70, notes = "Evening check")
            )
            initialBp.forEach { bloodPressureDao.insert(it) }
        }

        // Pre-seed welcome message if empty
        val existingMessages = messageDao.getAll().firstOrNull() ?: emptyList()
        if (existingMessages.isEmpty()) {
            messageDao.insert(
                MessageEntry(
                    timestamp = System.currentTimeMillis(),
                    sender = "ai",
                    message = "Hello! I am your AI health companion, Dr. Sarah Miller, MD. I'm here to analyze your glucose trends, food logs, and insulin doses to provide personalized guidance. How can I help you manage your diabetes today?"
                )
            )
        }
    }

    // Glucose Operations
    suspend fun insertGlucose(entry: GlucoseEntry) = withContext(Dispatchers.IO) {
        glucoseDao.insert(entry)
    }

    suspend fun deleteGlucoseById(id: Int) = withContext(Dispatchers.IO) {
        glucoseDao.deleteById(id)
    }

    // Food Operations
    suspend fun insertFood(entry: FoodEntry) = withContext(Dispatchers.IO) {
        foodDao.insert(entry)
    }

    suspend fun deleteFoodById(id: Int) = withContext(Dispatchers.IO) {
        foodDao.deleteById(id)
    }

    // Medication Operations
    suspend fun insertMedication(entry: MedicationEntry) = withContext(Dispatchers.IO) {
        medicationDao.insert(entry)
    }

    suspend fun updateMedication(entry: MedicationEntry) = withContext(Dispatchers.IO) {
        medicationDao.update(entry)
    }

    suspend fun deleteMedicationById(id: Int) = withContext(Dispatchers.IO) {
        medicationDao.deleteById(id)
    }

    // Message Operations
    suspend fun insertMessage(entry: MessageEntry) = withContext(Dispatchers.IO) {
        messageDao.insert(entry)
    }

    suspend fun clearMessages() = withContext(Dispatchers.IO) {
        messageDao.clearAll()
    }

    // Wearable Operations
    suspend fun updateDeviceConnection(id: String, isConnected: Boolean) = withContext(Dispatchers.IO) {
        val syncTime = if (isConnected) System.currentTimeMillis() else null
        wearableDao.updateConnection(id, isConnected, syncTime)
    }

    // Blood Pressure Operations
    suspend fun insertBloodPressure(entry: BloodPressureEntry) = withContext(Dispatchers.IO) {
        bloodPressureDao.insert(entry)
    }

    suspend fun deleteBloodPressureById(id: Int) = withContext(Dispatchers.IO) {
        bloodPressureDao.deleteById(id)
    }
}
