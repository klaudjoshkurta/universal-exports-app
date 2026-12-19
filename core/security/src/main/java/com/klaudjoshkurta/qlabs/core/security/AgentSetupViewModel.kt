package com.klaudjoshkurta.qlabs.core.security

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AgentSetupViewModel @Inject constructor(
    private val securityPreferences: SecurityPreferences
) : ViewModel() {

    val setupCompleted: StateFlow<Boolean> = securityPreferences.setupCompleted
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    val agentPin: StateFlow<String> = securityPreferences.agentPin
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "007"
        )

    val duressPin: StateFlow<String> = securityPreferences.duressPin
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ""
        )

    fun saveSetup(agentPin: String, duressPin: String) {
        viewModelScope.launch {
            if (agentPin.isNotBlank()) {
                securityPreferences.setAgentPin(agentPin)
            }
            securityPreferences.setDuressPin(duressPin)
            securityPreferences.setSetupCompleted(true)
        }
    }
}
