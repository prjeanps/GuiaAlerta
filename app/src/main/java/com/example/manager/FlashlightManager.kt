package com.example.manager

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class FlashlightManager(private val context: Context) {

    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    private var cameraId: String? = null
    private var isTorchOn = false
    private var strobeJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    init {
        try {
            val list = cameraManager?.cameraIdList ?: emptyArray()
            for (id in list) {
                val characteristics = cameraManager?.getCameraCharacteristics(id)
                val hasFlash = characteristics?.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val facing = characteristics?.get(CameraCharacteristics.LENS_FACING)
                if (hasFlash && facing == CameraCharacteristics.LENS_FACING_BACK) {
                    cameraId = id
                    break
                }
            }
            if (cameraId == null && list.isNotEmpty()) {
                cameraId = list.firstOrNull()
            }
        } catch (e: Exception) {
            Log.e("FlashlightManager", "Error initializing flashlight: ${e.message}")
        }
    }

    fun isFlashlightAvailable(): Boolean = cameraId != null

    fun setTorch(on: Boolean) {
        stopStrobe()
        val id = cameraId ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                cameraManager?.setTorchMode(id, on)
                isTorchOn = on
            }
        } catch (e: Exception) {
            Log.e("FlashlightManager", "Failed to set torch mode: ${e.message}")
        }
    }

    fun toggleTorch(): Boolean {
        val next = !isTorchOn
        setTorch(next)
        return isTorchOn
    }

    fun startStrobe(intervalMs: Long = 180L, durationMillis: Long? = null) {
        val id = cameraId ?: return
        stopStrobe()
        strobeJob = scope.launch {
            val startTime = System.currentTimeMillis()
            var state = false
            try {
                while (isActive) {
                    if (durationMillis != null && (System.currentTimeMillis() - startTime) >= durationMillis) {
                        break
                    }
                    state = !state
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        try {
                            cameraManager?.setTorchMode(id, state)
                        } catch (e: Exception) {
                            // ignore transient busy
                        }
                    }
                    delay(intervalMs)
                }
            } finally {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    try {
                        cameraManager?.setTorchMode(id, false)
                    } catch (e: Exception) {
                        // ignore
                    }
                }
                isTorchOn = false
            }
        }
    }

    fun stopStrobe() {
        strobeJob?.cancel()
        strobeJob = null
        val id = cameraId ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                cameraManager?.setTorchMode(id, false)
            } catch (e: Exception) {
                // ignore
            }
        }
        isTorchOn = false
    }

    fun stopAll() {
        stopStrobe()
    }
}
