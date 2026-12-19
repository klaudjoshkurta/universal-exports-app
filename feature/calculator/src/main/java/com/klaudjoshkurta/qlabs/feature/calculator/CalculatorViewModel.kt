package com.klaudjoshkurta.qlabs.feature.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.klaudjoshkurta.qlabs.core.security.SecurityPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface CalculatorEvent {
    data class OnNumber(val number: String) : CalculatorEvent
    data class OnOperator(val operator: String) : CalculatorEvent
    data object OnDecimal : CalculatorEvent
    data object OnClear : CalculatorEvent
    data object OnDelete : CalculatorEvent
    data object OnEquals : CalculatorEvent
    data object OnLongEquals : CalculatorEvent
}

sealed interface CalculatorNavigation {
    data object None : CalculatorNavigation
    data object TriggerBiometric : CalculatorNavigation
    data object TriggerDuress : CalculatorNavigation
}

@HiltViewModel
class CalculatorViewModel @Inject constructor(
    private val securityPreferences: SecurityPreferences
) : ViewModel() {

    private val _displayValue = MutableStateFlow("0")
    val displayValue: StateFlow<String> = _displayValue.asStateFlow()

    private val _navigation = MutableStateFlow<CalculatorNavigation>(CalculatorNavigation.None)
    val navigation: StateFlow<CalculatorNavigation> = _navigation.asStateFlow()

    private var lastWasOperator = false

    fun onEvent(event: CalculatorEvent) {
        when (event) {
            is CalculatorEvent.OnNumber -> {
                if (_displayValue.value == "0") {
                    if (event.number == "0") {
                        _displayValue.value = "00"
                    } else {
                        _displayValue.value = event.number
                    }
                } else if (_displayValue.value == "00") {
                    if (event.number == "0") {
                        _displayValue.value = "00"
                    } else {
                        _displayValue.value += event.number
                    }
                } else {
                    _displayValue.value += event.number
                }
                lastWasOperator = false
            }
            is CalculatorEvent.OnOperator -> {
                _displayValue.value += " ${event.operator} "
                lastWasOperator = true
            }
            CalculatorEvent.OnDecimal -> {
                if (!_displayValue.value.contains(".")) {
                    _displayValue.value += "."
                }
            }
            CalculatorEvent.OnClear -> {
                _displayValue.value = "0"
                lastWasOperator = false
            }
            CalculatorEvent.OnDelete -> {
                if (_displayValue.value.length > 1) {
                    _displayValue.value = _displayValue.value.dropLast(1)
                } else {
                    _displayValue.value = "0"
                }
            }
            CalculatorEvent.OnEquals -> {
                try {
                    val result = evaluateExpression(_displayValue.value)
                    _displayValue.value = if (result % 1.0 == 0.0) {
                        result.toLong().toString()
                    } else {
                        result.toString()
                    }
                } catch (e: Exception) {
                    _displayValue.value = "Error"
                }
            }
            CalculatorEvent.OnLongEquals -> {
                val inputToTest = _displayValue.value.trim().replace(" ", "")
                viewModelScope.launch {
                    val agentPin = securityPreferences.agentPin.first()
                    val duressPin = securityPreferences.duressPin.first()

                    if (inputToTest == agentPin) {
                        _navigation.value = CalculatorNavigation.TriggerBiometric
                        // Don't leave the PIN on the display for when the app locks again.
                        _displayValue.value = "0"
                    } else if (duressPin.isNotBlank() && inputToTest == duressPin) {
                        _navigation.value = CalculatorNavigation.TriggerDuress
                        _displayValue.value = "0"
                    }
                }
            }
        }
    }

    fun resetNavigation() {
        _navigation.value = CalculatorNavigation.None
    }

    private fun evaluateExpression(expr: String): Double {
        val sanitized = expr.replace("×", "*").replace("÷", "/")
        return object {
            var pos = -1
            var ch = '\u0000'

            fun nextChar() {
                ch = if (++pos < sanitized.length) sanitized[pos] else '\u0000'
            }

            fun parse(): Double {
                nextChar()
                val x = parseExpression()
                if (pos < sanitized.length) throw RuntimeException("Unexpected: " + ch)
                return x
            }

            fun parseExpression(): Double {
                var x = parseTerm()
                while (true) {
                    when {
                        eat('+') -> x += parseTerm()
                        eat('-') -> x -= parseTerm()
                        else -> return x
                    }
                }
            }

            fun parseTerm(): Double {
                var x = parseFactor()
                while (true) {
                    when {
                        eat('*') -> x *= parseFactor()
                        eat('/') -> {
                            val denominator = parseFactor()
                            if (denominator == 0.0) throw ArithmeticException("Division by zero")
                            x /= denominator
                        }
                        else -> return x
                    }
                }
            }

            fun parseFactor(): Double {
                if (eat('+')) return parseFactor()
                if (eat('-')) return -parseFactor()
                val x: Double
                val startPos = pos
                if (eat('(')) {
                    x = parseExpression()
                    eat(')')
                } else if ((ch in '0'..'9') || ch == '.') {
                    while ((ch in '0'..'9') || ch == '.') nextChar()
                    x = sanitized.substring(startPos, pos).toDouble()
                } else {
                    throw RuntimeException("Unexpected: " + ch)
                }
                return x
            }

            fun eat(charToEat: Char): Boolean {
                while (ch == ' ') nextChar()
                if (ch == charToEat) {
                    nextChar()
                    return true
                }
                return false
            }
        }.parse()
    }
}
