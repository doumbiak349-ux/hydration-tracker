package com.example.data.repository

import com.example.data.dao.HydrationDao
import com.example.data.model.ExerciseSession
import com.example.data.model.HydrationLog
import com.example.data.model.UserSettings
import kotlinx.coroutines.flow.Flow

class HydrationRepository(private val hydrationDao: HydrationDao) {

    val allLogs: Flow<List<HydrationLog>> = hydrationDao.getAllLogs()
    val userSettings: Flow<UserSettings?> = hydrationDao.getUserSettings()
    val allExerciseSessions: Flow<List<ExerciseSession>> = hydrationDao.getAllExerciseSessions()

    fun getLogsForPeriod(startTime: Long, endTime: Long): Flow<List<HydrationLog>> {
        return hydrationDao.getLogsForPeriod(startTime, endTime)
    }

    fun getExerciseSessionsForPeriod(startTime: Long, endTime: Long): Flow<List<ExerciseSession>> {
        return hydrationDao.getExerciseSessionsForPeriod(startTime, endTime)
    }

    suspend fun insertLog(log: HydrationLog): Long {
        return hydrationDao.insertLog(log)
    }

    suspend fun deleteLog(log: HydrationLog) {
        hydrationDao.deleteLog(log)
    }

    suspend fun clearLogsForPeriod(startTime: Long, endTime: Long) {
        hydrationDao.clearLogsForPeriod(startTime, endTime)
    }

    suspend fun updateSettings(settings: UserSettings) {
        hydrationDao.updateSettings(settings)
    }

    suspend fun insertExerciseSession(session: ExerciseSession): Long {
        return hydrationDao.insertExerciseSession(session)
    }
}
