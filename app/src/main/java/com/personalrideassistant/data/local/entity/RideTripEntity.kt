package com.personalrideassistant.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.personalrideassistant.domain.model.Platform
import com.personalrideassistant.domain.model.RideStatus

@Entity(tableName = "ride_trips")
data class RideTripEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val offerId: Long?,
    val platform: Platform,
    val status: RideStatus,
    val startedAtUtc: Long?,
    val completedAtUtc: Long?,
    val actualFarePaise: Long?,
    val tipPaise: Long = 0,
    val expensePaise: Long = 0,
    val actualDistanceMeters: Long?,
    val notes: String?,
    val createdAtUtc: Long,
)
