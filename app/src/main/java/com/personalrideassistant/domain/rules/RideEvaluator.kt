package com.personalrideassistant.domain.rules

import com.personalrideassistant.domain.model.DriverPreferences
import com.personalrideassistant.domain.model.EvaluationReason
import com.personalrideassistant.domain.model.Platform
import com.personalrideassistant.domain.model.RecommendationMode
import com.personalrideassistant.domain.model.RideEvaluation
import com.personalrideassistant.domain.model.RideOutcome

object RideEvaluator {
    private const val RULES_VERSION = 1

    fun evaluate(
        platform: Platform,
        farePaise: Long?,
        tripDistanceMeters: Long?,
        pickupDistanceMeters: Long?,
        preferences: DriverPreferences,
    ): RideEvaluation {
        val reasons = mutableListOf<EvaluationReason>()

        // Rule 1: Check if platform is enabled
        if (platform !in preferences.enabledPlatforms) {
            reasons.add(
                EvaluationReason(
                    code = "PLATFORM_DISABLED",
                    message = "${platform.displayName} is not enabled in your preferences.",
                    passed = false,
                )
            )
            return RideEvaluation(
                outcome = RideOutcome.NOT_RECOMMENDED,
                reasons = reasons,
                requiresDriverConfirmation = false,
            )
        }

        // Rule 2: Check if fare is required but missing
        if (farePaise == null && preferences.requireKnownFare) {
            reasons.add(
                EvaluationReason(
                    code = "FARE_REQUIRED_BUT_MISSING",
                    message = "Fare is required by your preferences but not provided.",
                    passed = false,
                )
            )
            return RideEvaluation(
                outcome = RideOutcome.NEEDS_MORE_INFO,
                reasons = reasons,
                requiresDriverConfirmation = false,
            )
        }

        // Rule 3: Check if distance is required but missing
        if (tripDistanceMeters == null && preferences.requireKnownDistance) {
            reasons.add(
                EvaluationReason(
                    code = "DISTANCE_REQUIRED_BUT_MISSING",
                    message = "Trip distance is required by your preferences but not provided.",
                    passed = false,
                )
            )
            return RideEvaluation(
                outcome = RideOutcome.NEEDS_MORE_INFO,
                reasons = reasons,
                requiresDriverConfirmation = false,
            )
        }

        var hasFailure = false

        // Rule 4: Check minimum fare
        if (farePaise != null && preferences.minFarePaise != null) {
            if (farePaise < preferences.minFarePaise) {
                reasons.add(
                    EvaluationReason(
                        code = "MIN_FARE_NOT_MET",
                        message = "Fare (₹${farePaise / 100.0}) is below your minimum (₹${preferences.minFarePaise / 100.0}).",
                        passed = false,
                    )
                )
                hasFailure = true
            } else {
                reasons.add(
                    EvaluationReason(
                        code = "MIN_FARE_PASSED",
                        message = "Fare meets your minimum.",
                        passed = true,
                    )
                )
            }
        }

        // Rule 5: Check maximum fare
        if (farePaise != null && preferences.maxFarePaise != null) {
            if (farePaise > preferences.maxFarePaise) {
                reasons.add(
                    EvaluationReason(
                        code = "MAX_FARE_EXCEEDED",
                        message = "Fare (₹${farePaise / 100.0}) exceeds your maximum (₹${preferences.maxFarePaise / 100.0}).",
                        passed = false,
                    )
                )
                hasFailure = true
            } else {
                reasons.add(
                    EvaluationReason(
                        code = "MAX_FARE_PASSED",
                        message = "Fare is within your maximum.",
                        passed = true,
                    )
                )
            }
        }

        // Rule 6: Check trip distance bounds
        if (tripDistanceMeters != null) {
            if (preferences.minTripDistanceMeters != null && tripDistanceMeters < preferences.minTripDistanceMeters) {
                reasons.add(
                    EvaluationReason(
                        code = "MIN_DISTANCE_NOT_MET",
                        message = "Trip distance (${tripDistanceMeters / 1000.0} km) is below your minimum (${preferences.minTripDistanceMeters / 1000.0} km).",
                        passed = false,
                    )
                )
                hasFailure = true
            } else if (preferences.minTripDistanceMeters != null) {
                reasons.add(
                    EvaluationReason(
                        code = "MIN_DISTANCE_PASSED",
                        message = "Trip distance meets your minimum.",
                        passed = true,
                    )
                )
            }

            if (preferences.maxTripDistanceMeters != null && tripDistanceMeters > preferences.maxTripDistanceMeters) {
                reasons.add(
                    EvaluationReason(
                        code = "MAX_DISTANCE_EXCEEDED",
                        message = "Trip distance (${tripDistanceMeters / 1000.0} km) exceeds your maximum (${preferences.maxTripDistanceMeters / 1000.0} km).",
                        passed = false,
                    )
                )
                hasFailure = true
            } else if (preferences.maxTripDistanceMeters != null) {
                reasons.add(
                    EvaluationReason(
                        code = "MAX_DISTANCE_PASSED",
                        message = "Trip distance is within your maximum.",
                        passed = true,
                    )
                )
            }
        }

        // Rule 7: Check pickup distance
        if (pickupDistanceMeters != null && preferences.maxPickupDistanceMeters != null) {
            if (pickupDistanceMeters > preferences.maxPickupDistanceMeters) {
                reasons.add(
                    EvaluationReason(
                        code = "PICKUP_TOO_FAR",
                        message = "Pickup distance (${pickupDistanceMeters / 1000.0} km) exceeds your maximum (${preferences.maxPickupDistanceMeters / 1000.0} km).",
                        passed = false,
                    )
                )
                hasFailure = true
            } else {
                reasons.add(
                    EvaluationReason(
                        code = "PICKUP_DISTANCE_PASSED",
                        message = "Pickup is within your configured limit.",
                        passed = true,
                    )
                )
            }
        }

        // Rule 8: Check fare per km
        if (farePaise != null && tripDistanceMeters != null && tripDistanceMeters > 0 && preferences.minFarePerKmPaise != null) {
            val farePerKmPaise = (farePaise * 1000) / tripDistanceMeters
            if (farePerKmPaise < preferences.minFarePerKmPaise) {
                reasons.add(
                    EvaluationReason(
                        code = "FARE_PER_KM_NOT_MET",
                        message = "Fare per km (₹${farePerKmPaise / 100.0}) is below your minimum (₹${preferences.minFarePerKmPaise / 100.0}).",
                        passed = false,
                    )
                )
                hasFailure = true
            } else {
                reasons.add(
                    EvaluationReason(
                        code = "FARE_PER_KM_PASSED",
                        message = "Estimated fare per km meets your target.",
                        passed = true,
                    )
                )
            }
        }

        // Rule 9 & 10: Determine final outcome
        return when {
            hasFailure -> RideEvaluation(
                outcome = RideOutcome.NOT_RECOMMENDED,
                reasons = reasons,
                requiresDriverConfirmation = false,
            )
            farePaise == null || tripDistanceMeters == null -> RideEvaluation(
                outcome = RideOutcome.NEEDS_MORE_INFO,
                reasons = reasons + listOf(
                    EvaluationReason(
                        code = "INCOMPLETE_DATA",
                        message = "Recommendation based on incomplete information. Driver makes the final decision.",
                        passed = true,
                    )
                ),
                requiresDriverConfirmation = true,
            )
            else -> RideEvaluation(
                outcome = RideOutcome.RECOMMENDED,
                reasons = reasons,
                requiresDriverConfirmation = preferences.recommendationMode == RecommendationMode.MANUAL_CONFIRMATION,
            )
        }
    }
}
