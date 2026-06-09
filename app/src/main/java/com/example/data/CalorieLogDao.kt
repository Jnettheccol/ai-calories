package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CalorieLogDao {
    @Query("SELECT * FROM calorie_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<CalorieLog>>

    @Insert
    suspend fun insert(log: CalorieLog)
}
