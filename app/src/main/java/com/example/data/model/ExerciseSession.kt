package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exercise_sessions")
data class ExerciseSession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val activityName: String,
    val durationMinutes: Int,
    val intensity: String, // "Low", "Moderate", "High"
    val extraWaterNeededMl: Int,
    val timestamp: Long = System.currentTimeMillis()
)
