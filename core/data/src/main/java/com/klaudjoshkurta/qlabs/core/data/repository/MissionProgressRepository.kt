package com.klaudjoshkurta.qlabs.core.data.repository

import com.klaudjoshkurta.qlabs.core.data.dao.MissionProgressDao
import com.klaudjoshkurta.qlabs.core.data.model.MissionProgressEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MissionProgressRepository @Inject constructor(
    private val dao: MissionProgressDao
) {
    /** Most recently touched mission first. */
    val progress: Flow<List<MissionProgressEntity>> = dao.getAll()

    suspend fun accept(missionId: String) = dao.change(missionId, now()) { it }

    suspend fun toggleObjective(missionId: String, index: Int) =
        dao.change(missionId, now()) { it.copy(objectivesDone = it.objectivesDone xor (1 shl index)) }

    suspend fun markSignalDecoded(missionId: String) =
        dao.change(missionId, now()) { it.copy(signalDecoded = true) }

    suspend fun reset(missionId: String) = dao.delete(missionId)

    private fun now() = System.currentTimeMillis()
}
