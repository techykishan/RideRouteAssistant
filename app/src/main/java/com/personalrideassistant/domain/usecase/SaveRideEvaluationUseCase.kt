package com.personalrideassistant.domain.usecase

import com.personalrideassistant.data.local.entity.RideDecisionEntity
import com.personalrideassistant.data.local.entity.RideOfferEntity
import com.personalrideassistant.data.repository.RideOfferRepository
import com.personalrideassistant.data.repository.RideTripRepository
import com.personalrideassistant.domain.model.OfferSource
import com.personalrideassistant.domain.model.Platform
import com.personalrideassistant.domain.model.RideEvaluation
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class SaveRideEvaluationUseCase(
    private val offerRepository: RideOfferRepository,
) {

    suspend fun saveEvaluation(
        platform: Platform,
        farePaise: Long?,
        tripDistanceMeters: Long?,
        pickupDistanceMeters: Long?,
        estimatedDurationSeconds: Long?,
        notes: String?,
        evaluation: RideEvaluation,
    ): Result<Long> {
        return try {
            val offer = RideOfferEntity(
                platform = platform,
                farePaise = farePaise,
                tripDistanceMeters = tripDistanceMeters,
                pickupDistanceMeters = pickupDistanceMeters,
                estimatedDurationSeconds = estimatedDurationSeconds,
                currencyCode = "INR",
                source = OfferSource.MANUAL,
                confidence = null,
                createdAtUtc = System.currentTimeMillis(),
                rawNotes = notes,
            )

            val offerId = offerRepository.insertOffer(offer)
            Result.success(offerId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
