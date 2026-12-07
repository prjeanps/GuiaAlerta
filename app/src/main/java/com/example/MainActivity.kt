package com.example

import android.Manifest
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.CloudSyncRepository
import com.example.data.GuiaAlertaDatabase
import com.example.data.GuiaAlertaRepository
import com.example.manager.ApkShareManager
import com.example.manager.AudioRecorderManager
import com.example.manager.BackupManager
import com.example.manager.FlashlightManager
import com.example.manager.LocationManagerHelper
import com.example.manager.ShakeDetector
import com.example.manager.SirenSoundManager
import com.example.manager.TTSManager
import com.example.manager.VibrationManager
import com.example.ui.GuiaAlertaMainScreen
import com.example.ui.GuiaAlertaViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.auth.authStateFlow
import com.example.ui.auth.signOutUser
import com.example.ui.theme.GuiaAlertaTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {

    private lateinit var ttsManager: TTSManager
    private lateinit var vibrationManager: VibrationManager
    private lateinit var locationManagerHelper: LocationManagerHelper
    private lateinit var flashlightManager: FlashlightManager
    private lateinit var sirenSoundManager: SirenSoundManager
    private lateinit var shakeDetector: ShakeDetector
    private lateinit var audioRecorderManager: AudioRecorderManager
    private lateinit var backupManager: BackupManager
    private lateinit var apkShareManager: ApkShareManager
    private lateinit var repository: GuiaAlertaRepository
    private lateinit var cloudSyncRepository: CloudSyncRepository
    private var activeViewModel: GuiaAlertaViewModel? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {
            if (::locationManagerHelper.isInitialized) {
                locationManagerHelper.startLocationUpdates()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        try {
            ttsManager = TTSManager(this)
            vibrationManager = VibrationManager(this)
            locationManagerHelper = LocationManagerHelper(this)
            flashlightManager = FlashlightManager(this)
            sirenSoundManager = SirenSoundManager()
            audioRecorderManager = AudioRecorderManager(this)
            backupManager = BackupManager(this)
            apkShareManager = ApkShareManager(this)

            val database = GuiaAlertaDatabase.getDatabase(applicationContext)
            repository = GuiaAlertaRepository(
                database.contactDao(),
                database.userProfileDao(),
                database.quickPhraseDao(),
                database.alertEventLogDao()
            )

            val firestoreDb = FirebaseFirestore.getInstance(
                getString(R.string.firestore_database_id)
            )
            cloudSyncRepository = CloudSyncRepository(firestoreDb, Firebase.auth)

            shakeDetector = ShakeDetector(this) {
                val vm = activeViewModel ?: return@ShakeDetector
                if (vm.activeAlert.value != null || vm.isRecordingAudio.value) {
                    vm.stopCurrentAlert()
                } else {
                    vm.triggerAction(3, this)
                }
            }

            checkRequiredPermissions()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        setContent {
            GuiaAlertaTheme {
                val currentUser by Firebase.auth.authStateFlow()
                    .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)
                val context = LocalContext.current
                val scope = rememberCoroutineScope()
                val credentialManager = remember(context) { CredentialManager.create(context) }

                LaunchedEffect(Unit) {
                    attemptAutoSignIn(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {},
                        onUnauthenticated = {},
                        scope = scope
                    )
                }

                val user = currentUser
                if (user == null) {
                    activeViewModel = null
                    AuthScreen(onAuthSuccess = {})
                } else if (::repository.isInitialized && ::cloudSyncRepository.isInitialized) {
                    key(user.uid) {
                        val factory = remember(user.uid) {
                            GuiaAlertaViewModel.Factory(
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
                                currentUserId = user.uid,
                                connectedEmail = user.email.orEmpty()
                            )
                        }
                        val vm: GuiaAlertaViewModel = viewModel(key = user.uid, factory = factory)

                        DisposableEffect(vm) {
                            activeViewModel = vm
                            onDispose {
                                if (activeViewModel === vm) {
                                    activeViewModel = null
                                }
                            }
                        }

                        GuiaAlertaMainScreen(
                            viewModel = vm,
                            onSignOut = {
                                signOutUser(
                                    credentialManager = credentialManager,
                                    scope = scope
                                )
                            }
                        )
                    }
                }
            }
        }
    }

    private fun checkRequiredPermissions() {
        val permissionsToRequest = mutableListOf<String>()
        if (::locationManagerHelper.isInitialized && !locationManagerHelper.hasLocationPermission()) {
            permissionsToRequest.add(Manifest.permission.ACCESS_FINE_LOCATION)
            permissionsToRequest.add(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
        if (::audioRecorderManager.isInitialized && !audioRecorderManager.hasRecordPermission()) {
            permissionsToRequest.add(Manifest.permission.RECORD_AUDIO)
        }

        if (permissionsToRequest.isNotEmpty()) {
            requestPermissionLauncher.launch(permissionsToRequest.toTypedArray())
        }
    }

    override fun onResume() {
        super.onResume()
        if (::shakeDetector.isInitialized) {
            shakeDetector.start()
        }
        if (::locationManagerHelper.isInitialized && locationManagerHelper.hasLocationPermission()) {
            locationManagerHelper.startLocationUpdates()
        }
    }

    override fun onPause() {
        super.onPause()
        if (::shakeDetector.isInitialized) {
            shakeDetector.stop()
        }
        if (::locationManagerHelper.isInitialized) {
            locationManagerHelper.stopLocationUpdates()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::ttsManager.isInitialized) ttsManager.shutdown()
        if (::vibrationManager.isInitialized) vibrationManager.stop()
        if (::sirenSoundManager.isInitialized) sirenSoundManager.stopSiren()
        if (::flashlightManager.isInitialized) flashlightManager.stopAll()
        if (::audioRecorderManager.isInitialized) audioRecorderManager.cancelRecording()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        val vm = activeViewModel ?: return super.onKeyDown(keyCode, event)
        return when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP -> {
                if (vm.activeAlert.value != null || vm.isRecordingAudio.value) {
                    vm.stopCurrentAlert()
                } else {
                    vm.triggerAction(1, this)
                }
                true
            }
            KeyEvent.KEYCODE_VOLUME_DOWN -> {
                if (vm.activeAlert.value != null || vm.isRecordingAudio.value) {
                    vm.stopCurrentAlert()
                } else {
                    vm.triggerAction(2, this)
                }
                true
            }
            else -> super.onKeyDown(keyCode, event)
        }
    }
}
