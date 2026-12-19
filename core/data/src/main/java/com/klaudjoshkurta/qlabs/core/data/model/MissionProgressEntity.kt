package com.klaudjoshkurta.qlabs.core.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/** How far the agent has got with one archive mission. The mission text itself ships with the app. */
@Entity(tableName = "mission_progress")
data class MissionProgressEntity(
    @PrimaryKey val missionId: String,
    val acceptedAt: Long,
    val updatedAt: Long,
    /** Bit n is set when objective n is done. */
    val objectivesDone: Int = 0,
    val signalDecoded: Boolean = false
)
