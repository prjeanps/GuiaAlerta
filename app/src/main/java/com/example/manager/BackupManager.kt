package com.example.manager

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import com.example.data.AlertEventLog
import com.example.data.EmergencyContact
import com.example.data.QuickPhrase
import com.example.data.UserProfile
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BackupData(
    val exportDate: String,
    val version: Int,
    val profile: UserProfile?,
    val contacts: List<EmergencyContact>,
    val customPhrases: List<QuickPhrase>,
    val alertLogs: List<AlertEventLog>
)

data class LocalSnapshotInfo(
    val exists: Boolean,
    val formattedDate: String,
    val contactsCount: Int,
    val phrasesCount: Int,
    val logsCount: Int
)

class BackupManager(val context: Context) {

    private val snapshotFileName = "guiaalerta_snapshot_latest.json"

    fun generateBackupJson(
        profile: UserProfile?,
        contacts: List<EmergencyContact>,
        phrases: List<QuickPhrase>,
        logs: List<AlertEventLog>
    ): String {
        val root = JSONObject()
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
        val formattedNow = sdf.format(Date())

        root.put("app", "GuiaAlerta")
        root.put("version", 1)
        root.put("exportedAt", formattedNow)

        // Profile
        val currentProf = profile ?: UserProfile()
        val profObj = JSONObject().apply {
            put("name", currentProf.name)
            put("condition", currentProf.condition)
            put("medicalNotes", currentProf.medicalNotes)
            put("bloodType", currentProf.bloodType)
            put("allergies", currentProf.allergies)
            put("guardianName", currentProf.guardianName)
            put("guardianPhone", currentProf.guardianPhone)
            put("voiceVolume", currentProf.voiceVolume.toDouble())
            put("vibrationIntensity", currentProf.vibrationIntensity)
            put("highContrast", currentProf.highContrast)
            put("flashlightAlertEnabled", currentProf.flashlightAlertEnabled)
            put("sirenSoundEnabled", currentProf.sirenSoundEnabled)
            put("buttonSize", currentProf.buttonSize)
            put("buttonModel", currentProf.buttonModel)
            put("buttonShape", currentProf.buttonShape)
            put("documentNumber", currentProf.documentNumber)
            put("birthDate", currentProf.birthDate)
            put("cidCode", currentProf.cidCode)
            put("badgeTheme", currentProf.badgeTheme)
            put("badgeSymbol", currentProf.badgeSymbol)
            put("accessPinHash", currentProf.accessPinHash)
        }
        root.put("profile", profObj)

        // Contacts
        val contactsArray = JSONArray()
        contacts.forEach { c ->
            val cObj = JSONObject().apply {
                put("name", c.name)
                put("phone", c.phone)
            }
            contactsArray.put(cObj)
        }
        root.put("contacts", contactsArray)

        // Custom Phrases
        val phrasesArray = JSONArray()
        phrases.filter { it.isCustom }.forEach { p ->
            val pObj = JSONObject().apply {
                put("category", p.category)
                put("title", p.title)
                put("spokenText", p.spokenText)
                put("iconName", p.iconName)
            }
            phrasesArray.put(pObj)
        }
        root.put("customPhrases", phrasesArray)

        // Logs
        val logsArray = JSONArray()
        logs.forEach { l ->
            val lObj = JSONObject().apply {
                put("alertType", l.alertType)
                put("formattedDateTime", l.formattedDateTime)
                if (l.latitude != null) put("latitude", l.latitude)
                if (l.longitude != null) put("longitude", l.longitude)
                put("summary", l.summary)
                put("timestamp", l.timestamp)
            }
            logsArray.put(lObj)
        }
        root.put("alertLogs", logsArray)

        return root.toString(2)
    }

