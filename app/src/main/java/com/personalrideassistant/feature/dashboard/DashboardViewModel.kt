package com.personalrideassistant.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personalrideassistant.data.repository.RideTripRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

data class EarningsSummary(
    val period: String,
    val totalEarningsPaise: Long,
    val totalExpensesPaise: Long,
    val totalTipsPaise: Long,
    val tripCount: Int,
    val averageFarePerKmPaise: Long?,
)

sealed class DashboardUiState {
    object Loading : DashboardUiState()
    data class Success(
        val today: EarningsSummary,
        val week: EarningsSummary,
        val month: EarningsSummary,
    ) : DashboardUiState()

    data class Error(val message: String) : DashboardUiState()
}

class DashboardViewModel(private val repository: RideTripRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<DashboardUiState>(DashboardUiState.Loading)
    val uiState: StateFlow<DashboardUiState> = _uiState

    init {
        loadSummaries()
    }

    private fun loadSummaries() {
        viewModelScope.launch {
            try {
                _uiState.value = DashboardUiState.Loading

                val now = System.currentTimeMillis()
                val today = getStartOfDay(now)
                val weekAgo = today - (7 * 24 * 60 * 60 * 1000)
                val monthAgo = today - (30 * 24 * 60 * 60 * 1000)

                val todaySummary = calculateSummary(today, now, "Today")
                val weekSummary = calculateSummary(weekAgo, now, "This Week")
                val monthSummary = calculateSummary(monthAgo, now, "This Month")

                _uiState.value = DashboardUiState.Success(
                    today = todaySummary,
                    week = weekSummary,
                    month = monthSummary,
                )
            } catch (e: Exception) {
                _uiState.value = DashboardUiState.Error(e.message ?: "Failed to load dashboard")
            }
        }
    }

    private suspend fun calculateSummary(
        startUtc: Long,
        endUtc: Long,
        period: String,
    ): EarningsSummary {
        val trips = repository.getTripsByCompletionDateRange(startUtc, endUtc)

        val completedTrips = trips.filter { it.status.name == "COMPLETED" }
        val totalEarnings = repository.getTotalEarnings(startUtc, endUtc)
        val totalExpenses = repository.getTotalExpenses(startUtc, endUtc)
        val totalTips = completedTrips.sumOf { it.tipPaise }
        val tripCount = completedTrips.size

        val averageFarePerKm = if (completedTrips.isNotEmpty()) {
            val totalFarePaise = completedTrips.sumOf { it.actualFarePaise ?: 0 }
            val totalDistanceMeters = completedTrips.sumOf { it.actualDistanceMeters ?: 0 }
            if (totalDistanceMeters > 0) {
                (totalFarePaise * 1000) / totalDistanceMeters
            } else {
                null
            }
        } else {
            null
        }

        return EarningsSummary(
            period = period,
            totalEarningsPaise = totalEarnings,
            totalExpensesPaise = totalExpenses,
            totalTipsPaise = totalTips,
            tripCount = tripCount,
            averageFarePerKmPaise = averageFarePerKm,
        )
    }

    private fun getStartOfDay(utcMillis: Long): Long {
        val instant = Instant.ofEpochMilli(utcMillis)
        val dateTime = LocalDateTime.ofInstant(instant, ZoneId.systemDefault())
        val startOfDay = dateTime.toLocalDate().atStartOfDay()
        return startOfDay.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    fun refreshSummaries() {
        loadSummaries()
    }
}
