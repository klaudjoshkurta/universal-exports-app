package com.klaudjoshkurta.qlabs.feature.deaddrops

import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.klaudjoshkurta.qlabs.core.data.model.DeadDrop
import com.klaudjoshkurta.qlabs.core.data.repository.DeadDropRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DeadDropItemState(
    val deadDrop: DeadDrop,
    val distanceMeters: Float,
    val isUnlocked: Boolean
)

@HiltViewModel
class DeadDropsViewModel @Inject constructor(
    private val deadDropRepository: DeadDropRepository
) : ViewModel() {

    private val _userLocation = MutableStateFlow<Location?>(null)
    val userLocation: StateFlow<Location?> = _userLocation.asStateFlow()

    private val _selectedDrop = MutableStateFlow<DeadDropItemState?>(null)
    val selectedDrop: StateFlow<DeadDropItemState?> = _selectedDrop.asStateFlow()

    private val _isCreatingDrop = MutableStateFlow(false)
    val isCreatingDrop: StateFlow<Boolean> = _isCreatingDrop.asStateFlow()

    val deadDropsWithProximity: StateFlow<List<DeadDropItemState>> = combine(
        deadDropRepository.deadDrops,
        _userLocation
    ) { drops, location ->
        drops.map { drop ->
            val distance = if (location != null) {
                val results = FloatArray(1)
                Location.distanceBetween(
                    location.latitude,
                    location.longitude,
                    drop.latitude,
                    drop.longitude,
                    results
                )
                results[0]
            } else {
                Float.MAX_VALUE
            }
            val isUnlocked = distance <= 50f
            DeadDropItemState(
                deadDrop = drop,
                distanceMeters = distance,
                isUnlocked = isUnlocked
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateUserLocation(location: Location?) {
        _userLocation.value = location
    }

    fun setCreatingDrop(creating: Boolean) {
        _isCreatingDrop.value = creating
    }

    fun selectDrop(drop: DeadDropItemState?) {
        _selectedDrop.value = drop
    }

    fun createDeadDrop(lat: Double, lon: Double, note: String, creator: String) {
        viewModelScope.launch {
            deadDropRepository.createDeadDrop(lat, lon, note, creator)
            _isCreatingDrop.value = false
        }
    }

    fun deleteDeadDrop(id: Long) {
        viewModelScope.launch {
            deadDropRepository.deleteDeadDrop(id)
            if (_selectedDrop.value?.deadDrop?.id == id) {
                _selectedDrop.value = null
            }
        }
    }
}