    fun parseBackupJson(jsonString: String): Result<BackupData> {
        return try {
            val root = JSONObject(jsonString)

            val exportDate = root.optString("exportedAt", "Data desconhecida")
            val version = root.optInt("version", 1)

            // Profile
            var profile: UserProfile? = null
            if (root.has("profile")) {
                val p = root.getJSONObject("profile")
                profile = UserProfile(
                    id = 1,
                    name = p.optString("name", "Usuário GuiaAlerta"),
                    condition = p.optString("condition", "Cego / Baixa Visão"),
                    medicalNotes = p.optString("medicalNotes", ""),
                    bloodType = p.optString("bloodType", "Não informado"),
                    allergies = p.optString("allergies", "Nenhuma"),
                    guardianName = p.optString("guardianName", ""),
                    guardianPhone = p.optString("guardianPhone", ""),
                    voiceVolume = p.optDouble("voiceVolume", 1.0).toFloat(),
                    vibrationIntensity = p.optString("vibrationIntensity", "strong"),
                    highContrast = p.optBoolean("highContrast", false),
                    flashlightAlertEnabled = p.optBoolean("flashlightAlertEnabled", true),
                    sirenSoundEnabled = p.optBoolean("sirenSoundEnabled", true),
                    buttonSize = p.optString("buttonSize", "grid"),
                    buttonModel = p.optString("buttonModel", "gradient"),
                    buttonShape = p.optString("buttonShape", "rounded"),
                    documentNumber = p.optString("documentNumber", ""),
                    birthDate = p.optString("birthDate", ""),
                    cidCode = p.optString("cidCode", ""),
                    badgeTheme = p.optString("badgeTheme", "indigo"),
                    badgeSymbol = p.optString("badgeSymbol", "accessibility"),
                    accessPinHash = p.optString("accessPinHash", "")
                )
            }

            // Contacts
            val contacts = mutableListOf<EmergencyContact>()
            if (root.has("contacts")) {
                val array = root.getJSONArray("contacts")
                for (i in 0 until array.length()) {
                    val c = array.getJSONObject(i)
                    contacts.add(
                        EmergencyContact(
                            name = c.optString("name", ""),
                            phone = c.optString("phone", "")
                        )
                    )
                }
            }

            // Custom Phrases
            val customPhrases = mutableListOf<QuickPhrase>()
            if (root.has("customPhrases")) {
                val array = root.getJSONArray("customPhrases")
                for (i in 0 until array.length()) {
                    val p = array.getJSONObject(i)
                    customPhrases.add(
                        QuickPhrase(
                            category = p.optString("category", "Comunicação"),
                            title = p.optString("title", ""),
                            spokenText = p.optString("spokenText", ""),
                            iconName = p.optString("iconName", "chat"),
                            isCustom = true
                        )
                    )
                }
            }

            // Alert Logs
            val logs = mutableListOf<AlertEventLog>()
            if (root.has("alertLogs")) {
                val array = root.getJSONArray("alertLogs")
                for (i in 0 until array.length()) {
                    val l = array.getJSONObject(i)
                    logs.add(
                        AlertEventLog(
                            alertType = l.optString("alertType", "OUTRO"),
                            formattedDateTime = l.optString("formattedDateTime", ""),
                            latitude = if (l.has("latitude") && !l.isNull("latitude")) l.getDouble("latitude") else null,
                            longitude = if (l.has("longitude") && !l.isNull("longitude")) l.getDouble("longitude") else null,
                            summary = l.optString("summary", ""),
                            timestamp = l.optLong("timestamp", System.currentTimeMillis())
                        )
                    )
                }
            }

            Result.success(
                BackupData(
                    exportDate = exportDate,
                    version = version,
                    profile = profile,
                    contacts = contacts,
                    customPhrases = customPhrases,
                    alertLogs = logs
                )
            )
        } catch (e: Exception) {
            Log.e("BackupManager", "Error parsing backup JSON", e)
            Result.failure(e)
        }
    }

    fun saveBackupToCacheFile(jsonString: String): File {
        val sdf = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
        val timestamp = sdf.format(Date())
        val fileName = "backup_guiaalerta_$timestamp.json"
        val file = File(context.cacheDir, fileName)
        file.writeText(jsonString)
        return file
    }

    fun saveLocalSnapshot(jsonString: String) {
        try {
            val file = File(context.filesDir, snapshotFileName)
            file.writeText(jsonString)
        } catch (e: Exception) {
            Log.e("BackupManager", "Error saving local snapshot", e)
        }
    }

    fun loadLocalSnapshot(): String? {
        return try {
            val file = File(context.filesDir, snapshotFileName)
            if (file.exists()) {
                file.readText()
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e("BackupManager", "Error loading local snapshot", e)
            null
        }
    }

    fun getLocalSnapshotInfo(): LocalSnapshotInfo {
        val file = File(context.filesDir, snapshotFileName)
        if (!file.exists()) {
            return LocalSnapshotInfo(false, "", 0, 0, 0)
        }

        return try {
            val content = file.readText()
            val parsed = parseBackupJson(content).getOrNull()
            if (parsed != null) {
                LocalSnapshotInfo(
                    exists = true,
                    formattedDate = parsed.exportDate,
                    contactsCount = parsed.contacts.size,
                    phrasesCount = parsed.customPhrases.size,
                    logsCount = parsed.alertLogs.size
                )
            } else {
                LocalSnapshotInfo(false, "", 0, 0, 0)
            }
        } catch (e: Exception) {
            LocalSnapshotInfo(false, "", 0, 0, 0)
        }
    }

    fun shareBackupFile(file: File) {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Backup GuiaAlerta - ${file.name}")
            putExtra(Intent.EXTRA_TEXT, "Arquivo de backup com configurações, ficha médica e contatos do GuiaAlerta.")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        val chooser = Intent.createChooser(shareIntent, "Salvar ou Exportar Backup GuiaAlerta").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun readTextFromUri(uri: Uri): String? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    reader.readText()
                }
            }
        } catch (e: Exception) {
            Log.e("BackupManager", "Error reading text from URI", e)
            null
        }
    }
}
