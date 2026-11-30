package com.personalrideassistant.feature.history

import com.personalrideassistant.domain.model.Platform
import com.personalrideassistant.domain.model.RideStatus
import java.time.LocalDate

data class RideFilter(
    val platform: Platform? = null,
    val status: RideStatus? = null,
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
)

data class RideSummary(
    val id: Long,
    val platform: Platform,
    val status: RideStatus,
    val farePaise: Long?,
    val distanceMeters: Long?,
    val createdAtUtc: Long,
)

data class RideDetail(
    val id: Long,
    val platform: Platform,
    val status: RideStatus,
    val farePaise: Long?,
    val tipPaise: Long,
    val expensePaise: Long,
    val distanceMeters: Long?,
    val notes: String?,
    val createdAtUtc: Long,
    val completedAtUtc: Long?,
)
