package com.personalrideassistant.feature.evaluate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personalrideassistant.domain.model.Platform
import com.personalrideassistant.domain.model.RideEvaluation
import com.personalrideassistant.domain.usecase.EvaluateRideUseCase
import com.personalrideassistant.domain.usecase.SaveRideEvaluationUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class EvaluationUiState {
    object Idle : EvaluationUiState()
    object Evaluating : EvaluationUiState()
    data class Result(val evaluation: RideEvaluation) : EvaluationUiState()
    data class Saving : EvaluationUiState()
    data class Saved(val offerId: Long) : EvaluationUiState()
    data class Error(val message: String) : EvaluationUiState()
}

class EvaluateViewModel(
    private val evaluateUseCase: EvaluateRideUseCase,
    private val saveUseCase: SaveRideEvaluationUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<EvaluationUiState>(EvaluationUiState.Idle)
    val uiState: StateFlow<EvaluationUiState> = _uiState

    private val _selectedPlatform = MutableStateFlow(Platform.UBER)
    val selectedPlatform: StateFlow<Platform> = _selectedPlatform

    private val _fareText = MutableStateFlow("")
    val fareText: StateFlow<String> = _fareText

    private val _distanceText = MutableStateFlow("")
    val distanceText: StateFlow<String> = _distanceText

    private val _pickupDistanceText = MutableStateFlow("")
    val pickupDistanceText: StateFlow<String> = _pickupDistanceText

    private val _durationText = MutableStateFlow("")
    val durationText: StateFlow<String> = _durationText

    private val _notesText = MutableStateFlow("")
    val notesText: StateFlow<String> = _notesText

    fun setPlatform(platform: Platform) {
        _selectedPlatform.value = platform
    }

    fun setFare(text: String) {
        _fareText.value = text
    }

    fun setDistance(text: String) {
        _distanceText.value = text
    }

    fun setPickupDistance(text: String) {
        _pickupDistanceText.value = text
    }

    fun setDuration(text: String) {
        _durationText.value = text
    }

    fun setNotes(text: String) {
        _notesText.value = text
    }

    fun evaluate() {
        viewModelScope.launch {
            _uiState.value = EvaluationUiState.Evaluating

            val farePaise = _fareText.value.toLongOrNull()?.times(100)
            val tripDistanceMeters = _distanceText.value.toLongOrNull()?.times(1000)
            val pickupDistanceMeters = _pickupDistanceText.value.toLongOrNull()?.times(1000)
            val durationSeconds = _durationText.value.toLongOrNull()

            val result = evaluateUseCase.evaluate(
                platform = _selectedPlatform.value,
                farePaise = farePaise,
                tripDistanceMeters = tripDistanceMeters,
                pickupDistanceMeters = pickupDistanceMeters,
            )

            if (result.isSuccess) {
                _uiState.value = EvaluationUiState.Result(result.getOrNull()!!)
            } else {
                _uiState.value = EvaluationUiState.Error(result.exceptionOrNull()?.message ?: "Evaluation failed")
            }
        }
    }

    fun saveEvaluation() {
        val currentResult = _uiState.value
        if (currentResult !is EvaluationUiState.Result) return

        viewModelScope.launch {
            _uiState.value = EvaluationUiState.Saving

            val farePaise = _fareText.value.toLongOrNull()?.times(100)
            val tripDistanceMeters = _distanceText.value.toLongOrNull()?.times(1000)
            val pickupDistanceMeters = _pickupDistanceText.value.toLongOrNull()?.times(1000)
            val durationSeconds = _durationText.value.toLongOrNull()

            val result = saveUseCase.saveEvaluation(
                platform = _selectedPlatform.value,
                farePaise = farePaise,
                tripDistanceMeters = tripDistanceMeters,
                pickupDistanceMeters = pickupDistanceMeters,
                estimatedDurationSeconds = durationSeconds,
                notes = _notesText.value.ifEmpty { null },
                evaluation = currentResult.evaluation,
            )

            if (result.isSuccess) {
                _uiState.value = EvaluationUiState.Saved(result.getOrNull()!!)
                resetForm()
            } else {
                _uiState.value = EvaluationUiState.Error(result.exceptionOrNull()?.message ?: "Failed to save")
            }
        }
    }

    fun resetForm() {
        _selectedPlatform.value = Platform.UBER
        _fareText.value = ""
        _distanceText.value = ""
        _pickupDistanceText.value = ""
        _durationText.value = ""
        _notesText.value = ""
        _uiState.value = EvaluationUiState.Idle
    }
}
