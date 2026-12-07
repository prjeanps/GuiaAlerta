package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CloudUserSettings(
    val userId: String = "",
    val email: String = "",
    val name: String = "Usuário GuiaAlerta",
    val condition: String = "Cego / Baixa Visão",
    val voiceVolume: Double = 1.0,
    val vibrationIntensity: String = "strong",
    val highContrast: Boolean = false,
    val flashlightAlertEnabled: Boolean = true,
    val sirenSoundEnabled: Boolean = true,
    val medicalNotes: String = "",
    val bloodType: String = "Não informado",
    val allergies: String = "Nenhuma",
    val guardianName: String = "",
    val guardianPhone: String = "",
    val buttonSize: String = "grid",
    val buttonModel: String = "gradient",
    val buttonShape: String = "rounded",
    val documentNumber: String = "",
    val birthDate: String = "",
    val cidCode: String = "",
    val badgeTheme: String = "indigo",
    val badgeSymbol: String = "accessibility",
    val accessPinHash: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toLocalProfile(): UserProfile {
        return UserProfile(
            id = 1,
            name = name.ifBlank { "Usuário GuiaAlerta" },
            condition = condition.ifBlank { "Cego / Baixa Visão" },
            medicalNotes = medicalNotes,
            bloodType = bloodType.ifBlank { "Não informado" },
            allergies = allergies.ifBlank { "Nenhuma" },
            guardianName = guardianName,
            guardianPhone = guardianPhone,
            voiceVolume = voiceVolume.toFloat().coerceIn(0.1f, 1.0f),
            vibrationIntensity = vibrationIntensity.ifBlank { "strong" },
            highContrast = highContrast,
            flashlightAlertEnabled = flashlightAlertEnabled,
            sirenSoundEnabled = sirenSoundEnabled,
            buttonSize = buttonSize.ifBlank { "grid" },
            buttonModel = buttonModel.ifBlank { "gradient" },
            buttonShape = buttonShape.ifBlank { "rounded" },
            documentNumber = documentNumber,
            birthDate = birthDate,
            cidCode = cidCode,
            badgeTheme = badgeTheme.ifBlank { "indigo" },
            badgeSymbol = badgeSymbol.ifBlank { "accessibility" },
            accessPinHash = accessPinHash
        )
    }
}

@Keep
@IgnoreExtraProperties
data class CloudContact(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val phone: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudPhrase(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = "Comunicação",
    val title: String = "",
    val spokenText: String = "",
    val iconName: String = "chat",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudAlertLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val alertType: String = "",
    val timestamp: Long = 0L,
    val formattedDateTime: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)
