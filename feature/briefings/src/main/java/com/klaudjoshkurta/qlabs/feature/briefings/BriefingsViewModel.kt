package com.klaudjoshkurta.qlabs.feature.briefings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.klaudjoshkurta.qlabs.core.data.model.MissionBriefing
import com.klaudjoshkurta.qlabs.core.data.model.MissionProgressEntity
import com.klaudjoshkurta.qlabs.core.data.repository.MissionBriefingRepository
import com.klaudjoshkurta.qlabs.core.data.repository.MissionProgressRepository
import com.klaudjoshkurta.qlabs.core.data.repository.SampleContent
import com.klaudjoshkurta.qlabs.feature.briefings.missions.MissionArchive
import com.klaudjoshkurta.qlabs.feature.briefings.missions.MissionStatus
import com.klaudjoshkurta.qlabs.feature.briefings.missions.isDone
import com.klaudjoshkurta.qlabs.feature.briefings.missions.objectivesDone
import com.klaudjoshkurta.qlabs.feature.briefings.missions.status
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** The accepted mission worked on most recently, summed up for the dashboard. */
data class ActiveMission(
    val id: String,
    val title: String,
    val done: Int,
    val total: Int,
    val nextObjective: String
)

@HiltViewModel
class BriefingsViewModel @Inject constructor(
    private val repository: MissionBriefingRepository,
    private val progressRepository: MissionProgressRepository,
    private val sampleContent: SampleContent
) : ViewModel() {

    val briefings: StateFlow<List<MissionBriefing>> = repository.briefings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /** Null until loaded, so a started mission never flashes up as new. */
    val progress: StateFlow<Map<String, MissionProgressEntity>?> = progressRepository.progress
        .map { rows -> rows.associateBy { it.missionId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activeMission: StateFlow<ActiveMission?> = progressRepository.progress
        .map { rows -> rows.firstNotNullOfOrNull(::toActiveMission) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        viewModelScope.launch { sampleContent.addOnFirstRun() }
    }

    private fun toActiveMission(row: MissionProgressEntity): ActiveMission? {
        val mission = MissionArchive.find(row.missionId) ?: return null
        if (mission.status(row) != MissionStatus.Active) return null
        return ActiveMission(
            id = mission.id,
            title = mission.title,
            done = mission.objectivesDone(row),
            total = mission.objectives.size,
            nextObjective = mission.objectives.filterIndexed { index, _ -> !isDone(index, row) }.first()
        )
    }

    fun acceptMission(id: String) {
        viewModelScope.launch { progressRepository.accept(id) }
    }

    fun toggleObjective(id: String, index: Int) {
        viewModelScope.launch { progressRepository.toggleObjective(id, index) }
    }

    fun markSignalDecoded(id: String) {
        viewModelScope.launch { progressRepository.markSignalDecoded(id) }
    }

    fun resetMission(id: String) {
        viewModelScope.launch { progressRepository.reset(id) }
    }

    fun addExampleMessages() {
        viewModelScope.launch { sampleContent.addMessages() }
    }

    suspend fun getBriefingById(id: Long): MissionBriefing? {
        return repository.getBriefingById(id)
    }

    fun createBriefing(title: String, body: String, timerSeconds: Int, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.createBriefing(title, body, timerSeconds)
            onComplete()
        }
    }

    fun deleteBriefing(id: Long) {
        viewModelScope.launch {
            repository.deleteBriefing(id)
        }
    }
}
