package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ExerciseSession
import com.example.data.model.HydrationLog
import com.example.data.model.UserSettings
import kotlinx.coroutines.flow.Flow

@Dao
interface HydrationDao {

    @Query("SELECT * FROM hydration_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<HydrationLog>>

    @Query("SELECT * FROM hydration_logs WHERE timestamp >= :startTime AND timestamp <= :endTime ORDER BY timestamp DESC")
    fun getLogsForPeriod(startTime: Long, endTime: Long): Flow<List<HydrationLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: HydrationLog): Long

    @Delete
    suspend fun deleteLog(log: HydrationLog)

    @Query("DELETE FROM hydration_logs WHERE timestamp >= :startTime AND timestamp <= :endTime")
    suspend fun clearLogsForPeriod(startTime: Long, endTime: Long)

    @Query("SELECT * FROM user_settings WHERE id = 1 LIMIT 1")
    fun getUserSettings(): Flow<UserSettings?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateSettings(settings: UserSettings)

    @Query("SELECT * FROM exercise_sessions ORDER BY timestamp DESC")
    fun getAllExerciseSessions(): Flow<List<ExerciseSession>>

    @Query("SELECT * FROM exercise_sessions WHERE timestamp >= :startTime AND timestamp <= :endTime")
    fun getExerciseSessionsForPeriod(startTime: Long, endTime: Long): Flow<List<ExerciseSession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExerciseSession(session: ExerciseSession): Long
}
