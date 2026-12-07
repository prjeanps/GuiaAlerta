package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey
    val id: Int = 1,
    val name: String = "Usuário GuiaAlerta",
    val condition: String = "Cego / Baixa Visão",
    val medicalNotes: String = "",
    val bloodType: String = "Não informado",
    val allergies: String = "Nenhuma",
    val guardianName: String = "",
    val guardianPhone: String = "",
    val voiceVolume: Float = 1.0f,
    val vibrationIntensity: String = "strong", // strong, medium, light, off
    val highContrast: Boolean = false,
    val flashlightAlertEnabled: Boolean = true,
    val sirenSoundEnabled: Boolean = true,
    val buttonSize: String = "grid", // "grid", "compact", "standard", "large"
    val buttonModel: String = "gradient", // "gradient", "high_contrast", "soft_card", "bordered"
    val buttonShape: String = "rounded", // "rounded", "pill", "square"
    val documentNumber: String = "", // CPF / SUS / RG / CIPTEA
    val birthDate: String = "", // Data de nascimento
    val cidCode: String = "", // Código CID / Laudo
    val badgeTheme: String = "indigo", // "indigo", "emerald", "purple", "dark", "amber"
    val badgeSymbol: String = "accessibility", // "accessibility", "sunflower", "puzzle", "vision", "medical"
    val accessPinHash: String = "" // SHA-256 hash da senha opcional de acesso às configurações
)
