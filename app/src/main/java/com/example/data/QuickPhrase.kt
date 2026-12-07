package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quick_phrases")
data class QuickPhrase(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val category: String, // "Travessia", "Socorro", "Orientação", "Comunicação", "Saúde"
    val title: String,
    val spokenText: String,
    val iconName: String = "chat",
    val isCustom: Boolean = false
)
