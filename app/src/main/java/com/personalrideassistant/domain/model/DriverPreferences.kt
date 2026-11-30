package com.personalrideassistant.domain.model

data class DriverPreferences(
    val minFarePaise: Long?,
    val maxFarePaise: Long?,
    val minTripDistanceMeters: Long?,
    val maxTripDistanceMeters: Long?,
    val minFarePerKmPaise: Long?,
    val maxPickupDistanceMeters: Long?,
    val enabledPlatforms: Set<Platform>,
    val recommendationMode: RecommendationMode,
    val requireKnownFare: Boolean,
    val requireKnownDistance: Boolean,
)
