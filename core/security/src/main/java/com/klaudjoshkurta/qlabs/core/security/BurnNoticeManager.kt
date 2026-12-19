package com.klaudjoshkurta.qlabs.core.security

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/** Empties stored records. Implemented by the data module, which owns the database. */
fun interface DataWiper {
    /** Blocking; call it off the main thread. */
    fun wipe()
}

@Singleton
class BurnNoticeManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val securityPreferences: SecurityPreferences,
    private val dataWiper: DataWiper
) {
    suspend fun executeBurn() {
        // 1. Empty the database. Deleting the file instead would leave every record readable
        // until the app restarts, because the open connection keeps using the deleted file.
        dataWiper.wipe()

        // 2. Wipe DataStore preferences
        try {
            val datastoreDir = File(context.filesDir, "datastore")
            if (datastoreDir.exists()) {
                datastoreDir.deleteRecursively()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 3. Reset security preferences to default / unconfigured
        securityPreferences.setSetupCompleted(false)
        securityPreferences.setAgentPin("007")
        securityPreferences.setDuressPin("")
        // Examples must not reappear after a burn.
        securityPreferences.setSamplesAdded(true)
    }
}
