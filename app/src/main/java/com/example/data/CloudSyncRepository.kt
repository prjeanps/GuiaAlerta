package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest

class CloudSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Usuário precisa estar conectado com o Google para sincronizar na nuvem.")
    }

    private fun stableId(prefix: String, rawKey: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(rawKey.toByteArray(Charsets.UTF_8))
        val hex = digest.take(12).joinToString("") { "%02x".format(it) }
        return "${prefix}_$hex"
    }

    fun observeUserSettings(userId: String): Flow<CloudUserSettings?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Sessão de usuário divergente; leitura bloqueada." }
        val docRef = db.collection("users").document(uid)
        val path = docRef.path
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            CloudUserSettings::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeContacts(userId: String): Flow<List<CloudContact>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Sessão de usuário divergente; leitura bloqueada." }
        val colRef = db.collection("users").document(uid).collection("contacts")
        val path = colRef.path
        emitAll(
            colRef.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudContact::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePhrases(userId: String): Flow<List<CloudPhrase>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Sessão de usuário divergente; leitura bloqueada." }
        val colRef = db.collection("users").document(uid).collection("phrases")
        val path = colRef.path
        emitAll(
            colRef.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudPhrase::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAlertLogs(userId: String): Flow<List<CloudAlertLog>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Sessão de usuário divergente; leitura bloqueada." }
        val colRef = db.collection("users").document(uid).collection("alert_logs")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(50)
        val path = "users/$uid/alert_logs"
        emitAll(
            colRef.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudAlertLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveUserSettings(
        userId: String,
        profile: UserProfile,
        email: String
    ): Result<Unit> {
        var docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sessão alterada; gravação entre contas recusada." }
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path

            val allowedVibrations = setOf("strong", "medium", "light", "off", "Baixa", "Média", "Forte")
            val allowedSizes = setOf("grid", "compact", "standard", "large")
            val allowedModels = setOf("gradient", "high_contrast", "soft_card", "bordered")
            val allowedShapes = setOf("rounded", "pill", "square")
            val allowedThemes = setOf("indigo", "emerald", "purple", "dark", "amber", "rose")
            val allowedSymbols = setOf("accessibility", "sunflower", "puzzle", "vision", "medical")

            val mutableFields = mutableMapOf<String, Any>(
                "email" to email.trim().take(160),
                "name" to profile.name.trim().ifBlank { "Usuário GuiaAlerta" }.take(100),
                "condition" to profile.condition.trim().ifBlank { "Cego / Baixa Visão" }.take(120),
                "voiceVolume" to profile.voiceVolume.toDouble().coerceIn(0.0, 1.0),
                "vibrationIntensity" to profile.vibrationIntensity.takeIf { it in allowedVibrations }.orEmpty().ifBlank { "strong" },
                "highContrast" to profile.highContrast,
                "flashlightAlertEnabled" to profile.flashlightAlertEnabled,
                "sirenSoundEnabled" to profile.sirenSoundEnabled,
                "medicalNotes" to profile.medicalNotes.take(1000),
                "bloodType" to profile.bloodType.take(30),
                "allergies" to profile.allergies.take(300),
                "guardianName" to profile.guardianName.take(100),
                "guardianPhone" to profile.guardianPhone.take(40),
                "buttonSize" to profile.buttonSize.takeIf { it in allowedSizes }.orEmpty().ifBlank { "grid" },
                "buttonModel" to profile.buttonModel.takeIf { it in allowedModels }.orEmpty().ifBlank { "gradient" },
                "buttonShape" to profile.buttonShape.takeIf { it in allowedShapes }.orEmpty().ifBlank { "rounded" },
                "documentNumber" to profile.documentNumber.take(60),
                "birthDate" to profile.birthDate.take(30),
                "cidCode" to profile.cidCode.take(40),
                "badgeTheme" to profile.badgeTheme.takeIf { it in allowedThemes }.orEmpty().ifBlank { "indigo" },
                "badgeSymbol" to profile.badgeSymbol.takeIf { it in allowedSymbols }.orEmpty().ifBlank { "accessibility" },
                "accessPinHash" to profile.accessPinHash.take(128),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                docRef.update(mutableFields).await()
            } else {
                val createPayload = mutableFields.toMutableMap().apply {
                    put("userId", uid)
                    put("createdAt", FieldValue.serverTimestamp())
                }
                docRef.set(createPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addContact(userId: String, name: String, phone: String): Result<Unit> {
        val cleanName = name.trim().take(100)
        val cleanPhone = phone.trim().take(40)
        if (cleanName.isBlank() || cleanPhone.isBlank()) {
            return Result.failure(IllegalArgumentException("Nome e telefone são obrigatórios."))
        }
        val contactId = stableId("c", "$cleanName|$cleanPhone")
        var docPath = "users/$userId/contacts/$contactId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sessão alterada; gravação recusada." }
            val docRef = db.collection("users").document(uid)
                .collection("contacts").document(contactId)
            docPath = docRef.path

            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "name" to cleanName,
                        "phone" to cleanPhone,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "name" to cleanName,
                        "phone" to cleanPhone,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteContact(userId: String, name: String, phone: String): Result<Unit> {
        val contactId = stableId("c", "${name.trim()}|${phone.trim()}")
        var docPath = "users/$userId/contacts/$contactId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sessão alterada; exclusão recusada." }
            val docRef = db.collection("users").document(uid)
                .collection("contacts").document(contactId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addPhrase(
        userId: String,
        category: String,
        title: String,
        spokenText: String,
        iconName: String = "chat"
    ): Result<Unit> {
        val cleanCat = category.trim().ifBlank { "Comunicação" }.take(60)
        val cleanTitle = title.trim().take(120)
        val cleanSpoken = spokenText.trim().take(500)
        val cleanIcon = iconName.trim().ifBlank { "chat" }.take(40)
        if (cleanTitle.isBlank() || cleanSpoken.isBlank()) {
            return Result.failure(IllegalArgumentException("Título e texto falado são obrigatórios."))
        }
        val phraseId = stableId("p", "$cleanCat|$cleanTitle|$cleanSpoken")
        var docPath = "users/$userId/phrases/$phraseId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sessão alterada; gravação recusada." }
            val docRef = db.collection("users").document(uid)
                .collection("phrases").document(phraseId)
            docPath = docRef.path

            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "category" to cleanCat,
                        "title" to cleanTitle,
                        "spokenText" to cleanSpoken,
                        "iconName" to cleanIcon,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "category" to cleanCat,
                        "title" to cleanTitle,
                        "spokenText" to cleanSpoken,
                        "iconName" to cleanIcon,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePhrase(userId: String, category: String, title: String, spokenText: String): Result<Unit> {
        val phraseId = stableId("p", "${category.trim()}|${title.trim()}|${spokenText.trim()}")
        var docPath = "users/$userId/phrases/$phraseId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sessão alterada; exclusão recusada." }
            val docRef = db.collection("users").document(uid)
                .collection("phrases").document(phraseId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addAlertLog(userId: String, log: AlertEventLog): Result<Unit> {
        val logId = stableId("log", "${log.timestamp}|${log.alertType}|${log.summary}")
        var docPath = "users/$userId/alert_logs/$logId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sessão alterada; gravação recusada." }
            val docRef = db.collection("users").document(uid)
                .collection("alert_logs").document(logId)
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "alertType" to log.alertType.ifBlank { "ALERTA" }.take(40),
                "timestamp" to log.timestamp.coerceAtLeast(0L),
                "formattedDateTime" to log.formattedDateTime.ifBlank { "-" }.take(40),
                "latitude" to log.latitude?.coerceIn(-90.0, 90.0),
                "longitude" to log.longitude?.coerceIn(-180.0, 180.0),
                "summary" to log.summary.ifBlank { "Evento registrado" }.take(300),
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun clearAlertLogs(userId: String): Result<Unit> {
        var colPath = "users/$userId/alert_logs"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sessão alterada; exclusão recusada." }
            val colRef = db.collection("users").document(uid).collection("alert_logs")
            colPath = colRef.path
            val snapshot = colRef.get().await()
            for (doc in snapshot.documents) {
                doc.reference.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, colPath)
            Result.failure(e)
        }
    }

    suspend fun pushInitialLocalDataIfCloudEmpty(
        userId: String,
        email: String,
        localProfile: UserProfile?,
        localContacts: List<EmergencyContact>,
        localCustomPhrases: List<QuickPhrase>
    ): Result<Boolean> {
        var docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sessão alterada; inicialização recusada." }
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val baseProfile = localProfile ?: UserProfile()
                saveUserSettings(uid, baseProfile, email).getOrThrow()
                localContacts.forEach { contact ->
                    addContact(uid, contact.name, contact.phone)
                }
                localCustomPhrases.filter { it.isCustom }.forEach { phrase ->
                    addPhrase(uid, phrase.category, phrase.title, phrase.spokenText, phrase.iconName)
                }
                Result.success(true)
            } else {
                Result.success(false)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            Result.failure(e)
        }
    }
}
