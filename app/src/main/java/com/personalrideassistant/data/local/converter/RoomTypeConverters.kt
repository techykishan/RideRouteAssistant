package com.personalrideassistant.data.local.converter

import androidx.room.TypeConverter
import com.personalrideassistant.domain.model.OfferSource
import com.personalrideassistant.domain.model.Platform
import com.personalrideassistant.domain.model.PlatformStatus
import com.personalrideassistant.domain.model.RideOutcome
import com.personalrideassistant.domain.model.RideStatus

class RoomTypeConverters {
    @TypeConverter
    fun platformToString(platform: Platform): String = platform.name

    @TypeConverter
    fun stringToPlatform(value: String): Platform = Platform.valueOf(value)

    @TypeConverter
    fun rideOutcomeToString(outcome: RideOutcome): String = outcome.name

    @TypeConverter
    fun stringToRideOutcome(value: String): RideOutcome = RideOutcome.valueOf(value)

    @TypeConverter
    fun rideStatusToString(status: RideStatus): String = status.name

    @TypeConverter
    fun stringToRideStatus(value: String): RideStatus = RideStatus.valueOf(value)

    @TypeConverter
    fun offerSourceToString(source: OfferSource): String = source.name

    @TypeConverter
    fun stringToOfferSource(value: String): OfferSource = OfferSource.valueOf(value)

    @TypeConverter
    fun platformStatusToString(status: PlatformStatus): String = status.name

    @TypeConverter
    fun stringToPlatformStatus(value: String): PlatformStatus = PlatformStatus.valueOf(value)
}
