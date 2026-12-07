package com.example.manager

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

class TTSManager(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isInitialized = false

    var volume: Float = 1.0f

    init {
        try {
            tts = TextToSpeech(context.applicationContext, this)
        } catch (e: Exception) {
            Log.e("TTSManager", "Error initializing TextToSpeech", e)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("pt", "BR"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e("TTSManager", "Portuguese pt-BR language missing or not supported")
                tts?.language = Locale.getDefault()
            }
            isInitialized = true
        } else {
            Log.e("TTSManager", "TextToSpeech initialization failed with status $status")
        }
    }

    fun speak(text: String, urgent: Boolean = false) {
        if (!isInitialized || tts == null) return

        tts?.stop()

        val params = android.os.Bundle()
        params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume)

        tts?.setSpeechRate(if (urgent) 1.15f else 1.0f)
        tts?.setPitch(if (urgent) 1.25f else 1.0f)

        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, params, "guia_alerta_utterance")
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
