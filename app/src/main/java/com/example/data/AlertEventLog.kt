package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alert_event_logs")
data class AlertEventLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val alertType: String, // "SOS", "LOCALIZACAO", "TRAVESSIA", "PRANCHA_FALA"
    val timestamp: Long = System.currentTimeMillis(),
    val formattedDateTime: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val summary: String
)
