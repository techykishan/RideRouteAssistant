package com.personalrideassistant.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.personalrideassistant.domain.model.OfferSource
import com.personalrideassistant.domain.model.Platform

@Entity(tableName = "ride_offers")
data class RideOfferEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val platform: Platform,
    val farePaise: Long?,
    val tripDistanceMeters: Long?,
    val pickupDistanceMeters: Long?,
    val estimatedDurationSeconds: Long?,
    val currencyCode: String = "INR",
    val source: OfferSource,
    val confidence: Double?,
    val createdAtUtc: Long,
    val rawNotes: String?,
)
