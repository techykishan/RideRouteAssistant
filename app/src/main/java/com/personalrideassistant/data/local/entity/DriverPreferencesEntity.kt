package com.personalrideassistant.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.personalrideassistant.domain.model.Platform

@Entity(tableName = "driver_preferences")
data class DriverPreferencesEntity(
    @PrimaryKey
    val id: Int = 1,
    val minFarePaise: Long?,
    val maxFarePaise: Long?,
    val minTripDistanceMeters: Long?,
    val maxTripDistanceMeters: Long?,
    val minFarePerKmPaise: Long?,
    val maxPickupDistanceMeters: Long?,
    val enabledPlatformsJson: String,
    val recommendationMode: String,
    val requireKnownFare: Boolean = false,
    val requireKnownDistance: Boolean = false,
    val updatedAtUtc: Long,
)
