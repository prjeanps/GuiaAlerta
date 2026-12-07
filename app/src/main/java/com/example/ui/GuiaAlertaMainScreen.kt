package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.activity.compose.BackHandler
import com.example.data.QuickPhrase
import com.example.ui.components.ActionButtonCard
import com.example.ui.components.ActiveAlertBanner
import com.example.ui.components.BottomNavBar
import com.example.ui.components.HeaderBar
import com.example.ui.components.UserStatusCard
import com.example.ui.dialogs.AccessPinPromptDialog
import com.example.ui.dialogs.AddPhraseDialog
import com.example.ui.dialogs.BackupRestoreDialog
import com.example.ui.dialogs.CalmingGuideModalDialog
import com.example.ui.dialogs.ConfigModalDialog
import com.example.ui.dialogs.EditIdCardModalDialog
import com.example.ui.dialogs.FullScreenPhraseDialog
import com.example.ui.dialogs.HelpModalDialog
import com.example.ui.dialogs.IdCardModalDialog
import com.example.ui.dialogs.ProfileModalDialog
import com.example.ui.dialogs.ShareApkModalDialog
import com.example.ui.dialogs.SirenToolModalDialog
import com.example.ui.tabs.EmergencyDialTabScreen
import com.example.ui.tabs.MedicalHistoryTabScreen
import com.example.ui.tabs.PhrasesTabScreen
import com.example.ui.tabs.SupportTabScreen
import com.example.ui.theme.ActionAmber
import com.example.ui.theme.ActionAmberDark
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.ActionBlueDark
import com.example.ui.theme.ActionEmerald
import com.example.ui.theme.ActionEmeraldDark
import com.example.ui.theme.ActionRed
import com.example.ui.theme.ActionRedDark
import com.example.ui.theme.SlateBackground
import kotlinx.coroutines.delay

