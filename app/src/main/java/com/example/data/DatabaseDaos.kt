package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GlucoseDao {
    @Query("SELECT * FROM glucose_entries ORDER BY timestamp DESC")
    fun getAll(): Flow<List<GlucoseEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: GlucoseEntry)

    @Query("DELETE FROM glucose_entries WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Dao
interface FoodDao {
    @Query("SELECT * FROM food_entries ORDER BY timestamp DESC")
    fun getAll(): Flow<List<FoodEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: FoodEntry)

    @Query("DELETE FROM food_entries WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Dao
interface MedicationDao {
    @Query("SELECT * FROM medication_entries ORDER BY reminderTime ASC")
    fun getAll(): Flow<List<MedicationEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: MedicationEntry)

    @Update
    suspend fun update(entry: MedicationEntry)

    @Query("DELETE FROM medication_entries WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM message_entries ORDER BY timestamp ASC")
    fun getAll(): Flow<List<MessageEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: MessageEntry)

    @Query("DELETE FROM message_entries")
    suspend fun clearAll()
}

@Dao
interface WearableDao {
    @Query("SELECT * FROM wearable_devices")
    fun getAll(): Flow<List<WearableDevice>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(device: WearableDevice)

    @Query("UPDATE wearable_devices SET isConnected = :isConnected, lastSyncedTimestamp = :syncTime WHERE id = :id")
    suspend fun updateConnection(id: String, isConnected: Boolean, syncTime: Long?)
}

@Dao
interface BloodPressureDao {
    @Query("SELECT * FROM blood_pressure_entries ORDER BY timestamp DESC")
    fun getAll(): Flow<List<BloodPressureEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: BloodPressureEntry)

    @Query("DELETE FROM blood_pressure_entries WHERE id = :id")
    suspend fun deleteById(id: Int)
}
