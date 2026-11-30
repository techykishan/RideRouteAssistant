package com.personalrideassistant.domain.usecase

import com.personalrideassistant.data.repository.PreferencesRepository
import com.personalrideassistant.domain.model.DriverPreferences
import com.personalrideassistant.domain.model.Platform
import com.personalrideassistant.domain.model.RideEvaluation
import com.personalrideassistant.domain.rules.RideEvaluator

class EvaluateRideUseCase(private val preferencesRepository: PreferencesRepository) {

    suspend fun evaluate(
        platform: Platform,
        farePaise: Long?,
        tripDistanceMeters: Long?,
        pickupDistanceMeters: Long?,
    ): Result<RideEvaluation> {
        return try {
            val prefs = preferencesRepository.getPreferences()
                ?: return Result.failure(Exception("Preferences not configured"))

            val evaluation = RideEvaluator.evaluate(
                platform = platform,
                farePaise = farePaise,
                tripDistanceMeters = tripDistanceMeters,
                pickupDistanceMeters = pickupDistanceMeters,
                preferences = prefs,
            )

            Result.success(evaluation)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
