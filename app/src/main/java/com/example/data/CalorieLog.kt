package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "calorie_logs")
data class CalorieLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val calories: Int,
    val foodName: String,
    val timestamp: Long = System.currentTimeMillis()
)
