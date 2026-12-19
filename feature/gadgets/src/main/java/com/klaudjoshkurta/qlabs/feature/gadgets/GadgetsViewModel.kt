package com.klaudjoshkurta.qlabs.feature.gadgets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.klaudjoshkurta.qlabs.core.security.hardware.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GadgetsViewModel @Inject constructor(
    private val sensorManagerWrapper: SensorManagerWrapper,
    private val flashlightController: FlashlightController,
    private val vibratorController: VibratorController
) : ViewModel() {

    val compassHeading: StateFlow<Float> = sensorManagerWrapper.compassHeading
    val spiritLevelData: StateFlow<SpiritLevelData> = sensorManagerWrapper.spiritLevelData

    val isFlashlightSupported: Boolean = flashlightController.isSupported

    private val _flashlightMode = MutableStateFlow(FlashlightMode.OFF)
    val flashlightMode: StateFlow<FlashlightMode> = _flashlightMode.asStateFlow()

    private val _strobeFrequency = MutableStateFlow(10f)
    val strobeFrequency: StateFlow<Float> = _strobeFrequency.asStateFlow()

    private val _morseInput = MutableStateFlow("")
    val morseInput: StateFlow<String> = _morseInput.asStateFlow()

    private val _isMorsePlaying = MutableStateFlow(false)
    val isMorsePlaying: StateFlow<Boolean> = _isMorsePlaying.asStateFlow()

    private var morseJob: Job? = null

    init {
        sensorManagerWrapper.startSensors()
    }

    fun setFlashlightMode(mode: FlashlightMode, freq: Float = _strobeFrequency.value) {
        _flashlightMode.value = mode
        _strobeFrequency.value = freq
        flashlightController.setMode(mode, freq)
    }

    fun setStrobeFrequency(freq: Float) {
        _strobeFrequency.value = freq
        if (_flashlightMode.value == FlashlightMode.STROBE) {
            flashlightController.setMode(FlashlightMode.STROBE, freq)
        }
    }

    fun updateMorseInput(text: String) {
        _morseInput.value = text
    }

    fun translateAndPlayMorse(text: String) {
        if (_isMorsePlaying.value) {
            stopMorse()
            return
        }
        val morseMap = mapOf(
            'A' to ".-", 'B' to "-...", 'C' to "-.-.", 'D' to "-..", 'E' to ".", 'F' to "..-.",
            'G' to "--.", 'H' to "....", 'I' to "..", 'J' to ".---", 'K' to "-.-", 'L' to ".-..",
            'M' to "--", 'N' to "-.", 'O' to "---", 'P' to ".--.", 'Q' to "--.-", 'R' to ".-.",
            'S' to "...", 'T' to "-", 'U' to "..-", 'V' to "...-", 'W' to ".--", 'X' to "-..-",
            'Y' to "-.--", 'Z' to "--..", '1' to ".----", '2' to "..---", '3' to "...--",
            '4' to "....-", '5' to ".....", '6' to "-....", '7' to "--...", '8' to "---..",
            '9' to "----.", '0' to "-----", ' ' to "/"
        )

        val normalized = text.uppercase()
        val dotDuration = 150L
        val dashDuration = 450L
        val symbolPause = 150L
        val letterPause = 450L
        val wordPause = 900L

        _isMorsePlaying.value = true
        morseJob = viewModelScope.launch {
            try {
                for (char in normalized) {
                    if (!currentCoroutineContext().isActive) break
                    if (char == ' ') {
                        delay(wordPause)
                        continue
                    }
                    val code = morseMap[char] ?: continue
                    for (symbol in code) {
                        if (!currentCoroutineContext().isActive) break
                        val duration = if (symbol == '.') dotDuration else dashDuration
                        flashlightController.setMode(FlashlightMode.STEADY)
                        vibratorController.vibrate(duration)
                        delay(duration)
                        flashlightController.setMode(FlashlightMode.OFF)
                        delay(symbolPause)
                    }
                    delay(letterPause)
                }
            } finally {
                flashlightController.setMode(FlashlightMode.OFF)
                vibratorController.cancel()
                _isMorsePlaying.value = false
            }
        }
    }

    fun stopMorse() {
        morseJob?.cancel()
        morseJob = null
        flashlightController.setMode(FlashlightMode.OFF)
        vibratorController.cancel()
        _isMorsePlaying.value = false
    }

    override fun onCleared() {
        super.onCleared()
        sensorManagerWrapper.stopSensors()
        flashlightController.release()
        vibratorController.cancel()
    }
}
