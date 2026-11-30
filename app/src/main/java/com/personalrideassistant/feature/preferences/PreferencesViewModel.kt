package com.personalrideassistant.feature.preferences

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personalrideassistant.data.repository.PreferencesRepository
import com.personalrideassistant.domain.model.DriverPreferences
import com.personalrideassistant.domain.model.Platform
import com.personalrideassistant.domain.model.RecommendationMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class PreferencesState {
    object Loading : PreferencesState()
    data class Success(val preferences: DriverPreferences) : PreferencesState()
    data class Error(val message: String) : PreferencesState()
}

class PreferencesViewModel(private val repository: PreferencesRepository) : ViewModel() {

    private val _state = MutableStateFlow<PreferencesState>(PreferencesState.Loading)
    val state: StateFlow<PreferencesState> = _state

    init {
        loadPreferences()
    }

    private fun loadPreferences() {
        viewModelScope.launch {
            try {
                val prefs = repository.getPreferences() ?: createDefaultPreferences()
                _state.value = PreferencesState.Success(prefs)
            } catch (e: Exception) {
                _state.value = PreferencesState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun updatePreferences(prefs: DriverPreferences) {
        viewModelScope.launch {
            try {
                repository.savePreferences(prefs)
                _state.value = PreferencesState.Success(prefs)
            } catch (e: Exception) {
                _state.value = PreferencesState.Error(e.message ?: "Failed to save preferences")
            }
        }
    }

    private fun createDefaultPreferences(): DriverPreferences {
        return DriverPreferences(
            minFarePaise = 10000,
            maxFarePaise = 50000,
            minTripDistanceMeters = 2000,
            maxTripDistanceMeters = null,
            minFarePerKmPaise = 2000,
            maxPickupDistanceMeters = 3000,
            enabledPlatforms = setOf(Platform.UBER, Platform.OLA, Platform.RAPIDO),
            recommendationMode = RecommendationMode.MANUAL_CONFIRMATION,
            requireKnownFare = true,
            requireKnownDistance = true,
        )
    }
}
