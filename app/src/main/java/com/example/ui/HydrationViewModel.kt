package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.model.BeverageType
import com.example.data.model.ExerciseSession
import com.example.data.model.HydrationLog
import com.example.data.model.UserSettings
import com.example.data.repository.HydrationRepository
import com.example.ui.components.DayIntakeData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class HydrationViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: HydrationRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = HydrationRepository(database.hydrationDao())
    }

    // Default User Settings
    val userSettings: StateFlow<UserSettings> = repository.userSettings
        .map { it ?: UserSettings() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserSettings()
        )

    val allLogs: StateFlow<List<HydrationLog>> = repository.allLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allExerciseSessions: StateFlow<List<ExerciseSession>> = repository.allExerciseSessions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Today Start & End Timestamp Bounds
    private fun getTodayStartTimestamp(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    private fun getTodayEndTimestamp(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        return calendar.timeInMillis
    }

    // Today's Logs
    val todayLogs: StateFlow<List<HydrationLog>> = allLogs.map { logs ->
        val start = getTodayStartTimestamp()
        val end = getTodayEndTimestamp()
        logs.filter { it.timestamp in start..end }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Today's Total Intake
    val currentIntakeMl: StateFlow<Int> = todayLogs.map { logs ->
        logs.sumOf { it.effectiveHydrationMl }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    // Today's Exercise Water Boost
    val exerciseBonusMl: StateFlow<Int> = allExerciseSessions.map { sessions ->
        val start = getTodayStartTimestamp()
        val end = getTodayEndTimestamp()
        sessions.filter { it.timestamp in start..end }.sumOf { it.extraWaterNeededMl }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    // Effective Daily Goal = User Goal + Exercise Bonus
    val effectiveGoalMl: StateFlow<Int> = combine(userSettings, exerciseBonusMl) { settings, bonus ->
        settings.dailyGoalMl + bonus
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 2500
    )

    // Streak Days Calculation
    val streakDays: StateFlow<Int> = combine(allLogs, userSettings) { logs, settings ->
        calculateStreak(logs, settings.dailyGoalMl)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 1
    )

    // Weekly 7-Day Chart Data
    val weeklyData: StateFlow<List<DayIntakeData>> = combine(allLogs, userSettings) { logs, settings ->
        val result = mutableListOf<DayIntakeData>()
        val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())

        for (i in 6 downTo 0) {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -i)
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            val dayStart = cal.timeInMillis

            cal.set(Calendar.HOUR_OF_DAY, 23)
            cal.set(Calendar.MINUTE, 59)
            cal.set(Calendar.SECOND, 59)
            val dayEnd = cal.timeInMillis

            val dayIntake = logs.filter { it.timestamp in dayStart..dayEnd }.sumOf { it.effectiveHydrationMl }
            val dayLabel = dayFormat.format(Date(dayStart))

            result.add(DayIntakeData(dayLabel, dayIntake, settings.dailyGoalMl))
        }
        result
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Beverage Distribution Breakdown
    val beverageBreakdown: StateFlow<Map<BeverageType, Int>> = allLogs.map { logs ->
        logs.groupBy { it.beverageType }
            .mapValues { entry -> entry.value.sumOf { it.effectiveHydrationMl } }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyMap()
    )

    // Overall Analytics
    val totalLitersConsumed: StateFlow<Float> = allLogs.map { logs ->
        logs.sumOf { it.effectiveHydrationMl } / 1000f
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0f
    )

    val averageDailyMl: StateFlow<Int> = allLogs.map { logs ->
        if (logs.isEmpty()) 0
        else {
            val daysCount = logs.map {
                val cal = Calendar.getInstance().apply { timeInMillis = it.timestamp }
                "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
            }.distinct().size.coerceAtLeast(1)

            logs.sumOf { it.effectiveHydrationMl } / daysCount
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val bestStreakDays: StateFlow<Int> = streakDays

    // Actions
    fun addWaterLog(amountMl: Int, beverageType: BeverageType = BeverageType.WATER, note: String = "") {
        viewModelScope.launch {
            repository.insertLog(
                HydrationLog(
                    amountMl = amountMl,
                    beverageType = beverageType,
                    note = note
                )
            )
        }
    }

    fun deleteWaterLog(log: HydrationLog) {
        viewModelScope.launch {
            repository.deleteLog(log)
        }
    }

    fun logExercise(activityName: String, durationMin: Int, intensity: String, extraWaterMl: Int) {
        viewModelScope.launch {
            repository.insertExerciseSession(
                ExerciseSession(
                    activityName = activityName,
                    durationMinutes = durationMin,
                    intensity = intensity,
                    extraWaterNeededMl = extraWaterMl
                )
            )
        }
    }

    fun saveSettings(dailyGoalMl: Int, weightKg: Float, isReminderEnabled: Boolean, intervalHours: Int) {
        viewModelScope.launch {
            val current = userSettings.value
            repository.updateSettings(
                current.copy(
                    dailyGoalMl = dailyGoalMl,
                    weightKg = weightKg,
                    isReminderEnabled = isReminderEnabled,
                    reminderIntervalHours = intervalHours
                )
            )
        }
    }

    fun resetTodayData() {
        viewModelScope.launch {
            repository.clearLogsForPeriod(getTodayStartTimestamp(), getTodayEndTimestamp())
        }
    }

    private fun calculateStreak(logs: List<HydrationLog>, dailyGoal: Int): Int {
        if (logs.isEmpty()) return 0

        var streak = 0
        val cal = Calendar.getInstance()

        for (i in 0..30) {
            val checkCal = cal.clone() as Calendar
            checkCal.add(Calendar.DAY_OF_YEAR, -i)
            checkCal.set(Calendar.HOUR_OF_DAY, 0)
            checkCal.set(Calendar.MINUTE, 0)
            val dayStart = checkCal.timeInMillis

            checkCal.set(Calendar.HOUR_OF_DAY, 23)
            checkCal.set(Calendar.MINUTE, 59)
            val dayEnd = checkCal.timeInMillis

            val dayTotal = logs.filter { it.timestamp in dayStart..dayEnd }.sumOf { it.effectiveHydrationMl }

            if (dayTotal >= dailyGoal) {
                streak++
            } else if (i > 0) { // allow today to be in progress
                break
            }
        }
        return streak.coerceAtLeast(1)
    }
}
