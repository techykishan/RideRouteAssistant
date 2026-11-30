package com.personalrideassistant.data.local

import org.junit.Test
import com.personalrideassistant.data.local.entity.RideOfferEntity
import com.personalrideassistant.data.local.entity.DriverPreferencesEntity
import com.personalrideassistant.domain.model.Platform
import com.personalrideassistant.domain.model.OfferSource
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class EntitySerializationTest {

    @Test
    fun testRideOfferEntityCreation() {
        val offer = RideOfferEntity(
            id = 1,
            platform = Platform.UBER,
            farePaise = 25000,
            tripDistanceMeters = 8500,
            pickupDistanceMeters = 1200,
            estimatedDurationSeconds = 600,
            currencyCode = "INR",
            source = OfferSource.MANUAL,
            confidence = null,
            createdAtUtc = System.currentTimeMillis(),
            rawNotes = "Test offer",
        )

        assertEquals(Platform.UBER, offer.platform)
        assertEquals(25000, offer.farePaise)
        assertEquals("INR", offer.currencyCode)
        assertNotNull(offer.createdAtUtc)
    }

    @Test
    fun testDriverPreferencesEntityCreation() {
        val prefs = DriverPreferencesEntity(
            id = 1,
            minFarePaise = 10000,
            maxFarePaise = 50000,
            minTripDistanceMeters = 2000,
            maxTripDistanceMeters = null,
            minFarePerKmPaise = 2000,
            maxPickupDistanceMeters = 3000,
            enabledPlatformsJson = """["UBER","OLA","RAPIDO"]""",
            recommendationMode = "MANUAL_CONFIRMATION",
            requireKnownFare = true,
            requireKnownDistance = true,
            updatedAtUtc = System.currentTimeMillis(),
        )

        assertEquals(10000, prefs.minFarePaise)
        assertEquals(50000, prefs.maxFarePaise)
        assertEquals(true, prefs.requireKnownFare)
        assertNotNull(prefs.updatedAtUtc)
    }
}
