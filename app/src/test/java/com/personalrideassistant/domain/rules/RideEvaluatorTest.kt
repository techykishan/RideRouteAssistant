package com.personalrideassistant.domain.rules

import com.personalrideassistant.domain.model.DriverPreferences
import com.personalrideassistant.domain.model.Platform
import com.personalrideassistant.domain.model.RecommendationMode
import com.personalrideassistant.domain.model.RideOutcome
import org.junit.Test
import kotlin.test.assertEquals

class RideEvaluatorTest {

    private fun createPreferences(
        minFarePaise: Long? = 10000,
        maxFarePaise: Long? = 50000,
        minTripDistanceMeters: Long? = 2000,
        maxTripDistanceMeters: Long? = null,
        minFarePerKmPaise: Long? = 2000,
        maxPickupDistanceMeters: Long? = 3000,
        enabledPlatforms: Set<Platform> = setOf(Platform.UBER, Platform.OLA, Platform.RAPIDO),
        recommendationMode: RecommendationMode = RecommendationMode.MANUAL_CONFIRMATION,
        requireKnownFare: Boolean = true,
        requireKnownDistance: Boolean = true,
    ): DriverPreferences {
        return DriverPreferences(
            minFarePaise = minFarePaise,
            maxFarePaise = maxFarePaise,
            minTripDistanceMeters = minTripDistanceMeters,
            maxTripDistanceMeters = maxTripDistanceMeters,
            minFarePerKmPaise = minFarePerKmPaise,
            maxPickupDistanceMeters = maxPickupDistanceMeters,
            enabledPlatforms = enabledPlatforms,
            recommendationMode = recommendationMode,
            requireKnownFare = requireKnownFare,
            requireKnownDistance = requireKnownDistance,
        )
    }

    @Test
    fun testPlatformDisabled() {
        val prefs = createPreferences(enabledPlatforms = setOf(Platform.UBER))
        val eval = RideEvaluator.evaluate(
            platform = Platform.OLA,
            farePaise = 25000,
            tripDistanceMeters = 8500,
            pickupDistanceMeters = 1200,
            preferences = prefs,
        )

        assertEquals(RideOutcome.NOT_RECOMMENDED, eval.outcome)
        assertEquals(1, eval.reasons.size)
        assertEquals("PLATFORM_DISABLED", eval.reasons[0].code)
    }

    @Test
    fun testFareRequiredButMissing() {
        val prefs = createPreferences(requireKnownFare = true)
        val eval = RideEvaluator.evaluate(
            platform = Platform.UBER,
            farePaise = null,
            tripDistanceMeters = 8500,
            pickupDistanceMeters = 1200,
            preferences = prefs,
        )

        assertEquals(RideOutcome.NEEDS_MORE_INFO, eval.outcome)
    }

    @Test
    fun testDistanceRequiredButMissing() {
        val prefs = createPreferences(requireKnownDistance = true)
        val eval = RideEvaluator.evaluate(
            platform = Platform.UBER,
            farePaise = 25000,
            tripDistanceMeters = null,
            pickupDistanceMeters = 1200,
            preferences = prefs,
        )

        assertEquals(RideOutcome.NEEDS_MORE_INFO, eval.outcome)
    }

    @Test
    fun testMinFareNotMet() {
        val prefs = createPreferences(minFarePaise = 10000)
        val eval = RideEvaluator.evaluate(
            platform = Platform.UBER,
            farePaise = 5000,
            tripDistanceMeters = 8500,
            pickupDistanceMeters = 1200,
            preferences = prefs,
        )

        assertEquals(RideOutcome.NOT_RECOMMENDED, eval.outcome)
        assert(eval.reasons.any { it.code == "MIN_FARE_NOT_MET" })
    }

    @Test
    fun testMinFareExactlyMet() {
        val prefs = createPreferences(minFarePaise = 10000)
        val eval = RideEvaluator.evaluate(
            platform = Platform.UBER,
            farePaise = 10000,
            tripDistanceMeters = 8500,
            pickupDistanceMeters = 1200,
            preferences = prefs,
        )

        assert(eval.reasons.any { it.code == "MIN_FARE_PASSED" && it.passed })
    }

    @Test
    fun testMaxFareExceeded() {
        val prefs = createPreferences(maxFarePaise = 50000)
        val eval = RideEvaluator.evaluate(
            platform = Platform.UBER,
            farePaise = 55000,
            tripDistanceMeters = 8500,
            pickupDistanceMeters = 1200,
            preferences = prefs,
        )

        assertEquals(RideOutcome.NOT_RECOMMENDED, eval.outcome)
        assert(eval.reasons.any { it.code == "MAX_FARE_EXCEEDED" })
    }

    @Test
    fun testMaxFareExactlyMet() {
        val prefs = createPreferences(maxFarePaise = 50000)
        val eval = RideEvaluator.evaluate(
            platform = Platform.UBER,
            farePaise = 50000,
            tripDistanceMeters = 8500,
            pickupDistanceMeters = 1200,
            preferences = prefs,
        )

        assert(eval.reasons.any { it.code == "MAX_FARE_PASSED" && it.passed })
    }

    @Test
    fun testMinDistanceNotMet() {
        val prefs = createPreferences(minTripDistanceMeters = 2000)
        val eval = RideEvaluator.evaluate(
            platform = Platform.UBER,
            farePaise = 25000,
            tripDistanceMeters = 1500,
            pickupDistanceMeters = 1200,
            preferences = prefs,
        )

        assertEquals(RideOutcome.NOT_RECOMMENDED, eval.outcome)
        assert(eval.reasons.any { it.code == "MIN_DISTANCE_NOT_MET" })
    }

