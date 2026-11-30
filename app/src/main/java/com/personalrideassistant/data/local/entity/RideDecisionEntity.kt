package com.personalrideassistant.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.personalrideassistant.domain.model.RideOutcome

@Entity(
    tableName = "ride_decisions",
    foreignKeys = [
        ForeignKey(
            entity = RideOfferEntity::class,
            parentColumns = ["id"],
            childColumns = ["offerId"],
            onDelete = ForeignKey.CASCADE,
        )
    ]
)
data class RideDecisionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val offerId: Long,
    val outcome: RideOutcome,
    val reasonsJson: String,
    val evaluatedAtUtc: Long,
    val rulesVersion: Int,
)
