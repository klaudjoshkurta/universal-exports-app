package com.klaudjoshkurta.qlabs.core.security.hardware

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.*
import javax.inject.Inject
import javax.inject.Singleton

enum class FlashlightMode {
    OFF, STEADY, STROBE, SOS
}

interface FlashlightController {
    val isSupported: Boolean
    fun setMode(mode: FlashlightMode, frequencyHz: Float = 10f)
    fun release()
}

@Singleton
class AndroidFlashlightController @Inject constructor(
    @ApplicationContext private val context: Context
) : FlashlightController {

    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    private val cameraId: String? by lazy {
        try {
            cameraManager?.cameraIdList?.firstOrNull { id ->
                val characteristics = cameraManager.getCameraCharacteristics(id)
                characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        } catch (_: Exception) {
            null
        }
    }

    override val isSupported: Boolean
        get() = cameraId != null

    private var job: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    override fun setMode(mode: FlashlightMode, frequencyHz: Float) {
        stopJob()
        when (mode) {
            FlashlightMode.OFF -> setTorch(false)
            FlashlightMode.STEADY -> setTorch(true)
            FlashlightMode.STROBE -> startStrobe(frequencyHz)
            FlashlightMode.SOS -> startSos()
        }
    }

    override fun release() {
        stopJob()
        setTorch(false)
        scope.cancel()
    }

    private fun setTorch(on: Boolean) {
        try {
            cameraId?.let { id ->
                cameraManager?.setTorchMode(id, on)
            }
        } catch (_: Exception) {
            // Ignore if hardware unavailable
        }
    }

    private fun stopJob() {
        job?.cancel()
        job = null
    }

    private fun startStrobe(frequencyHz: Float) {
        val freq = frequencyHz.coerceIn(1f, 30f)
        val intervalMs = (1000f / (freq * 2f)).toLong().coerceAtLeast(20L)
        job = scope.launch {
            var on = false
            while (isActive) {
                on = !on
                setTorch(on)
                delay(intervalMs)
            }
        }
    }

    private fun startSos() {
        val dot = 200L
        val dash = 600L
        val symbolGap = 200L
        val letterGap = 600L
        val wordGap = 1400L

        val signals = listOf(
            // S: . . .
            true to dot, false to symbolGap,
            true to dot, false to symbolGap,
            true to dot, false to letterGap,
            // O: - - -
            true to dash, false to symbolGap,
            true to dash, false to symbolGap,
            true to dash, false to letterGap,
            // S: . . .
            true to dot, false to symbolGap,
            true to dot, false to symbolGap,
            true to dot, false to wordGap
        )

        job = scope.launch {
            while (isActive) {
                for ((on, duration) in signals) {
                    setTorch(on)
                    delay(duration)
                }
            }
        }
    }
}
