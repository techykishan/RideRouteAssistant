package com.personalrideassistant.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personalrideassistant.data.local.entity.RideTripEntity
import com.personalrideassistant.data.repository.RideTripRepository
import com.personalrideassistant.domain.model.Platform
import com.personalrideassistant.domain.model.RideStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class HistoryUiState {
    object Loading : HistoryUiState()
    data class Success(val rides: List<RideSummary>) : HistoryUiState()
    data class Error(val message: String) : HistoryUiState()
}

class HistoryViewModel(private val repository: RideTripRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<HistoryUiState>(HistoryUiState.Loading)
    val uiState: StateFlow<HistoryUiState> = _uiState

    private val _selectedRide = MutableStateFlow<RideDetail?>(null)
    val selectedRide: StateFlow<RideDetail?> = _selectedRide

    private val _filter = MutableStateFlow(RideFilter())
    val filter: StateFlow<RideFilter> = _filter

    init {
        loadRides()
    }

    private fun loadRides() {
        viewModelScope.launch {
            try {
                _uiState.value = HistoryUiState.Loading
                val allRides = repository.getAllTrips()

                val filtered = allRides
                    .filter { ride ->
                        val platformMatches = _filter.value.platform == null || ride.platform == _filter.value.platform
                        val statusMatches = _filter.value.status == null || ride.status == _filter.value.status
                        platformMatches && statusMatches
                    }
                    .map { entity ->
                        RideSummary(
                            id = entity.id,
                            platform = entity.platform,
                            status = entity.status,
                            farePaise = entity.actualFarePaise,
                            distanceMeters = entity.actualDistanceMeters,
                            createdAtUtc = entity.createdAtUtc,
                        )
                    }
                    .sortedByDescending { it.createdAtUtc }

                _uiState.value = HistoryUiState.Success(filtered)
            } catch (e: Exception) {
                _uiState.value = HistoryUiState.Error(e.message ?: "Failed to load rides")
            }
        }
    }

    fun setFilter(filter: RideFilter) {
        _filter.value = filter
        loadRides()
    }

    fun selectRide(id: Long) {
        viewModelScope.launch {
            try {
                val trip = repository.getTripById(id)
                if (trip != null) {
                    _selectedRide.value = RideDetail(
                        id = trip.id,
                        platform = trip.platform,
                        status = trip.status,
                        farePaise = trip.actualFarePaise,
                        tipPaise = trip.tipPaise,
                        expensePaise = trip.expensePaise,
                        distanceMeters = trip.actualDistanceMeters,
                        notes = trip.notes,
                        createdAtUtc = trip.createdAtUtc,
                        completedAtUtc = trip.completedAtUtc,
                    )
                }
            } catch (e: Exception) {
                // Handle error silently for detail view
            }
        }
    }

    fun clearSelection() {
        _selectedRide.value = null
    }

    fun deleteRide(id: Long) {
        viewModelScope.launch {
            try {
                val trip = repository.getTripById(id)
                if (trip != null) {
                    repository.deleteTrip(trip)
                    clearSelection()
                    loadRides()
                }
            } catch (e: Exception) {
                _uiState.value = HistoryUiState.Error("Failed to delete ride")
            }
        }
    }

    fun updateRideStatus(id: Long, status: RideStatus) {
        viewModelScope.launch {
            try {
                val trip = repository.getTripById(id)
                if (trip != null) {
                    val updated = trip.copy(status = status)
                    repository.updateTrip(updated)
                    selectRide(id)
                    loadRides()
                }
            } catch (e: Exception) {
                _uiState.value = HistoryUiState.Error("Failed to update ride")
            }
        }
    }
}
