package com.example.manager

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

class SirenSoundManager {

    private var audioTrack: AudioTrack? = null
    private var sirenJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    fun startSiren(tone: String = "siren") {
        stopSiren()
        sirenJob = scope.launch {
            try {
                val sampleRate = 22050
                val minBufferSize = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )

                audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBufferSize * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                audioTrack?.play()

                val buffer = ShortArray(1024)
                var phase = 0.0
                var currentFreq = 700.0
                var freqUp = true
                var cycleCounter = 0

                while (isActive) {
                    when (tone) {
                        "police" -> {
                            // Two-tone alternating
                            cycleCounter++
                            currentFreq = if ((cycleCounter / 12) % 2 == 0) 960.0 else 770.0
                        }
                        "whistle" -> {
                            // High pitch whistle pulse
                            cycleCounter++
                            val mod = (cycleCounter / 8) % 3
                            currentFreq = if (mod == 2) 0.0 else 2400.0
                        }
                        "sos" -> {
                            // High pitch beep
                            cycleCounter++
                            val mod = (cycleCounter / 10) % 2
                            currentFreq = if (mod == 0) 1200.0 else 0.0
                        }
                        else -> {
                            // Classic sweeping siren
                            if (freqUp) {
                                currentFreq += 18.0
                                if (currentFreq >= 1500.0) freqUp = false
                            } else {
                                currentFreq -= 18.0
                                if (currentFreq <= 700.0) freqUp = true
                            }
                        }
                    }

                    for (i in buffer.indices) {
                        if (currentFreq > 0.0) {
                            buffer[i] = (sin(phase) * Short.MAX_VALUE * 0.75).toInt().toShort()
                            phase += 2 * PI * currentFreq / sampleRate
                            if (phase > 2 * PI) {
                                phase -= 2 * PI
                            }
                        } else {
                            buffer[i] = 0
                        }
                    }

                    audioTrack?.write(buffer, 0, buffer.size)
                }
            } catch (e: Exception) {
                Log.e("SirenSoundManager", "Error playing siren: ${e.message}")
            } finally {
                cleanTrack()
            }
        }
    }

    fun stopSiren() {
        sirenJob?.cancel()
        sirenJob = null
        cleanTrack()
    }

    private fun cleanTrack() {
        try {
            audioTrack?.let {
                if (it.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    it.stop()
                }
                it.release()
            }
        } catch (e: Exception) {
            // ignore
        } finally {
            audioTrack = null
        }
    }
}