    @Test
    fun testMaxDistanceExceeded() {
        val prefs = createPreferences(maxTripDistanceMeters = 20000)
        val eval = RideEvaluator.evaluate(
            platform = Platform.UBER,
            farePaise = 25000,
            tripDistanceMeters = 25000,
            pickupDistanceMeters = 1200,
            preferences = prefs,
        )

        assertEquals(RideOutcome.NOT_RECOMMENDED, eval.outcome)
        assert(eval.reasons.any { it.code == "MAX_DISTANCE_EXCEEDED" })
    }

    @Test
    fun testPickupDistanceTooFar() {
        val prefs = createPreferences(maxPickupDistanceMeters = 3000)
        val eval = RideEvaluator.evaluate(
            platform = Platform.UBER,
            farePaise = 25000,
            tripDistanceMeters = 8500,
            pickupDistanceMeters = 5000,
            preferences = prefs,
        )

        assertEquals(RideOutcome.NOT_RECOMMENDED, eval.outcome)
        assert(eval.reasons.any { it.code == "PICKUP_TOO_FAR" })
    }

    @Test
    fun testFarePerKmNotMet() {
        val prefs = createPreferences(minFarePerKmPaise = 2000)
        val eval = RideEvaluator.evaluate(
            platform = Platform.UBER,
            farePaise = 10000,
            tripDistanceMeters = 10000,
            pickupDistanceMeters = 1200,
            preferences = prefs,
        )

        assertEquals(RideOutcome.NOT_RECOMMENDED, eval.outcome)
        assert(eval.reasons.any { it.code == "FARE_PER_KM_NOT_MET" })
    }

    @Test
    fun testFarePerKmPassed() {
        val prefs = createPreferences(minFarePerKmPaise = 2000)
        val eval = RideEvaluator.evaluate(
            platform = Platform.UBER,
            farePaise = 25000,
            tripDistanceMeters = 8500,
            pickupDistanceMeters = 1200,
            preferences = prefs,
        )

        assert(eval.reasons.any { it.code == "FARE_PER_KM_PASSED" && it.passed })
    }

    @Test
    fun testZeroDistanceHandling() {
        val prefs = createPreferences(minFarePerKmPaise = 2000)
        val eval = RideEvaluator.evaluate(
            platform = Platform.UBER,
            farePaise = 25000,
            tripDistanceMeters = 0,
            pickupDistanceMeters = 1200,
            preferences = prefs,
        )

        // Should not crash, should not evaluate fare/km
        assert(!eval.reasons.any { it.code == "FARE_PER_KM_NOT_MET" || it.code == "FARE_PER_KM_PASSED" })
    }

    @Test
    fun testRecommendedOutcome() {
        val prefs = createPreferences(
            minFarePaise = 10000,
            maxFarePaise = 50000,
            minTripDistanceMeters = 2000,
            minFarePerKmPaise = 2000,
            maxPickupDistanceMeters = 3000,
        )
        val eval = RideEvaluator.evaluate(
            platform = Platform.UBER,
            farePaise = 25000,
            tripDistanceMeters = 8500,
            pickupDistanceMeters = 1200,
            preferences = prefs,
        )

        assertEquals(RideOutcome.RECOMMENDED, eval.outcome)
    }

    @Test
    fun testNoRequiredFareOrDistance() {
        val prefs = createPreferences(
            requireKnownFare = false,
            requireKnownDistance = false,
        )
        val eval = RideEvaluator.evaluate(
            platform = Platform.UBER,
            farePaise = null,
            tripDistanceMeters = null,
            pickupDistanceMeters = 1200,
            preferences = prefs,
        )

        assertEquals(RideOutcome.RECOMMENDED, eval.outcome)
    }

    @Test
    fun testMultipleFailures() {
        val prefs = createPreferences(
            minFarePaise = 10000,
            maxFarePaise = 50000,
        )
        val eval = RideEvaluator.evaluate(
            platform = Platform.UBER,
            farePaise = 5000,
            tripDistanceMeters = 8500,
            pickupDistanceMeters = 1200,
            preferences = prefs,
        )

        assertEquals(RideOutcome.NOT_RECOMMENDED, eval.outcome)
        assert(eval.reasons.any { it.code == "MIN_FARE_NOT_MET" })
    }

    @Test
    fun testRecommendationModeManualConfirmation() {
        val prefs = createPreferences(recommendationMode = RecommendationMode.MANUAL_CONFIRMATION)
        val eval = RideEvaluator.evaluate(
            platform = Platform.UBER,
            farePaise = 25000,
            tripDistanceMeters = 8500,
            pickupDistanceMeters = 1200,
            preferences = prefs,
        )

        assertEquals(true, eval.requiresDriverConfirmation)
    }

    @Test
    fun testRecommendationModeRecommendOnly() {
        val prefs = createPreferences(recommendationMode = RecommendationMode.RECOMMEND_ONLY)
        val eval = RideEvaluator.evaluate(
            platform = Platform.UBER,
            farePaise = 25000,
            tripDistanceMeters = 8500,
            pickupDistanceMeters = 1200,
            preferences = prefs,
        )

        assertEquals(false, eval.requiresDriverConfirmation)
    }
}
