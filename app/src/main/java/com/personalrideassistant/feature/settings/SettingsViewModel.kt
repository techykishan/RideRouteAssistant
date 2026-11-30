package com.personalrideassistant.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personalrideassistant.core.export.CsvExporter
import com.personalrideassistant.core.export.CsvImporter
import com.personalrideassistant.core.export.JsonExporter
import com.personalrideassistant.core.export.JsonImporter
import com.personalrideassistant.data.local.entity.RideTripEntity
import com.personalrideassistant.data.repository.PreferencesRepository
import com.personalrideassistant.data.repository.RideTripRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class ExportState {
    object Idle : ExportState()
    object Exporting : ExportState()
    data class Success(val fileName: String, val format: String) : ExportState()
    data class Error(val message: String) : ExportState()
}

sealed class ImportState {
    object Idle : ImportState()
    object Importing : ImportState()
    data class Preview(val rideCount: Int, val hasPreferences: Boolean) : ImportState()
    data class Success(val ridesImported: Int) : ImportState()
    data class Error(val message: String) : ImportState()
}

class SettingsViewModel(
    private val tripRepository: RideTripRepository,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val _exportState = MutableStateFlow<ExportState>(ExportState.Idle)
    val exportState: StateFlow<ExportState> = _exportState

    private val _importState = MutableStateFlow<ImportState>(ImportState.Idle)
    val importState: StateFlow<ImportState> = _importState

    fun exportToCsv() {
        viewModelScope.launch {
            try {
                _exportState.value = ExportState.Exporting
                val trips = tripRepository.getAllTrips()
                val csv = CsvExporter.buildCsv(trips)
                val fileName = "rides_${System.currentTimeMillis()}.csv"
                _exportState.value = ExportState.Success(fileName, "CSV")
            } catch (e: Exception) {
                _exportState.value = ExportState.Error(e.message ?: "Export failed")
            }
        }
    }

    fun exportToJson() {
        viewModelScope.launch {
            try {
                _exportState.value = ExportState.Exporting
                val trips = tripRepository.getAllTrips()
                val prefs = preferencesRepository.getPreferences()?.let {
                    com.personalrideassistant.data.local.entity.DriverPreferencesEntity(
                        id = 1,
                        minFarePaise = it.minFarePaise,
                        maxFarePaise = it.maxFarePaise,
                        minTripDistanceMeters = it.minTripDistanceMeters,
                        maxTripDistanceMeters = it.maxTripDistanceMeters,
                        minFarePerKmPaise = it.minFarePerKmPaise,
                        maxPickupDistanceMeters = it.maxPickupDistanceMeters,
                        enabledPlatformsJson = kotlinx.serialization.json.Json.encodeToString(it.enabledPlatforms.map { p -> p.name }),
                        recommendationMode = it.recommendationMode.name,
                        requireKnownFare = it.requireKnownFare,
                        requireKnownDistance = it.requireKnownDistance,
                        updatedAtUtc = System.currentTimeMillis(),
                    )
                }
                val json = JsonExporter.buildJson(trips, prefs)
                val fileName = "backup_${System.currentTimeMillis()}.json"
                _exportState.value = ExportState.Success(fileName, "JSON")
            } catch (e: Exception) {
                _exportState.value = ExportState.Error(e.message ?: "Export failed")
            }
        }
    }

    fun importFromCsv(csvContent: String) {
        viewModelScope.launch {
            try {
                _importState.value = ImportState.Importing
                val result = CsvImporter.parseCsv(csvContent)
                if (result.isSuccess) {
                    val rides = result.getOrNull()!!
                    _importState.value = ImportState.Preview(rides.size, false)
                } else {
                    _importState.value = ImportState.Error(result.exceptionOrNull()?.message ?: "Import failed")
                }
            } catch (e: Exception) {
                _importState.value = ImportState.Error(e.message ?: "Import failed")
            }
        }
    }

    fun importFromJson(jsonContent: String) {
        viewModelScope.launch {
            try {
                _importState.value = ImportState.Importing
                val result = JsonImporter.parseJson(jsonContent)
                if (result.isSuccess) {
                    val backup = result.getOrNull()!!
                    _importState.value = ImportState.Preview(backup.rides.size, backup.preferences != null)
                } else {
                    _importState.value = ImportState.Error(result.exceptionOrNull()?.message ?: "Import failed")
                }
            } catch (e: Exception) {
                _importState.value = ImportState.Error(e.message ?: "Import failed")
            }
        }
    }

    fun confirmImportCsv(csvContent: String) {
        viewModelScope.launch {
            try {
                _importState.value = ImportState.Importing
                val result = CsvImporter.parseCsv(csvContent)
                if (result.isSuccess) {
                    val rides = result.getOrNull()!!
                    rides.forEach { tripRepository.insertTrip(it) }
                    _importState.value = ImportState.Success(rides.size)
                } else {
                    _importState.value = ImportState.Error(result.exceptionOrNull()?.message ?: "Import failed")
                }
            } catch (e: Exception) {
                _importState.value = ImportState.Error(e.message ?: "Import failed")
            }
        }
    }

    fun confirmImportJson(jsonContent: String) {
        viewModelScope.launch {
            try {
                _importState.value = ImportState.Importing
                val result = JsonImporter.parseJson(jsonContent)
                if (result.isSuccess) {
                    val backup = result.getOrNull()!!
                    backup.rides.forEach { ride ->
                        tripRepository.insertTrip(
                            RideTripEntity(
                                platform = com.personalrideassistant.domain.model.Platform.valueOf(ride.platform),
                                status = com.personalrideassistant.domain.model.RideStatus.valueOf(ride.status),
                                actualFarePaise = ride.farePaise,
                                tipPaise = ride.tipPaise,
                                expensePaise = ride.expensePaise,
                                actualDistanceMeters = ride.distanceMeters,
                                notes = ride.notes,
                                createdAtUtc = ride.createdAtUtc,
                                completedAtUtc = ride.completedAtUtc,
                            )
                        )
                    }
                    _importState.value = ImportState.Success(backup.rides.size)
                } else {
                    _importState.value = ImportState.Error(result.exceptionOrNull()?.message ?: "Import failed")
                }
            } catch (e: Exception) {
                _importState.value = ImportState.Error(e.message ?: "Import failed")
            }
        }
    }

    fun resetExportState() {
        _exportState.value = ExportState.Idle
    }

    fun resetImportState() {
        _importState.value = ImportState.Idle
    }
}
