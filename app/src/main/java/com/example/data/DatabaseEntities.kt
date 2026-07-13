package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "glucose_entries")
data class GlucoseEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long,
    val reading: Float, // mg/dL
    val mealContext: String, // "Fasting", "Before Meal", "After Meal", "Bedtime", "Other"
    val notes: String? = null
)

@Entity(tableName = "food_entries")
data class FoodEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long,
    val name: String,
    val carbsGrams: Float,
    val calories: Float? = null,
    val notes: String? = null
)

@Entity(tableName = "medication_entries")
data class MedicationEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long,
    val name: String,
    val dosage: String,
    val type: String, // "Insulin", "Oral Medication", "Other"
    val reminderTime: String?, // e.g., "08:00"
    val isTaken: Boolean = false
)

@Entity(tableName = "message_entries")
data class MessageEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long,
    val sender: String, // "user", "ai"
    val message: String
)

@Entity(tableName = "wearable_devices")
data class WearableDevice(
    @PrimaryKey val id: String, // "dexcom", "omnipod", "fitbit"
    val name: String,
    val isConnected: Boolean,
    val lastSyncedTimestamp: Long? = null
)

@Entity(tableName = "blood_pressure_entries")
data class BloodPressureEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long,
    val systolic: Int, // mmHg
    val diastolic: Int, // mmHg
    val pulse: Int?, // bpm
    val notes: String? = null
)
