package com.klaudjoshkurta.qlabs.core.data.repository

import com.klaudjoshkurta.qlabs.core.security.SecurityPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/** Example messages and dead drops, so a new install isn't empty. */
@Singleton
class SampleContent @Inject constructor(
    private val briefings: MissionBriefingRepository,
    private val deadDrops: DeadDropRepository,
    private val preferences: SecurityPreferences
) {
    private val lock = Mutex()

    /** Adds the examples once. Burning marks them as added, so a burned app stays empty. */
    suspend fun addOnFirstRun() = lock.withLock {
        if (preferences.samplesAdded.first()) return@withLock
        preferences.setSamplesAdded(true)
        addMessages()
        addDrops()
    }

    suspend fun addMessages() {
        // Newest is listed first, so these go in oldest to newest.
        briefings.createBriefing(
            title = "Expenses, again",
            body = "007,\n\nAccounts have returned your last claim. They will accept the hotel. They will not accept \"one speedboat, slightly used\" without a receipt.\n\nPlease see me before M does.\n\nMoneypenny",
            selfDestructTimerSeconds = 0
        )
        briefings.createBriefing(
            title = "Equipment return",
            body = "007,\n\nYou signed for the following:\n\n1 car\n1 watch\n1 briefcase\n\nI have received half a briefcase. Do try to bring the rest back, ideally in the condition it left.\n\nThe cipher machine is now in the Gadget Lab. Practise on something harmless first.\n\nQ",
            selfDestructTimerSeconds = 0
        )
        briefings.createBriefing(
            title = "Drinks on Langley",
            body = "James,\n\nBack in town Thursday. Same bar, same corner table. If I'm reading a newspaper upside down, keep walking.\n\nFelix",
            selfDestructTimerSeconds = 60
        )
        briefings.createBriefing(
            title = "Read once",
            body = "007,\n\nThis message destroys itself 30 seconds after you open it. Consider it a demonstration.\n\nThe mission archive is open to you. Choose a file, accept it and work through your orders.\n\nM",
            selfDestructTimerSeconds = 30
        )
    }

    private suspend fun addDrops() {
        deadDrops.createDeadDrop(
            46.55730, 7.83530,
            "Ask for the corner table in the revolving restaurant. The envelope is under the seat that faces the Eiger.", "Draco"
        )
        deadDrops.createDeadDrop(
            41.00540, 28.97680,
            "Third column from the entrance, left side. Loose stone at knee height.", "Kerim"
        )
        deadDrops.createDeadDrop(
            51.48730, -0.12430,
            "Your replacement pass is with the front desk. Please don't climb in again.", "Moneypenny"
        )
    }
}
