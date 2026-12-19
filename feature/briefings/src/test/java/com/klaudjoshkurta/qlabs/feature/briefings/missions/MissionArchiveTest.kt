package com.klaudjoshkurta.qlabs.feature.briefings.missions

import com.klaudjoshkurta.qlabs.core.data.model.MissionProgressEntity
import com.klaudjoshkurta.qlabs.core.security.VigenereCipher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MissionArchiveTest {

    private val missions = MissionArchive.missions

    @Test
    fun everyMissionIsCompleteAndHasItsOwnId() {
        assertEquals(missions.size, missions.map { it.id }.toSet().size)
        missions.forEach { mission ->
            assertTrue(mission.id, mission.orders.isNotEmpty() && mission.debrief.isNotBlank())
            assertTrue(mission.id, mission.objectives.size in 1..31)
            assertTrue(mission.id, mission.people.isNotEmpty() && mission.route.isNotEmpty() && mission.kit.isNotEmpty())
        }
    }

    @Test
    fun coordinatesComeInValidPairs() {
        missions.flatMap { it.route }.forEach { stop ->
            assertEquals(stop.place, stop.latitude == null, stop.longitude == null)
            assertTrue(stop.place, (stop.latitude ?: 0.0) in -90.0..90.0)
            assertTrue(stop.place, (stop.longitude ?: 0.0) in -180.0..180.0)
        }
    }

    /** The signal page promises the key can be found in the same file. */
    @Test
    fun everySignalKeyAppearsInItsOwnFile() {
        missions.forEach { mission ->
            val file = buildString {
                append(mission.orders).append(mission.objectives)
                append(mission.people).append(mission.route).append(mission.kit)
            }.uppercase()
            assertTrue("${mission.id}: ${mission.signal.key}", mission.signal.key in file)
        }
    }

    @Test
    fun signalsOpenOnlyWithTheirKey() {
        missions.forEach { mission ->
            val signal = mission.signal
            assertFalse(mission.id, signal.coded == signal.message)
            assertEquals(signal.message, VigenereCipher.decode(signal.coded, signal.key.lowercase()))
            assertTrue(signal.opensWith(" ${signal.key.lowercase()} "))
            assertFalse(signal.opensWith(""))
            assertFalse(signal.opensWith("WRONG"))
        }
    }

    @Test
    fun statusFollowsTheObjectives() {
        val mission = missions.first()
        fun progress(mask: Int) = MissionProgressEntity(mission.id, 0, 0, objectivesDone = mask)
        assertEquals(MissionStatus.New, mission.status(null))
        assertEquals(MissionStatus.Active, mission.status(progress(0)))
        assertEquals(MissionStatus.Active, mission.status(progress(0b101)))
        assertEquals(2, mission.objectivesDone(progress(0b101)))
        assertEquals(MissionStatus.Closed, mission.status(progress((1 shl mission.objectives.size) - 1)))
    }
}
