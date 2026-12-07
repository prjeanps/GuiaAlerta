package com.example.manager

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class VibrationManager(context: Context) {

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vibratorManager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    private var currentIntensity: String = "strong"

    fun setIntensity(intensity: String) {
        currentIntensity = intensity
    }

    fun vibrateConfirmation() {
        vibratePattern(longArrayOf(0, 100, 50, 100), currentIntensity)
    }

    fun vibrateClick() {
        vibratePattern(longArrayOf(0, 60), currentIntensity)
    }

    fun vibrateAlert() {
        vibratePattern(longArrayOf(0, 250, 100, 250, 100, 400), currentIntensity)
    }

    fun vibrateForAction(actionNumber: Int) {
        val pattern = when (actionNumber) {
            1 -> longArrayOf(0, 150) // single pulse
            2 -> longArrayOf(0, 250, 100, 250, 100, 400) // urgent triple pulse
            3 -> longArrayOf(0, 100, 100, 100) // double pulse
            4 -> longArrayOf(0, 200, 100, 200) // audio pulse
            else -> longArrayOf(0, 100)
        }
        vibratePattern(pattern, currentIntensity)
    }

    fun vibratePattern(pattern: LongArray, intensity: String = currentIntensity) {
        if (intensity == "off" || vibrator == null || !vibrator.hasVibrator()) return

        val scaleFactor = when (intensity) {
            "light" -> 0.3f
            "medium" -> 0.6f
            else -> 1.0f
        }

        val scaledPattern = if (intensity == "light") {
            longArrayOf(0, 100)
        } else {
            pattern.map { (it * scaleFactor).toLong().coerceAtLeast(10L) }.toLongArray()
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = VibrationEffect.createWaveform(scaledPattern, -1)
            vibrator.vibrate(effect)
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(scaledPattern, -1)
        }
    }

    fun stop() {
        vibrator?.cancel()
    }
}
