package com.personalrideassistant.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.personalrideassistant.domain.model.PlatformStatus

@Entity(tableName = "platform_status")
data class PlatformStatusEntity(
    @PrimaryKey
    val platform: String,
    val status: PlatformStatus,
    val lastSyncAtUtc: Long?,
    val capabilitySummary: String,
    val lastErrorMessage: String?,
)
