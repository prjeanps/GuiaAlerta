package com.example.manager

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

class AudioRecorderManager(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.Main)
    private var timerJob: Job? = null
    private var mediaRecorder: MediaRecorder? = null
    private var currentFile: File? = null

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _recordingDurationSeconds = MutableStateFlow(0)
    val recordingDurationSeconds: StateFlow<Int> = _recordingDurationSeconds.asStateFlow()

    private val _amplitude = MutableStateFlow(0f)
    val amplitude: StateFlow<Float> = _amplitude.asStateFlow()

    private val _lastRecordedFile = MutableStateFlow<File?>(null)
    val lastRecordedFile: StateFlow<File?> = _lastRecordedFile.asStateFlow()

    fun hasRecordPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    @Synchronized
    fun startRecording(maxDurationSeconds: Int = 45, onAutoStop: (File) -> Unit = {}): Boolean {
        if (!hasRecordPermission()) {
            Log.e("AudioRecorderManager", "Record audio permission not granted")
            return false
        }

        if (_isRecording.value) {
            return false
        }

        try {
            val audioDir = context.cacheDir
            val newFile = File(audioDir, "audio_emergencia_${System.currentTimeMillis()}.m4a")
            currentFile = newFile

            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }

            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(128000)
                setAudioSamplingRate(44100)
                setOutputFile(newFile.absolutePath)
                prepare()
                start()
            }

            mediaRecorder = recorder
            _isRecording.value = true
            _recordingDurationSeconds.value = 0
            _amplitude.value = 0f

            timerJob?.cancel()
            timerJob = scope.launch {
                var secondsCounter = 0
                while (isActive && _isRecording.value) {
                    delay(100)
                    try {
                        val maxAmp = mediaRecorder?.maxAmplitude ?: 0
                        val normalized = (maxAmp / 32767f).coerceIn(0f, 1f)
                        _amplitude.value = normalized
                    } catch (_: Exception) {
                    }

                    // Increment second every 10 iterations (approx 1s)
                    secondsCounter++
                    if (secondsCounter % 10 == 0) {
                        val newSeconds = _recordingDurationSeconds.value + 1
                        _recordingDurationSeconds.value = newSeconds
                        if (newSeconds >= maxDurationSeconds) {
                            val finishedFile = stopRecording()
                            if (finishedFile != null) {
                                onAutoStop(finishedFile)
                            }
                            break
                        }
                    }
                }
            }

            return true
        } catch (e: Exception) {
            Log.e("AudioRecorderManager", "Error starting media recorder", e)
            cancelRecording()
            return false
        }
    }

    @Synchronized
    fun stopRecording(): File? {
        if (!_isRecording.value) return null

        _isRecording.value = false
        timerJob?.cancel()
        timerJob = null
        _amplitude.value = 0f

        try {
            mediaRecorder?.apply {
                try {
                    stop()
                } catch (e: Exception) {
                    Log.e("AudioRecorderManager", "Error calling recorder.stop()", e)
                }
                reset()
                release()
            }
        } catch (e: Exception) {
            Log.e("AudioRecorderManager", "Error releasing recorder", e)
        } finally {
            mediaRecorder = null
        }

        val file = currentFile
        if (file != null && file.exists() && file.length() > 0) {
            _lastRecordedFile.value = file
            return file
        }
        return null
    }

    @Synchronized
    fun cancelRecording() {
        _isRecording.value = false
        timerJob?.cancel()
        timerJob = null
        _amplitude.value = 0f
        _recordingDurationSeconds.value = 0

        try {
            mediaRecorder?.apply {
                try {
                    stop()
                } catch (_: Exception) {}
                reset()
                release()
            }
        } catch (_: Exception) {}
        mediaRecorder = null

        currentFile?.let {
            if (it.exists()) {
                it.delete()
            }
        }
        currentFile = null
    }
}
