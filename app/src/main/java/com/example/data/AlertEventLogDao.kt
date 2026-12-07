package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AlertEventLogDao {
    @Query("SELECT * FROM alert_event_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<AlertEventLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: AlertEventLog): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<AlertEventLog>)

    @Query("DELETE FROM alert_event_logs")
    suspend fun clearAllLogs()
}
