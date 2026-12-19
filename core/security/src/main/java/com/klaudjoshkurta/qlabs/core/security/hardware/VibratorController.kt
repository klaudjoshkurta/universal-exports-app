package com.klaudjoshkurta.qlabs.core.security.hardware

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

interface VibratorController {
    fun vibrate(milliseconds: Long)
    fun vibratePattern(pattern: LongArray, repeat: Int = -1)
    fun cancel()
}

@Singleton
class AndroidVibratorController @Inject constructor(
    @ApplicationContext private val context: Context
) : VibratorController {

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vibratorManager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    @SuppressLint("MissingPermission")
    override fun vibrate(milliseconds: Long) {
        try {
            vibrator?.vibrate(VibrationEffect.createOneShot(milliseconds, VibrationEffect.DEFAULT_AMPLITUDE))
        } catch (_: Exception) {
            // Ignore if vibration unavailable
        }
    }

    @SuppressLint("MissingPermission")
    override fun vibratePattern(pattern: LongArray, repeat: Int) {
        try {
            vibrator?.vibrate(VibrationEffect.createWaveform(pattern, repeat))
        } catch (_: Exception) {
            // Ignore
        }
    }

    @SuppressLint("MissingPermission")
    override fun cancel() {
        try {
            vibrator?.cancel()
        } catch (_: Exception) {
            // Ignore
        }
    }
}
