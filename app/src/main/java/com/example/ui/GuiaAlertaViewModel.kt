package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AlertEventLog
import com.example.data.CloudSyncRepository
import com.example.data.EmergencyContact
import com.example.data.GuiaAlertaRepository
import com.example.data.QuickPhrase
import com.example.data.UserProfile
import com.example.manager.ApkInfo
import com.example.manager.ApkShareManager
import com.example.manager.AudioRecorderManager
import com.example.manager.BackupManager
import com.example.manager.FlashlightManager
import com.example.manager.LocalSnapshotInfo
import com.example.manager.LocationManagerHelper
import com.example.manager.PixPayloadGenerator
import com.example.manager.SirenSoundManager
import com.example.manager.TTSManager
import com.example.manager.VibrationManager
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GuiaAlertaViewModel(
    private val repository: GuiaAlertaRepository,
    val ttsManager: TTSManager,
    val vibrationManager: VibrationManager,
    val locationManagerHelper: LocationManagerHelper,
    val flashlightManager: FlashlightManager,
    val sirenSoundManager: SirenSoundManager,
    val audioRecorderManager: AudioRecorderManager,
    val backupManager: BackupManager,
    val apkShareManager: ApkShareManager? = null,
    private val cloudSyncRepository: CloudSyncRepository? = null,
    private val currentUserId: String = "",
    val connectedEmail: String = ""
) : ViewModel() {

    private val shareManager by lazy { apkShareManager ?: ApkShareManager(backupManager.context) }

    val userProfile: StateFlow<UserProfile?> = repository.userProfile.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val contacts: StateFlow<List<EmergencyContact>> = repository.allContacts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val phrases: StateFlow<List<QuickPhrase>> = repository.allPhrases.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val alertLogs: StateFlow<List<AlertEventLog>> = repository.allLogs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Audio recording state flows
    val isRecordingAudio: StateFlow<Boolean> = audioRecorderManager.isRecording
    val recordingDurationSeconds: StateFlow<Int> = audioRecorderManager.recordingDurationSeconds
    val audioAmplitude: StateFlow<Float> = audioRecorderManager.amplitude
    val lastRecordedAudioFile: StateFlow<File?> = audioRecorderManager.lastRecordedFile

    // Current screen navigation tab (0: Principal, 1: Pranchas de Fala, 2: Telefones Emergência, 3: Histórico e Ficha Médica)
    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _activeAlert = MutableStateFlow<Int?>(null) // 1: Loc, 2: SOS, 3: Travessia, 4: Gravação Áudio
    val activeAlert: StateFlow<Int?> = _activeAlert.asStateFlow()

    private val _isFlashlightOn = MutableStateFlow(false)
    val isFlashlightOn: StateFlow<Boolean> = _isFlashlightOn.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _currentLat = MutableStateFlow<Double?>(null)
    val currentLat: StateFlow<Double?> = _currentLat.asStateFlow()

    private val _currentLng = MutableStateFlow<Double?>(null)
    val currentLng: StateFlow<Double?> = _currentLng.asStateFlow()

    private val _gpsStatus = MutableStateFlow("Iniciando GPS...")
    val gpsStatus: StateFlow<String> = _gpsStatus.asStateFlow()

    private val _showConfigDialog = MutableStateFlow(false)
    val showConfigDialog: StateFlow<Boolean> = _showConfigDialog.asStateFlow()

    private val _showProfileDialog = MutableStateFlow(false)
    val showProfileDialog: StateFlow<Boolean> = _showProfileDialog.asStateFlow()

    private val _showHelpDialog = MutableStateFlow(false)
    val showHelpDialog: StateFlow<Boolean> = _showHelpDialog.asStateFlow()

    private val _showAddPhraseDialog = MutableStateFlow(false)
    val showAddPhraseDialog: StateFlow<Boolean> = _showAddPhraseDialog.asStateFlow()

    private val _selectedDisplayPhrase = MutableStateFlow<QuickPhrase?>(null)
    val selectedDisplayPhrase: StateFlow<QuickPhrase?> = _selectedDisplayPhrase.asStateFlow()

    private val _showBackupDialog = MutableStateFlow(false)
    val showBackupDialog: StateFlow<Boolean> = _showBackupDialog.asStateFlow()

    private val _showIdCardDialog = MutableStateFlow(false)
    val showIdCardDialog: StateFlow<Boolean> = _showIdCardDialog.asStateFlow()

    private val _showEditIdCardDialog = MutableStateFlow(false)
    val showEditIdCardDialog: StateFlow<Boolean> = _showEditIdCardDialog.asStateFlow()

    private val _showCalmingGuideDialog = MutableStateFlow(false)
    val showCalmingGuideDialog: StateFlow<Boolean> = _showCalmingGuideDialog.asStateFlow()

    private val _showSirenToolDialog = MutableStateFlow(false)
    val showSirenToolDialog: StateFlow<Boolean> = _showSirenToolDialog.asStateFlow()

    private val _isManualSirenPlaying = MutableStateFlow(false)
    val isManualSirenPlaying: StateFlow<Boolean> = _isManualSirenPlaying.asStateFlow()

    private val _showShareApkDialog = MutableStateFlow(false)
    val showShareApkDialog: StateFlow<Boolean> = _showShareApkDialog.asStateFlow()

    private val _isPreparingApk = MutableStateFlow(false)
    val isPreparingApk: StateFlow<Boolean> = _isPreparingApk.asStateFlow()

    private val _localSnapshotInfo = MutableStateFlow(backupManager.getLocalSnapshotInfo())
    val localSnapshotInfo: StateFlow<LocalSnapshotInfo> = _localSnapshotInfo.asStateFlow()

    private val _syncStatus = MutableStateFlow(
        if (cloudSyncRepository != null && currentUserId.isNotBlank()) "Sincronizando..." else "Modo Local"
    )
    val syncStatus: StateFlow<String> = _syncStatus.asStateFlow()

    private val _showAccessPinDialog = MutableStateFlow(false)
    val showAccessPinDialog: StateFlow<Boolean> = _showAccessPinDialog.asStateFlow()

    private val _isSettingsUnlocked = MutableStateFlow(false)
    val isSettingsUnlocked: StateFlow<Boolean> = _isSettingsUnlocked.asStateFlow()

    private var pendingProtectedAction: Int? = null

    init {
        viewModelScope.launch {
            repository.checkAndPrepopulatePhrases()

            val cloud = cloudSyncRepository
            if (cloud != null && currentUserId.isNotBlank()) {
                val initialProfile = repository.userProfile.first()
                val initialContacts = repository.allContacts.first()
                val initialCustomPhrases = repository.allPhrases.first().filter { it.isCustom }

                val seedResult = cloud.pushInitialLocalDataIfCloudEmpty(
                    userId = currentUserId,
                    email = connectedEmail,
                    localProfile = initialProfile,
                    localContacts = initialContacts,
                    localCustomPhrases = initialCustomPhrases
                )
                seedResult.onFailure {
                    _syncStatus.value = "Offline / Tentando reconectar"
                }

                startCloudObservers(cloud, currentUserId)
            }

            userProfile.collectLatest { profile ->
                if (profile == null) {
                    if (cloud == null || currentUserId.isBlank()) {
                        repository.saveProfile(UserProfile())
                    }
                } else {
                    ttsManager.volume = profile.voiceVolume
                    vibrationManager.setIntensity(profile.vibrationIntensity)
                }
            }
        }

        locationManagerHelper.onLocationUpdated = { location ->
            _currentLat.value = location.latitude
            _currentLng.value = location.longitude
            _gpsStatus.value = "GPS Preciso (${String.format(Locale.US, "%.4f, %.4f", location.latitude, location.longitude)})"
        }

        if (locationManagerHelper.hasLocationPermission()) {
            locationManagerHelper.startLocationUpdates()
        } else {
            _gpsStatus.value = "Aguardando Permissão"
        }
    }

    private fun startCloudObservers(cloud: CloudSyncRepository, uid: String) {
        viewModelScope.launch {
            cloud.observeUserSettings(uid)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.e("GuiaAlertaSync", "Erro ao observar configurações", error)
                    _syncStatus.value = "Modo Offline"
                }
                .collect { cloudSettings ->
                    if (cloudSettings != null) {
                        val remoteProfile = cloudSettings.toLocalProfile()
                        val local = repository.userProfile.first()
                        if (local != remoteProfile) {
                            repository.saveProfile(remoteProfile)
                        }
                        ttsManager.volume = remoteProfile.voiceVolume
                        vibrationManager.setIntensity(remoteProfile.vibrationIntensity)
                        _syncStatus.value = "Sincronizado"
                    }
                }
        }

        viewModelScope.launch {
            cloud.observeContacts(uid)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.e("GuiaAlertaSync", "Erro ao observar contatos", error)
                }
                .collect { cloudContacts ->
                    val remoteContacts = cloudContacts.map {
                        EmergencyContact(name = it.name, phone = it.phone)
                    }
                    val localPairs = repository.allContacts.first().map { it.name to it.phone }
                    val remotePairs = remoteContacts.map { it.name to it.phone }
                    if (localPairs != remotePairs) {
                        repository.replaceAllContacts(remoteContacts)
                    }
                }
        }

        viewModelScope.launch {
            cloud.observePhrases(uid)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.e("GuiaAlertaSync", "Erro ao observar frases", error)
                }
                .collect { cloudPhrases ->
                    val remotePhrases = cloudPhrases.map {
                        QuickPhrase(
                            category = it.category,
                            title = it.title,
                            spokenText = it.spokenText,
                            iconName = it.iconName,
                            isCustom = true
                        )
                    }
                    val localCustom = repository.allPhrases.first()
                        .filter { it.isCustom }
                        .map { listOf(it.category, it.title, it.spokenText, it.iconName) }
                    val remoteCustom = remotePhrases
                        .map { listOf(it.category, it.title, it.spokenText, it.iconName) }
                    if (localCustom != remoteCustom) {
                        repository.replaceCustomPhrases(remotePhrases)
                    }
                }
        }

        viewModelScope.launch {
            cloud.observeAlertLogs(uid)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.e("GuiaAlertaSync", "Erro ao observar logs", error)
                }
                .collect { cloudLogs ->
                    val remoteLogs = cloudLogs.map {
                        AlertEventLog(
                            alertType = it.alertType,
                            timestamp = it.timestamp,
                            formattedDateTime = it.formattedDateTime,
                            latitude = it.latitude,
                            longitude = it.longitude,
                            summary = it.summary
                        )
                    }
                    val localKeys = repository.allLogs.first()
                        .map { Triple(it.alertType, it.timestamp, it.summary) }
                    val remoteKeys = remoteLogs
                        .map { Triple(it.alertType, it.timestamp, it.summary) }
                    if (localKeys != remoteKeys) {
                        repository.replaceAlertLogs(remoteLogs)
                    }
                }
        }
    }

    private suspend fun pushProfileToCloud(profile: UserProfile) {
        val cloud = cloudSyncRepository ?: return
        if (currentUserId.isBlank()) return
        _syncStatus.value = "Salvando na nuvem..."
        val result = cloud.saveUserSettings(currentUserId, profile, connectedEmail)
        _syncStatus.value = if (result.isSuccess) "Sincronizado" else "Pendente (offline)"
    }

    private suspend fun logAndSyncEvent(type: String, summary: String, lat: Double?, lng: Double?) {
        repository.logEvent(type, summary, lat, lng)
        val cloud = cloudSyncRepository ?: return
        if (currentUserId.isBlank()) return
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
        val now = System.currentTimeMillis()
        cloud.addAlertLog(
            currentUserId,
            AlertEventLog(
                alertType = type,
                timestamp = now,
                formattedDateTime = sdf.format(Date(now)),
                latitude = lat,
                longitude = lng,
                summary = summary
            )
        )
    }

    fun selectTab(tabIndex: Int) {
        _selectedTab.value = tabIndex
    }

    fun toggleManualFlashlight() {
        val result = flashlightManager.toggleTorch()
        _isFlashlightOn.value = result
        if (result) {
            showToast("Lanterna ligada")
        } else {
            showToast("Lanterna desligada")
        }
    }

    fun triggerAction(actionNumber: Int, context: Context) {
        // Toggle behavior: if this action or any alert is already active, clicking again stops it
        if (_activeAlert.value == actionNumber) {
            stopCurrentAlert()
            return
        }

        vibrationManager.vibrateForAction(actionNumber)

        when (actionNumber) {
            1 -> {
                // Action 1: Localização
                _activeAlert.value = 1
                executeLocationAction(context)
            }
            2 -> {
                // Action 2: SOS
                _activeAlert.value = 2
                executeSosAction(context)
            }
            3 -> {
                // Action 3: Travessia
                _activeAlert.value = 3
                executeCrossingAction(context)
            }
            4 -> {
                // Action 4: Gravação e Envio de Áudio de Emergência
                if (isRecordingAudio.value) {
                    stopAndSendAudio(context)
                } else {
                    startAudioRecording(context)
                }
            }
        }
    }

    private fun startAudioRecording(context: Context) {
        if (!audioRecorderManager.hasRecordPermission()) {
            showToast("Permissão de Microfone necessária para gravar áudio.")
            ttsManager.speak("Permissão de microfone necessária.")
            return
        }

        val success = audioRecorderManager.startRecording()
        if (success) {
            _activeAlert.value = 4
            vibrationManager.vibrateConfirmation()
            ttsManager.speak("Gravando áudio de emergência. Fale agora e toque novamente para enviar.")
            showToast("Gravando áudio... Fale e toque para enviar!")
        } else {
            showToast("Não foi possível iniciar a gravação.")
        }
    }

    private fun stopAndSendAudio(context: Context) {
        val audioFile = audioRecorderManager.stopRecording()
        _activeAlert.value = null
        vibrationManager.vibrateConfirmation()

        if (audioFile != null && audioFile.exists()) {
            ttsManager.speak("Gravação concluída. Enviando áudio de emergência.")
            showToast("Áudio salvo! Preparando envio...")

            viewModelScope.launch {
                val lat = currentLat.value
                val lng = currentLng.value
                val profile = userProfile.value ?: UserProfile()
                val coordsText = if (lat != null && lng != null) {
                    "Localização GPS: https://maps.google.com/?q=$lat,$lng"
                } else {
                    "Localização GPS: Aguardando sinal"
                }

                val summary = "Áudio de emergência gravado (${audioFile.length() / 1024} KB). Enviado para contatos."
                logAndSyncEvent("AUDIO", summary, lat, lng)

                val messageText = buildString {
                    append("🚨 [GUIAALERTA - ÁUDIO DE EMERGÊNCIA]\n")
                    append("Olá! O usuário ${profile.name} gravou uma mensagem de voz urgente de socorro.\n\n")
                    append("Condição: ${profile.condition}\n")
                    append("Tipo Sanguíneo: ${profile.bloodType}\n")
                    if (profile.allergies.isNotBlank()) append("Alergias: ${profile.allergies}\n")
                    if (profile.medicalNotes.isNotBlank()) append("Obs Médicas: ${profile.medicalNotes}\n")
                    append("\n$coordsText\n\n")
                    append("Por favor, ouça o áudio anexo e preste assistência!")
                }

                shareAudioFileWithContacts(context, audioFile, messageText)
            }
        } else {
            showToast("Gravação cancelada ou muito curta.")
        }
    }

    private fun shareAudioFileWithContacts(context: Context, file: File, messageText: String) {
        try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "audio/*"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, messageText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            val contactList = contacts.value
            val primaryPhone = contactList.firstOrNull()?.phone?.replace(Regex("[^0-9+]"), "")

            if (!primaryPhone.isNullOrBlank()) {
                shareIntent.setPackage("com.whatsapp")
                shareIntent.putExtra("jid", "$primaryPhone@s.whatsapp.net")
            }

            val chooser = Intent.createChooser(shareIntent, "Enviar Áudio de Emergência").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            Log.e("GuiaAlerta", "Erro ao compartilhar áudio", e)
            val fallbackIntent = Intent(Intent.ACTION_SEND).apply {
                type = "audio/*"
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, messageText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(fallbackIntent, "Enviar Áudio"))
        }
    }

    private fun executeLocationAction(context: Context) {
        val lat = currentLat.value
        val lng = currentLng.value
        val profile = userProfile.value ?: UserProfile()

        val locationText = if (lat != null && lng != null) {
            "https://maps.google.com/?q=$lat,$lng"
        } else {
            "Aguardando sinal de satélite do GPS..."
        }

        val speechMsg = "Localização obtida. Transmitindo alerta para contatos de emergência."
        ttsManager.speak(speechMsg)

        val whatsMsg = """
            📍 [GUIAALERTA - MINHA LOCALIZAÇÃO ATUAL]
            Olá! Sou ${profile.name} (${profile.condition}).
            Estou compartilhando minha localização em tempo real com você:
            $locationText
            
            Ficha Médica:
            - Sangue: ${profile.bloodType}
            - Alergias: ${profile.allergies}
        """.trimIndent()

        sendWhatsAppToContacts(context, whatsMsg)

        viewModelScope.launch {
            logAndSyncEvent(
                type = "LOCALIZACAO",
                summary = "Envio de coordenadas GPS para contatos.",
                lat = lat,
                lng = lng
            )
        }
        showToast("Localização enviada via WhatsApp!")
    }

    private fun executeSosAction(context: Context) {
        val profile = userProfile.value ?: UserProfile()

        if (profile.sirenSoundEnabled) {
            sirenSoundManager.startSiren()
        }

        if (profile.flashlightAlertEnabled) {
            flashlightManager.startStrobe(durationMillis = 15000)
        }

        ttsManager.speak("Atenção! Alerta máximo de emergência ativado! Socorro!")

        val lat = currentLat.value
        val lng = currentLng.value
        val locationText = if (lat != null && lng != null) {
            "https://maps.google.com/?q=$lat,$lng"
        } else {
            "Coordenadas GPS não disponíveis no momento."
        }

        val sosMessage = """
            🚨🚨 [GUIAALERTA - PEDIDO DE SOCORRO URGENTE] 🚨🚨
            Preciso de ajuda urgente!
            Nome: ${profile.name}
            Condição: ${profile.condition}
            Tipo Sanguíneo: ${profile.bloodType}
            Alergias: ${profile.allergies}
            Observações Médicas: ${profile.medicalNotes}
            
            Minha Localização GPS:
            $locationText
            
            Por favor, envie socorro ou entre em contato imediatamente!
        """.trimIndent()

        sendWhatsAppToContacts(context, sosMessage)

        viewModelScope.launch {
            logAndSyncEvent(
                type = "SOS",
                summary = "Disparo de alarme SOS máximo com sirene e luz.",
                lat = lat,
                lng = lng
            )
        }
        showToast("🚨 SOS DISPARADO COM SUCESSO!")
    }

    private fun executeCrossingAction(context: Context) {
        val profile = userProfile.value ?: UserProfile()

        if (profile.flashlightAlertEnabled) {
            flashlightManager.startStrobe(durationMillis = 8000)
        }

        val speechMsg = "Atenção motoristas e pedestres! Pessoa com ${profile.condition} realizando travessia. Por favor, dê preferência e aguarde!"
        ttsManager.speak(speechMsg)

        viewModelScope.launch {
            logAndSyncEvent(
                type = "TRAVESSIA",
                summary = "Aviso acústico e luminoso de travessia executado.",
                lat = currentLat.value,
                lng = currentLng.value
            )
        }
        showToast("Sinalização de travessia ativada!")
    }

    fun stopCurrentAlert() {
        if (isRecordingAudio.value) {
            audioRecorderManager.cancelRecording()
            showToast("Gravação cancelada.")
        }
        _activeAlert.value = null
        sirenSoundManager.stopSiren()
        flashlightManager.stopAll()
        ttsManager.stop()
        vibrationManager.vibrateConfirmation()
        showToast("Alerta finalizado.")
    }

    fun speakPhrase(phrase: QuickPhrase) {
        vibrationManager.vibrateConfirmation()
        ttsManager.speak(phrase.spokenText)
        showToast("Falando: \"${phrase.title}\"")
    }

    fun showDisplayPhrase(phrase: QuickPhrase) {
        _selectedDisplayPhrase.value = phrase
        speakPhrase(phrase)
    }

    fun closeDisplayPhrase() {
        _selectedDisplayPhrase.value = null
    }

    fun callEmergencyPhone(context: Context, number: String) {
        val cleanNumber = number.replace(Regex("[^0-9+]"), "")
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanNumber")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        ttsManager.speak("Ligando para $number")
    }

    private fun requiresAccessPinUnlock(): Boolean {
        val hash = userProfile.value?.accessPinHash.orEmpty()
        return hash.isNotBlank() && !_isSettingsUnlocked.value
    }

    fun verifyAccessPin(pin: String): Boolean {
        val savedHash = userProfile.value?.accessPinHash.orEmpty()
        if (savedHash.isBlank()) return true
        val uidSalt = currentUserId.ifBlank { "local" }
        return PixPayloadGenerator.hashAccessPin(uidSalt, pin) == savedHash ||
            PixPayloadGenerator.hashAccessPin("local", pin) == savedHash
    }

    fun unlockProtectedAction() {
        _isSettingsUnlocked.value = true
        _showAccessPinDialog.value = false
        when (pendingProtectedAction) {
            0 -> _showConfigDialog.value = true
            1 -> _showProfileDialog.value = true
            2 -> _showEditIdCardDialog.value = true
        }
        pendingProtectedAction = null
    }

    fun closeAccessPinDialog() {
        _showAccessPinDialog.value = false
        pendingProtectedAction = null
    }

    fun saveAccessPin(newPin: String) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            val uidSalt = currentUserId.ifBlank { "local" }
            val newHash = PixPayloadGenerator.hashAccessPin(uidSalt, newPin)
            val updated = current.copy(accessPinHash = newHash)
            repository.saveProfile(updated)
            pushProfileToCloud(updated)
            _isSettingsUnlocked.value = true
            if (newHash.isBlank()) {
                showToast("Proteção por senha de acesso removida.")
            } else {
                showToast("Senha de acesso salva e sincronizada!")
            }
        }
    }

    fun openConfigDialog() {
        if (requiresAccessPinUnlock()) {
            pendingProtectedAction = 0
            _showAccessPinDialog.value = true
        } else {
            _showConfigDialog.value = true
        }
    }

    fun closeConfigDialog() {
        _showConfigDialog.value = false
    }

    fun openProfileDialog() {
        if (requiresAccessPinUnlock()) {
            pendingProtectedAction = 1
            _showAccessPinDialog.value = true
        } else {
            _showProfileDialog.value = true
        }
    }

    fun closeProfileDialog() {
        _showProfileDialog.value = false
    }

    fun openHelpDialog() {
        _showHelpDialog.value = true
    }

    fun closeHelpDialog() {
        _showHelpDialog.value = false
    }

    fun openAddPhraseDialog() {
        _showAddPhraseDialog.value = true
    }

    fun closeAddPhraseDialog() {
        _showAddPhraseDialog.value = false
    }

    // BACKUP & RESTAURAÇÃO
    fun openBackupDialog() {
        _localSnapshotInfo.value = backupManager.getLocalSnapshotInfo()
        _showBackupDialog.value = true
    }

    fun closeBackupDialog() {
        _showBackupDialog.value = false
    }

    fun exportAndShareBackup() {
        try {
            val jsonString = backupManager.generateBackupJson(
                profile = userProfile.value,
                contacts = contacts.value,
                phrases = phrases.value,
                logs = alertLogs.value
            )

            val cacheFile = backupManager.saveBackupToCacheFile(jsonString)
            backupManager.saveLocalSnapshot(jsonString)
            _localSnapshotInfo.value = backupManager.getLocalSnapshotInfo()

            backupManager.shareBackupFile(cacheFile)
            vibrationManager.vibrateConfirmation()
            ttsManager.speak("Backup gerado com sucesso.")
            showToast("Arquivo de backup gerado! Escolha onde salvar ou compartilhar.")
        } catch (e: Exception) {
            Log.e("GuiaAlerta", "Erro ao exportar backup", e)
            showToast("Erro ao gerar backup: ${e.localizedMessage}")
        }
    }

    fun createLocalSnapshot() {
        try {
            val jsonString = backupManager.generateBackupJson(
                profile = userProfile.value,
                contacts = contacts.value,
                phrases = phrases.value,
                logs = alertLogs.value
            )

            backupManager.saveLocalSnapshot(jsonString)
            _localSnapshotInfo.value = backupManager.getLocalSnapshotInfo()
            vibrationManager.vibrateConfirmation()
            ttsManager.speak("Ponto de restauração local salvo com sucesso.")
            showToast("Ponto de restauração local salvo com sucesso!")
        } catch (e: Exception) {
            Log.e("GuiaAlerta", "Erro ao salvar snapshot", e)
            showToast("Erro ao salvar snapshot: ${e.localizedMessage}")
        }
    }

    fun restoreFromLocalSnapshot() {
        val snapshotJson = backupManager.loadLocalSnapshot()
        if (snapshotJson.isNullOrBlank()) {
            showToast("Nenhum snapshot local encontrado.")
            return
        }
        restoreFromJsonString(snapshotJson)
    }

    fun restoreFromUri(uri: Uri) {
        val jsonText = backupManager.readTextFromUri(uri)
        if (jsonText.isNullOrBlank()) {
            showToast("Não foi possível ler o arquivo selecionado.")
            return
        }
        restoreFromJsonString(jsonText)
    }

    fun restoreFromJsonString(jsonString: String) {
        val parseResult = backupManager.parseBackupJson(jsonString)
        parseResult.onSuccess { backupData ->
            viewModelScope.launch {
                try {
                    repository.restoreFullBackup(
                        profile = backupData.profile,
                        contacts = backupData.contacts,
                        customPhrases = backupData.customPhrases,
                        logs = backupData.alertLogs
                    )
                    val cloud = cloudSyncRepository
                    if (cloud != null && currentUserId.isNotBlank()) {
                        backupData.profile?.let { pushProfileToCloud(it.copy(id = 1)) }
                        backupData.contacts.forEach { contact ->
                            cloud.addContact(currentUserId, contact.name, contact.phone)
                        }
                        backupData.customPhrases.forEach { phrase ->
                            cloud.addPhrase(currentUserId, phrase.category, phrase.title, phrase.spokenText, phrase.iconName)
                        }
                        backupData.alertLogs.forEach { log ->
                            cloud.addAlertLog(currentUserId, log)
                        }
                    }
                    _localSnapshotInfo.value = backupManager.getLocalSnapshotInfo()
                    vibrationManager.vibrateConfirmation()
                    ttsManager.speak("Backup restaurado com sucesso.")
                    showToast("Backup de ${backupData.exportDate} restaurado com sucesso!")
                    closeBackupDialog()
                } catch (e: Exception) {
                    Log.e("GuiaAlerta", "Erro ao restaurar no banco", e)
                    showToast("Erro ao restaurar banco: ${e.localizedMessage}")
                }
            }
        }.onFailure { error ->
            showToast("Arquivo de backup inválido ou corrompido: ${error.localizedMessage}")
        }
    }

    fun testSpeech() {
        val profile = userProfile.value
        val name = profile?.name ?: "Usuário"
        ttsManager.speak("Olá $name, este é o teste do sintetizador de voz do GuiaAlerta.")
    }

    fun setButtonSize(size: String) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            val updated = current.copy(buttonSize = size)
            repository.saveProfile(updated)
            pushProfileToCloud(updated)
            val label = when (size) {
                "grid" -> "Grade 2x2 na tela"
                "compact" -> "Botões Compactos"
                "large" -> "Botões Grandes"
                else -> "Lista Padrão"
            }
            showToast("Tamanho dos botões: $label")
            ttsManager.speak("Tamanho dos botões alterado para $label")
        }
    }

    fun setButtonModel(model: String) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            val updated = current.copy(buttonModel = model)
            repository.saveProfile(updated)
            pushProfileToCloud(updated)
            val label = when (model) {
                "high_contrast" -> "Alto Contraste"
                "soft_card" -> "Cartão Suave"
                "bordered" -> "Bordas Marcadas"
                else -> "Gradiente Moderno"
            }
            showToast("Modelo dos botões: $label")
            ttsManager.speak("Modelo dos botões alterado para $label")
        }
    }

    fun setButtonShape(shape: String) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            val updated = current.copy(buttonShape = shape)
            repository.saveProfile(updated)
            pushProfileToCloud(updated)
            val label = when (shape) {
                "pill" -> "Pílula / Super Curvo"
                "square" -> "Reto / Quadrado"
                else -> "Arredondado"
            }
            showToast("Formato dos botões: $label")
            ttsManager.speak("Formato dos botões alterado para $label")
        }
    }

    fun saveConfig(
        condition: String,
        volume: Float,
        vibrationIntensity: String,
        highContrast: Boolean,
        flashlightEnabled: Boolean,
        sirenEnabled: Boolean,
        buttonSize: String = "grid",
        buttonModel: String = "gradient",
        buttonShape: String = "rounded"
    ) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            val updated = current.copy(
                condition = condition,
                voiceVolume = volume,
                vibrationIntensity = vibrationIntensity,
                highContrast = highContrast,
                flashlightAlertEnabled = flashlightEnabled,
                sirenSoundEnabled = sirenEnabled,
                buttonSize = buttonSize,
                buttonModel = buttonModel,
                buttonShape = buttonShape
            )
            repository.saveProfile(updated)
            pushProfileToCloud(updated)
            ttsManager.volume = volume
            vibrationManager.setIntensity(vibrationIntensity)
            showToast("Configurações atualizadas!")
            ttsManager.speak("Configurações de acessibilidade salvas.")
        }
    }

    fun saveProfile(
        name: String,
        medicalNotes: String,
        bloodType: String,
        allergies: String,
        guardianName: String,
        guardianPhone: String
    ) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            val updated = current.copy(
                name = name.ifBlank { "Usuário GuiaAlerta" },
                medicalNotes = medicalNotes,
                bloodType = bloodType.ifBlank { "Não informado" },
                allergies = allergies.ifBlank { "Nenhuma" },
                guardianName = guardianName,
                guardianPhone = guardianPhone
            )
            repository.saveProfile(updated)
            pushProfileToCloud(updated)
            showToast("Perfil e Ficha Médica salvos!")
            ttsManager.speak("Perfil do usuário atualizado.")
        }
    }

    fun addContact(name: String, phone: String) {
        if (name.isBlank() || phone.isBlank()) {
            showToast("Preencha o nome e o telefone do contato.")
            return
        }
        viewModelScope.launch {
            val cleanName = name.trim()
            val cleanPhone = phone.trim()
            repository.addContact(cleanName, cleanPhone)
            if (currentUserId.isNotBlank()) {
                cloudSyncRepository?.addContact(currentUserId, cleanName, cleanPhone)
            }
            showToast("Contato adicionado com sucesso!")
        }
    }

    fun removeContact(contact: EmergencyContact) {
        viewModelScope.launch {
            repository.removeContact(contact)
            if (currentUserId.isNotBlank()) {
                cloudSyncRepository?.deleteContact(currentUserId, contact.name, contact.phone)
            }
            showToast("Contato removido.")
        }
    }

    fun addCustomPhrase(category: String, title: String, spokenText: String) {
        if (title.isBlank() || spokenText.isBlank()) {
            showToast("Preencha o título e o texto falado da frase.")
            return
        }
        viewModelScope.launch {
            val cleanTitle = title.trim()
            val cleanSpoken = spokenText.trim()
            repository.addPhrase(category, cleanTitle, cleanSpoken)
            if (currentUserId.isNotBlank()) {
                cloudSyncRepository?.addPhrase(currentUserId, category, cleanTitle, cleanSpoken)
            }
            showToast("Frase rápida adicionada à prancha!")
            closeAddPhraseDialog()
        }
    }

    fun deletePhrase(phrase: QuickPhrase) {
        viewModelScope.launch {
            repository.deletePhrase(phrase)
            if (currentUserId.isNotBlank() && phrase.isCustom) {
                cloudSyncRepository?.deletePhrase(currentUserId, phrase.category, phrase.title, phrase.spokenText)
            }
            showToast("Frase removida.")
        }
    }

    fun openIdCardDialog() {
        _showIdCardDialog.value = true
    }

    fun closeIdCardDialog() {
        _showIdCardDialog.value = false
    }

    fun openEditIdCardDialog() {
        if (requiresAccessPinUnlock()) {
            pendingProtectedAction = 2
            _showAccessPinDialog.value = true
        } else {
            _showEditIdCardDialog.value = true
        }
    }

    fun closeEditIdCardDialog() {
        _showEditIdCardDialog.value = false
    }

    fun saveIdCardConfig(
        name: String,
        condition: String,
        documentNumber: String,
        birthDate: String,
        cidCode: String,
        bloodType: String,
        allergies: String,
        medicalNotes: String,
        guardianName: String,
        guardianPhone: String,
        badgeTheme: String,
        badgeSymbol: String
    ) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            val updated = current.copy(
                name = name.ifBlank { "Usuário GuiaAlerta" },
                condition = condition.ifBlank { "Pessoa com Deficiência / TEA" },
                documentNumber = documentNumber.trim(),
                birthDate = birthDate.trim(),
                cidCode = cidCode.trim(),
                bloodType = bloodType.ifBlank { "Não informado" },
                allergies = allergies.ifBlank { "Nenhuma" },
                medicalNotes = medicalNotes.trim(),
                guardianName = guardianName.trim(),
                guardianPhone = guardianPhone.trim(),
                badgeTheme = badgeTheme,
                badgeSymbol = badgeSymbol
            )
            repository.saveProfile(updated)
            pushProfileToCloud(updated)
            showToast("Crachá Digital configurado com sucesso!")
            ttsManager.speak("Crachá Digital atualizado.")
            closeEditIdCardDialog()
        }
    }

    fun openCalmingGuideDialog() {
        _showCalmingGuideDialog.value = true
    }

    fun closeCalmingGuideDialog() {
        _showCalmingGuideDialog.value = false
    }

    fun openSirenToolDialog() {
        _showSirenToolDialog.value = true
    }

    fun closeSirenToolDialog() {
        if (_isManualSirenPlaying.value) {
            stopManualSiren()
        }
        _showSirenToolDialog.value = false
    }

    fun startManualSiren(tone: String = "siren") {
        sirenSoundManager.startSiren(tone)
        _isManualSirenPlaying.value = true
        vibrationManager.vibrateAlert()
        showToast("Alarme ativado ($tone)")
    }

    fun stopManualSiren() {
        sirenSoundManager.stopSiren()
        _isManualSirenPlaying.value = false
        showToast("Alarme desativado")
    }

    fun speakDirectText(text: String) {
        if (text.isBlank()) return
        vibrationManager.vibrateClick()
        ttsManager.speak(text)
        showToast("Reproduzindo: $text")
    }

    fun speakIdCardAloud() {
        val profile = userProfile.value
        val name = profile?.name?.ifBlank { "Identificação não preenchida" } ?: "Identificação não preenchida"
        val condition = profile?.condition ?: "Necessidades especiais"
        val doc = if (!profile?.documentNumber.isNullOrBlank()) "Documento: ${profile?.documentNumber}." else ""
        val cid = if (!profile?.cidCode.isNullOrBlank()) "Código CID: ${profile?.cidCode}." else ""
        val blood = if (!profile?.bloodType.isNullOrBlank() && profile?.bloodType != "Não informado") "Tipo sanguíneo: ${profile?.bloodType}." else ""
        val allergies = profile?.allergies?.ifBlank { "nenhuma" } ?: "nenhuma"
        val notes = profile?.medicalNotes?.ifBlank { "sem observações" } ?: "sem observações"
        val gName = profile?.guardianName ?: "Responsável"
        val gPhone = profile?.guardianPhone ?: ""

        val speechText = "Atenção: Me chamo $name. $doc Sou $condition. $cid $blood Em caso de crise ou socorro, minhas instruções médicas são: $notes. Alergias: $allergies. Por favor, contate meu responsável $gName no telefone $gPhone."
        ttsManager.speak(speechText)
        showToast("Lendo crachá digital em voz alta...")
    }

    fun clearAlertLogs() {
        viewModelScope.launch {
            repository.clearLogs()
            if (currentUserId.isNotBlank()) {
                cloudSyncRepository?.clearAlertLogs(currentUserId)
            }
            showToast("Histórico de alertas limpo.")
        }
    }

    private fun sendWhatsAppToContacts(context: Context, text: String) {
        val contactList = contacts.value
        if (contactList.isNotEmpty()) {
            val primaryPhone = contactList.first().phone
            sendWhatsAppToNumber(context, primaryPhone, text)
        } else {
            sendWhatsAppToNumber(context, "", text)
        }
    }

    private fun sendWhatsAppToNumber(context: Context, phone: String, text: String) {
        val cleanPhone = phone.replace(Regex("[^0-9+]"), "")
        val encodedText = Uri.encode(text)
        val url = if (cleanPhone.isNotBlank()) {
            "https://api.whatsapp.com/send?phone=$cleanPhone&text=$encodedText"
        } else {
            "https://api.whatsapp.com/send?text=$encodedText"
        }

        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Não foi possível abrir o WhatsApp", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun dismissToast() {
        _toastMessage.value = null
    }

    fun openShareApkDialog() {
        _showShareApkDialog.value = true
    }

    fun closeShareApkDialog() {
        _showShareApkDialog.value = false
    }

    fun getApkInfo(): ApkInfo {
        return shareManager.getApkInfo()
    }

    fun shareApk() {
        viewModelScope.launch {
            try {
                _isPreparingApk.value = true
                vibrationManager.vibrateClick()
                val result = shareManager.prepareApkForSharing()
                _isPreparingApk.value = false
                result.onSuccess { apkFile ->
                    val shared = shareManager.shareApkFile(apkFile)
                    if (shared) {
                        showToast("Escolha onde enviar o APK (WhatsApp, Quick Share, etc.)")
                        ttsManager.speak("Instalador APK pronto para envio.")
                    } else {
                        showToast("Não foi possível iniciar o compartilhamento.")
                    }
                }.onFailure { error ->
                    Log.e("GuiaAlerta", "Erro ao preparar APK", error)
                    showToast("Erro ao preparar APK: ${error.localizedMessage}")
                }
            } catch (e: Exception) {
                _isPreparingApk.value = false
                Log.e("GuiaAlerta", "Erro no compartilhamento do APK", e)
                showToast("Erro ao compartilhar: ${e.localizedMessage}")
            }
        }
    }

    fun shareApkInstructions() {
        val ok = shareManager.shareInstallationInstructions()
        if (ok) {
            showToast("Compartilhando instruções de instalação...")
        }
    }

    fun notifyUser(msg: String) {
        showToast(msg)
    }

    class Factory(
        private val repository: GuiaAlertaRepository,
        private val ttsManager: TTSManager,
        private val vibrationManager: VibrationManager,
        private val locationManagerHelper: LocationManagerHelper,
        private val flashlightManager: FlashlightManager,
        private val sirenSoundManager: SirenSoundManager,
        private val audioRecorderManager: AudioRecorderManager,
        private val backupManager: BackupManager,
        private val apkShareManager: ApkShareManager? = null,
        private val cloudSyncRepository: CloudSyncRepository? = null,
        private val currentUserId: String = "",
        private val connectedEmail: String = ""
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GuiaAlertaViewModel(
                repository = repository,
                ttsManager = ttsManager,
                vibrationManager = vibrationManager,
                locationManagerHelper = locationManagerHelper,
                flashlightManager = flashlightManager,
                sirenSoundManager = sirenSoundManager,
                audioRecorderManager = audioRecorderManager,
                backupManager = backupManager,
                apkShareManager = apkShareManager,
                cloudSyncRepository = cloudSyncRepository,
                currentUserId = currentUserId,
                connectedEmail = connectedEmail
            ) as T
        }
    }
}
