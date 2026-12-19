package com.klaudjoshkurta.qlabs.core.security

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.securityDataStore: DataStore<Preferences> by preferencesDataStore(name = "security_preferences")

@Singleton
open class SecurityPreferences @Inject constructor(
    @ApplicationContext private val context: Context? = null
) {
    private val nonNullContext: Context
        get() = context ?: throw IllegalStateException("Context not initialized")

    private object PreferencesKeys {
        val SETUP_COMPLETED = booleanPreferencesKey("setup_completed")
        val AGENT_PIN = stringPreferencesKey("agent_pin")
        val DURESS_PIN = stringPreferencesKey("duress_pin")
        val SAMPLES_ADDED = booleanPreferencesKey("samples_added")
    }

    open val setupCompleted: Flow<Boolean> by lazy {
        nonNullContext.securityDataStore.data
            .map { preferences ->
                preferences[PreferencesKeys.SETUP_COMPLETED] ?: false
            }
    }

    open val agentPin: Flow<String> by lazy {
        nonNullContext.securityDataStore.data
            .map { preferences ->
                preferences[PreferencesKeys.AGENT_PIN] ?: "007"
            }
    }

    open val duressPin: Flow<String> by lazy {
        nonNullContext.securityDataStore.data
            .map { preferences ->
                preferences[PreferencesKeys.DURESS_PIN] ?: ""
            }
    }

    val samplesAdded: Flow<Boolean> by lazy {
        nonNullContext.securityDataStore.data
            .map { preferences ->
                preferences[PreferencesKeys.SAMPLES_ADDED] ?: false
            }
    }

    suspend fun setSamplesAdded(added: Boolean) {
        nonNullContext.securityDataStore.edit { preferences ->
            preferences[PreferencesKeys.SAMPLES_ADDED] = added
        }
    }

    suspend fun setSetupCompleted(completed: Boolean) {
        nonNullContext.securityDataStore.edit { preferences ->
            preferences[PreferencesKeys.SETUP_COMPLETED] = completed
        }
    }

    suspend fun setAgentPin(pin: String) {
        nonNullContext.securityDataStore.edit { preferences ->
            preferences[PreferencesKeys.AGENT_PIN] = pin
        }
    }

    suspend fun setDuressPin(pin: String) {
        nonNullContext.securityDataStore.edit { preferences ->
            preferences[PreferencesKeys.DURESS_PIN] = pin
        }
    }
}
