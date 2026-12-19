package com.klaudjoshkurta.qlabs.feature.briefings.missions

import com.klaudjoshkurta.qlabs.core.data.model.MissionProgressEntity
import com.klaudjoshkurta.qlabs.core.security.VigenereCipher

enum class Medium(val label: String) { Film("Film"), Novel("Novel") }

enum class Allegiance(val label: String) { Ally("Ally"), Unknown("Unproven"), Hostile("Hostile") }

data class Person(val name: String, val role: String, val note: String, val allegiance: Allegiance)

/** A place on the route. [latitude] and [longitude] are null when the place is invented or vague. */
data class Stop(
    val place: String,
    val task: String,
    val latitude: Double? = null,
    val longitude: Double? = null
)

data class Kit(val name: String, val use: String)

/** A coded message. The key is a word found elsewhere in the same file. */
data class Signal(val message: String, val key: String, val clue: String) {
    val coded: String = VigenereCipher.encode(message, key)

    fun opensWith(guess: String): Boolean =
        VigenereCipher.normalizeKey(guess) == VigenereCipher.normalizeKey(key)
}

data class Mission(
    val id: String,
    val title: String,
    val medium: Medium,
    val year: Int,
    val region: String,
    val threat: String,
    val orders: List<String>,
    val objectives: List<String>,
    val people: List<Person>,
    val route: List<Stop>,
    val kit: List<Kit>,
    val signal: Signal,
    val debrief: String
)

enum class MissionStatus { New, Active, Closed }

fun isDone(index: Int, progress: MissionProgressEntity?): Boolean =
    progress != null && progress.objectivesDone and (1 shl index) != 0

fun Mission.objectivesDone(progress: MissionProgressEntity?): Int =
    objectives.indices.count { isDone(it, progress) }

fun Mission.status(progress: MissionProgressEntity?): MissionStatus = when {
    progress == null -> MissionStatus.New
    objectivesDone(progress) == objectives.size -> MissionStatus.Closed
    else -> MissionStatus.Active
}

/** Missions retold from the Bond films and Ian Fleming's novels, oldest first. */
object MissionArchive {
    val missions: List<Mission> = (novelMissions + filmMissions).sortedBy { it.year }

    private val byId = missions.associateBy { it.id }

    fun find(id: String): Mission? = byId[id]
}
