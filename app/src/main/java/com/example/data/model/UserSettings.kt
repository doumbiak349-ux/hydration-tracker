package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_settings")
data class UserSettings(
    @PrimaryKey
    val id: Int = 1,
    val dailyGoalMl: Int = 2500,
    val weightKg: Float = 70.0f,
    val isUnitMl: Boolean = true,
    val isReminderEnabled: Boolean = true,
    val reminderIntervalHours: Int = 2,
    val reminderMessage: String = "Time to stay hydrated! Drink a fresh glass of water. 💧"
)