@Composable
fun GuiaAlertaMainScreen(
    viewModel: GuiaAlertaViewModel,
    onSignOut: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val contacts by viewModel.contacts.collectAsStateWithLifecycle()
    val phrases by viewModel.phrases.collectAsStateWithLifecycle()
    val alertLogs by viewModel.alertLogs.collectAsStateWithLifecycle()

    val isRecordingAudio by viewModel.isRecordingAudio.collectAsStateWithLifecycle()
    val recordingDurationSeconds by viewModel.recordingDurationSeconds.collectAsStateWithLifecycle()
    val audioAmplitude by viewModel.audioAmplitude.collectAsStateWithLifecycle()

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val activeAlert by viewModel.activeAlert.collectAsStateWithLifecycle()
    val isFlashlightOn by viewModel.isFlashlightOn.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val gpsStatus by viewModel.gpsStatus.collectAsStateWithLifecycle()

    val showConfigDialog by viewModel.showConfigDialog.collectAsStateWithLifecycle()
    val showProfileDialog by viewModel.showProfileDialog.collectAsStateWithLifecycle()
    val showHelpDialog by viewModel.showHelpDialog.collectAsStateWithLifecycle()
    val showAddPhraseDialog by viewModel.showAddPhraseDialog.collectAsStateWithLifecycle()
    val selectedDisplayPhrase by viewModel.selectedDisplayPhrase.collectAsStateWithLifecycle()
    val showBackupDialog by viewModel.showBackupDialog.collectAsStateWithLifecycle()
    val localSnapshotInfo by viewModel.localSnapshotInfo.collectAsStateWithLifecycle()

    val showIdCardDialog by viewModel.showIdCardDialog.collectAsStateWithLifecycle()
    val showEditIdCardDialog by viewModel.showEditIdCardDialog.collectAsStateWithLifecycle()
    val showCalmingGuideDialog by viewModel.showCalmingGuideDialog.collectAsStateWithLifecycle()
    val showSirenToolDialog by viewModel.showSirenToolDialog.collectAsStateWithLifecycle()
    val isManualSirenPlaying by viewModel.isManualSirenPlaying.collectAsStateWithLifecycle()
    val showShareApkDialog by viewModel.showShareApkDialog.collectAsStateWithLifecycle()
    val isPreparingApk by viewModel.isPreparingApk.collectAsStateWithLifecycle()
    val syncStatus by viewModel.syncStatus.collectAsStateWithLifecycle()
    val showAccessPinDialog by viewModel.showAccessPinDialog.collectAsStateWithLifecycle()

    BackHandler(enabled = selectedTab != 0) {
        viewModel.selectTab(0)
    }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(3500)
            viewModel.dismissToast()
        }
    }

    val currentName = userProfile?.name ?: "Usuário GuiaAlerta"
    val currentCondition = userProfile?.condition ?: "Deficiência não informada"

    Scaffold(
        topBar = {
            HeaderBar(
                isFlashlightOn = isFlashlightOn,
                onToggleFlashlight = { viewModel.toggleManualFlashlight() },
                onOpenIdCard = { viewModel.openIdCardDialog() },
                onOpenCalmingGuide = { viewModel.openCalmingGuideDialog() },
                onOpenSirenTool = { viewModel.openSirenToolDialog() },
                onOpenConfig = { viewModel.openConfigDialog() },
                onOpenProfile = { viewModel.openProfileDialog() }
            )
        },
        bottomBar = {
            BottomNavBar(
                selectedTab = selectedTab,
                onTabSelected = { viewModel.selectTab(it) }
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(SlateBackground)
        ) {
            when (selectedTab) {
                0 -> {
                    // Home Principal Tab
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // User Status Card
                        UserStatusCard(
                            userName = currentName,
                            userCondition = currentCondition,
                            gpsStatus = gpsStatus,
                            syncEmail = viewModel.connectedEmail,
                            syncStatus = syncStatus
                        )

                        // Active Alert Banner
                        ActiveAlertBanner(
                            activeAlert = activeAlert,
                            onStopAlert = { viewModel.stopCurrentAlert() }
                        )

                        val buttonSize = userProfile?.buttonSize ?: "grid"
                        val buttonModel = userProfile?.buttonModel ?: "gradient"
                        val buttonShape = userProfile?.buttonShape ?: "rounded"
                        val formattedTime = String.format(
                            java.util.Locale.US,
                            "%02d:%02d",
                            recordingDurationSeconds / 60,
                            recordingDurationSeconds % 60
                        )

                        // Button Layout / Size Selector Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "AÇÕES PRINCIPAIS",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF64748B),
                                letterSpacing = 0.8.sp
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = buttonSize == "grid",
                                    onClick = { viewModel.setButtonSize("grid") },
                                    label = { Text("Grade 2x2", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.GridView,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                )

                                FilterChip(
                                    selected = buttonSize == "standard",
                                    onClick = { viewModel.setButtonSize("standard") },
                                    label = { Text("Lista", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.ViewList,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                )

                                FilterChip(
                                    selected = buttonSize == "large",
                                    onClick = { viewModel.setButtonSize("large") },
                                    label = { Text("Grande", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                                )
                            }
                        }

                        // Four Main Accessibility Action Cards
                        if (buttonSize == "grid") {
                            // 2x2 Grid: Compact cards that fit on the phone screen without excessive scrolling
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    // Action 1: Localização
                                    ActionButtonCard(
                                        shortcutLabel = "Vol (+)",
                                        title = "1. Localização",
                                        subtitle = "Enviar GPS por WhatsApp",
                                        badgeText = "Localizar",
                                        icon = Icons.Default.LocationOn,
                                        gradientColors = listOf(ActionBlue, ActionBlueDark),
                                        onClick = { viewModel.triggerAction(1, context) },
                                        testTag = "btn_action_location",
                                        buttonSize = "grid",
                                        buttonModel = buttonModel,
                                        buttonShape = buttonShape,
                                        modifier = Modifier.weight(1f)
                                    )

                                    // Action 2: Socorro (SOS)
                                    ActionButtonCard(
                                        shortcutLabel = "Vol (-)",
                                        title = "2. SOS Alerta",
                                        subtitle = "Sirene, Luz e WhatsApp",
                                        badgeText = "SOS Urgente",
                                        icon = Icons.Default.Warning,
                                        gradientColors = listOf(ActionRed, ActionRedDark),
                                        onClick = { viewModel.triggerAction(2, context) },
                                        testTag = "btn_action_sos",
                                        buttonSize = "grid",
                                        buttonModel = buttonModel,
                                        buttonShape = buttonShape,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    // Action 3: Travessia
                                    ActionButtonCard(
                                        shortcutLabel = "Agitar",
                                        title = "3. Travessia",
                                        subtitle = "Sinal sonoro e luz",
                                        badgeText = "Sinalizar",
                                        icon = Icons.Default.DirectionsWalk,
                                        gradientColors = listOf(ActionEmerald, ActionEmeraldDark),
                                        onClick = { viewModel.triggerAction(3, context) },
                                        testTag = "btn_action_crossing",
                                        buttonSize = "grid",
                                        buttonModel = buttonModel,
                                        buttonShape = buttonShape,
                                        modifier = Modifier.weight(1f)
                                    )

                                    // Action 4: Áudio de Emergência
                                    ActionButtonCard(
                                        shortcutLabel = if (isRecordingAudio) "Gravando..." else "Microfone",
                                        title = "4. Áudio SOS",
                                        subtitle = if (isRecordingAudio) "Toque p/ enviar" else "Gravar e enviar áudio",
                                        badgeText = if (isRecordingAudio) "🔴 $formattedTime" else "Gravar",
                                        icon = Icons.Default.Mic,
                                        gradientColors = listOf(ActionAmber, ActionAmberDark),
                                        onClick = { viewModel.triggerAction(4, context) },
                                        testTag = "btn_action_audio",
                                        isRecording = isRecordingAudio,
                                        audioAmplitude = audioAmplitude,
                                        buttonSize = "grid",
                                        buttonModel = buttonModel,
                                        buttonShape = buttonShape,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        } else {
                            // List Layout (compact, standard or large)
                            Column(verticalArrangement = Arrangement.spacedBy(if (buttonSize == "large") 14.dp else 10.dp)) {
                                // Action 1: Localização
                                ActionButtonCard(
                                    shortcutLabel = "Atalho Vol (+)",
                                    title = "1. Localização Atual",
                                    subtitle = "Enviar coordenadas GPS e status via WhatsApp",
                                    badgeText = "Executar",
                                    icon = Icons.Default.LocationOn,
                                    gradientColors = listOf(ActionBlue, ActionBlueDark),
                                    onClick = { viewModel.triggerAction(1, context) },
                                    testTag = "btn_action_location",
                                    buttonSize = buttonSize,
                                    buttonModel = buttonModel,
                                    buttonShape = buttonShape
                                )

                                // Action 2: Socorro (SOS)
                                ActionButtonCard(
                                    shortcutLabel = "Atalho Vol (-)",
                                    title = "2. Pedido de Socorro (SOS)",
                                    subtitle = "Alerta máximo com sirene sonora, luz estroboscópica e WhatsApp",
                                    badgeText = "SOS Urgente",
                                    icon = Icons.Default.Warning,
                                    gradientColors = listOf(ActionRed, ActionRedDark),
                                    onClick = { viewModel.triggerAction(2, context) },
                                    testTag = "btn_action_sos",
                                    buttonSize = buttonSize,
                                    buttonModel = buttonModel,
                                    buttonShape = buttonShape
                                )

                                // Action 3: Travessia
                                ActionButtonCard(
                                    shortcutLabel = "Atalho Agitar / Movimento",
                                    title = "3. Aviso de Travessia",
                                    subtitle = "Sinalização acústica e luminosa para pedestres e veículos",
                                    badgeText = "Sinalizar",
                                    icon = Icons.Default.DirectionsWalk,
                                    gradientColors = listOf(ActionEmerald, ActionEmeraldDark),
                                    onClick = { viewModel.triggerAction(3, context) },
                                    testTag = "btn_action_crossing",
                                    buttonSize = buttonSize,
                                    buttonModel = buttonModel,
                                    buttonShape = buttonShape
                                )

                                // Action 4: Áudio de Emergência (Gravação e Envio Automático)
                                ActionButtonCard(
                                    shortcutLabel = if (isRecordingAudio) "Gravando Agora..." else "Toque Único / Microfone",
                                    title = "4. Áudio de Emergência",
                                    subtitle = if (isRecordingAudio) {
                                        "Gravando voz... Fale agora e toque para finalizar e enviar ao contato"
                                    } else {
                                        "Gravar nota de voz e enviar automaticamente para o contato cadastrado"
                                    },
                                    badgeText = if (isRecordingAudio) "🔴 $formattedTime (Enviar)" else "Gravar Áudio",
                                    icon = Icons.Default.Mic,
                                    gradientColors = listOf(ActionAmber, ActionAmberDark),
                                    onClick = { viewModel.triggerAction(4, context) },
                                    testTag = "btn_action_audio",
                                    isRecording = isRecordingAudio,
                                    audioAmplitude = audioAmplitude,
                                    buttonSize = buttonSize,
                                    buttonModel = buttonModel,
                                    buttonShape = buttonShape
                                )
                            }
                        }
                    }
                }
                1 -> {
                    // AAC Phrases Tab
                    PhrasesTabScreen(
                        phrases = phrases,
                        onSpeakPhrase = { viewModel.speakPhrase(it) },
                        onShowFullScreen = { viewModel.showDisplayPhrase(it) },
                        onSpeakCustomText = { viewModel.speakDirectText(it) },
                        onShowCustomFullScreen = { text ->
                            viewModel.showDisplayPhrase(
                                QuickPhrase(
                                    category = "Comunicação",
                                    title = text,
                                    spokenText = text,
                                    isCustom = true
                                )
                            )
                        },
                        onOpenAddPhrase = { viewModel.openAddPhraseDialog() },
                        onDeletePhrase = { viewModel.deletePhrase(it) }
                    )
                }
                2 -> {
                    // Emergency Dial Tab
                    EmergencyDialTabScreen(
                        contacts = contacts,
                        guardianName = userProfile?.guardianName ?: "",
                        guardianPhone = userProfile?.guardianPhone ?: "",
                        onCallNumber = { viewModel.callEmergencyPhone(context, it) },
                        onOpenSirenTool = { viewModel.openSirenToolDialog() },
                        onOpenIdCard = { viewModel.openIdCardDialog() },
                        onShareGpsLocation = { viewModel.triggerAction(1, context) }
                    )
                }
                3 -> {
                    // Medical ICE & History Tab
                    MedicalHistoryTabScreen(
                        userProfile = userProfile,
                        alertLogs = alertLogs,
                        onEditProfile = { viewModel.openProfileDialog() },
                        onOpenIdCard = { viewModel.openIdCardDialog() },
                        onOpenCalmingGuide = { viewModel.openCalmingGuideDialog() },
                        onOpenBackup = { viewModel.openBackupDialog() },
                        onOpenShareApk = { viewModel.openShareApkDialog() },
                        onClearLogs = { viewModel.clearAlertLogs() }
                    )
                }
                4 -> {
                    // Support / Voluntary PIX Contribution Tab
                    SupportTabScreen(
                        onNotify = { msg -> viewModel.notifyUser(msg) }
                    )
                }
            }

            // Toast Notification Banner
            AnimatedVisibility(
                visible = toastMessage != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(start = 24.dp, top = 12.dp, end = 24.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF0F172A).copy(alpha = 0.95f),
                    shadowElevation = 8.dp
                ) {
                    Text(
                        text = toastMessage ?: "",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }

    // Dialogs
    if (showConfigDialog) {
        ConfigModalDialog(
            userProfile = userProfile,
            onSaveConfig = { condition, volume, vibration, highContrast, flashlight, siren, bSize, bModel, bShape ->
                viewModel.saveConfig(condition, volume, vibration, highContrast, flashlight, siren, bSize, bModel, bShape)
            },
            onTestSpeech = { viewModel.testSpeech() },
            onOpenBackup = { viewModel.openBackupDialog() },
            onOpenEditIdCard = { viewModel.openEditIdCardDialog() },
            onOpenShareApk = { viewModel.openShareApkDialog() },
            connectedEmail = viewModel.connectedEmail,
            syncStatus = syncStatus,
            hasAccessPin = !userProfile?.accessPinHash.isNullOrBlank(),
            onSaveAccessPin = { pin -> viewModel.saveAccessPin(pin) },
            onSignOut = onSignOut,
            onDismiss = { viewModel.closeConfigDialog() }
        )
    }

    if (showAccessPinDialog) {
        AccessPinPromptDialog(
            onVerifyPin = { pin -> viewModel.verifyAccessPin(pin) },
            onUnlockSuccess = { viewModel.unlockProtectedAction() },
            onDismiss = { viewModel.closeAccessPinDialog() }
        )
    }

    if (showProfileDialog) {
        ProfileModalDialog(
            userProfile = userProfile,
            contacts = contacts,
            onSaveProfile = { name, notes, bType, allergies, gName, gPhone ->
                viewModel.saveProfile(name, notes, bType, allergies, gName, gPhone)
            },
            onAddContact = { name, phone -> viewModel.addContact(name, phone) },
            onRemoveContact = { contact -> viewModel.removeContact(contact) },
            onDismiss = { viewModel.closeProfileDialog() }
        )
    }

    if (showAddPhraseDialog) {
        AddPhraseDialog(
            onAddPhrase = { cat, title, text ->
                viewModel.addCustomPhrase(cat, title, text)
            },
            onDismiss = { viewModel.closeAddPhraseDialog() }
        )
    }

    selectedDisplayPhrase?.let { phrase ->
        FullScreenPhraseDialog(
            phrase = phrase,
            onSpeak = { viewModel.speakPhrase(phrase) },
            onDismiss = { viewModel.closeDisplayPhrase() }
        )
    }

    if (showHelpDialog) {
        HelpModalDialog(
            onDismiss = { viewModel.closeHelpDialog() }
        )
    }

    if (showBackupDialog) {
        BackupRestoreDialog(
            userProfile = userProfile,
            contacts = contacts,
            phrases = phrases,
            alertLogs = alertLogs,
            localSnapshotInfo = localSnapshotInfo,
            onExportAndShare = { viewModel.exportAndShareBackup() },
            onCreateLocalSnapshot = { viewModel.createLocalSnapshot() },
            onRestoreJsonString = { viewModel.restoreFromJsonString(it) },
            onRestoreFromUri = { viewModel.restoreFromUri(it) },
            onRestoreFromLocalSnapshot = { viewModel.restoreFromLocalSnapshot() },
            onDismiss = { viewModel.closeBackupDialog() }
        )
    }

    if (showIdCardDialog) {
        IdCardModalDialog(
            userProfile = userProfile,
            onSpeakCard = { viewModel.speakIdCardAloud() },
            onOpenConfigureCard = { viewModel.openEditIdCardDialog() },
            onDismiss = { viewModel.closeIdCardDialog() }
        )
    }

    if (showEditIdCardDialog) {
        EditIdCardModalDialog(
            userProfile = userProfile,
            onSaveIdCard = { name, cond, doc, birth, cid, blood, allergies, notes, gName, gPhone, theme, sym ->
                viewModel.saveIdCardConfig(name, cond, doc, birth, cid, blood, allergies, notes, gName, gPhone, theme, sym)
            },
            onDismiss = { viewModel.closeEditIdCardDialog() }
        )
    }

    if (showCalmingGuideDialog) {
        CalmingGuideModalDialog(
            onDismiss = { viewModel.closeCalmingGuideDialog() }
        )
    }

    if (showSirenToolDialog) {
        SirenToolModalDialog(
            isPlayingSiren = isManualSirenPlaying,
            onStartSiren = { tone -> viewModel.startManualSiren(tone) },
            onStopSiren = { viewModel.stopManualSiren() },
            isFlashlightOn = isFlashlightOn,
            onToggleFlashlight = { viewModel.toggleManualFlashlight() },
            onDismiss = { viewModel.closeSirenToolDialog() }
        )
    }

    if (showShareApkDialog) {
        ShareApkModalDialog(
            apkInfo = viewModel.getApkInfo(),
            isPreparing = isPreparingApk,
            onShareApk = { viewModel.shareApk() },
            onShareInstructions = { viewModel.shareApkInstructions() },
            onDismiss = { viewModel.closeShareApkDialog() }
        )
    }
}
