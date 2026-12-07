package com.example.data

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GuiaAlertaRepository(
    private val contactDao: ContactDao,
    private val userProfileDao: UserProfileDao,
    private val quickPhraseDao: QuickPhraseDao,
    private val alertEventLogDao: AlertEventLogDao
) {
    val allContacts: Flow<List<EmergencyContact>> = contactDao.getAllContacts()
    val userProfile: Flow<UserProfile?> = userProfileDao.getUserProfile()
    val allPhrases: Flow<List<QuickPhrase>> = quickPhraseDao.getAllPhrases()
    val allLogs: Flow<List<AlertEventLog>> = alertEventLogDao.getAllLogs()

    suspend fun checkAndPrepopulatePhrases() {
        GuiaAlertaDatabase.prepopulatePhrases(quickPhraseDao)
    }

    suspend fun addContact(name: String, phone: String) {
        contactDao.insertContact(EmergencyContact(name = name, phone = phone))
    }

    suspend fun removeContact(contact: EmergencyContact) {
        contactDao.deleteContact(contact)
    }

    suspend fun removeContactById(id: Long) {
        contactDao.deleteContactById(id)
    }

    suspend fun saveProfile(profile: UserProfile) {
        userProfileDao.saveUserProfile(profile)
    }

    suspend fun addPhrase(category: String, title: String, spokenText: String) {
        quickPhraseDao.insertPhrase(
            QuickPhrase(
                category = category,
                title = title,
                spokenText = spokenText,
                isCustom = true
            )
        )
    }

    suspend fun deletePhrase(phrase: QuickPhrase) {
        quickPhraseDao.deletePhrase(phrase)
    }

    suspend fun logEvent(type: String, summary: String, lat: Double?, lng: Double?) {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
        val formatted = sdf.format(Date())
        alertEventLogDao.insertLog(
            AlertEventLog(
                alertType = type,
                formattedDateTime = formatted,
                latitude = lat,
                longitude = lng,
                summary = summary
            )
        )
    }

    suspend fun clearLogs() {
        alertEventLogDao.clearAllLogs()
    }

    suspend fun restoreFullBackup(
        profile: UserProfile?,
        contacts: List<EmergencyContact>,
        customPhrases: List<QuickPhrase>,
        logs: List<AlertEventLog>
    ) {
        if (profile != null) {
            userProfileDao.saveUserProfile(profile.copy(id = 1))
        }

        if (contacts.isNotEmpty()) {
            contactDao.clearAllContacts()
            contactDao.insertAll(contacts.map { it.copy(id = 0) })
        }

        if (customPhrases.isNotEmpty()) {
            quickPhraseDao.deleteCustomPhrases()
            quickPhraseDao.insertAll(customPhrases.map { it.copy(id = 0, isCustom = true) })
        }

        if (logs.isNotEmpty()) {
            alertEventLogDao.clearAllLogs()
            alertEventLogDao.insertAll(logs.map { it.copy(id = 0) })
        }
    }

    suspend fun replaceAllContacts(contacts: List<EmergencyContact>) {
        contactDao.clearAllContacts()
        if (contacts.isNotEmpty()) {
            contactDao.insertAll(contacts.map { it.copy(id = 0) })
        }
    }

    suspend fun replaceCustomPhrases(customPhrases: List<QuickPhrase>) {
        quickPhraseDao.deleteCustomPhrases()
        if (customPhrases.isNotEmpty()) {
            quickPhraseDao.insertAll(customPhrases.map { it.copy(id = 0, isCustom = true) })
        }
    }

    suspend fun replaceAlertLogs(logs: List<AlertEventLog>) {
        alertEventLogDao.clearAllLogs()
        if (logs.isNotEmpty()) {
            alertEventLogDao.insertAll(logs.map { it.copy(id = 0) })
        }
    }
}
