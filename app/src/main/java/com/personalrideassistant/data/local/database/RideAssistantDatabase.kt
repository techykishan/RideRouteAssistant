package com.personalrideassistant.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.personalrideassistant.data.local.converter.RoomTypeConverters
import com.personalrideassistant.data.local.dao.DriverPreferencesDao
import com.personalrideassistant.data.local.dao.PlatformStatusDao
import com.personalrideassistant.data.local.dao.RideDecisionDao
import com.personalrideassistant.data.local.dao.RideOfferDao
import com.personalrideassistant.data.local.dao.RideTripDao
import com.personalrideassistant.data.local.entity.DriverPreferencesEntity
import com.personalrideassistant.data.local.entity.PlatformStatusEntity
import com.personalrideassistant.data.local.entity.RideDecisionEntity
import com.personalrideassistant.data.local.entity.RideOfferEntity
import com.personalrideassistant.data.local.entity.RideTripEntity

@Database(
    entities = [
        RideOfferEntity::class,
        RideDecisionEntity::class,
        RideTripEntity::class,
        DriverPreferencesEntity::class,
        PlatformStatusEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(RoomTypeConverters::class)
abstract class RideAssistantDatabase : RoomDatabase() {
    abstract fun rideOfferDao(): RideOfferDao
    abstract fun rideDecisionDao(): RideDecisionDao
    abstract fun rideTripDao(): RideTripDao
    abstract fun driverPreferencesDao(): DriverPreferencesDao
    abstract fun platformStatusDao(): PlatformStatusDao

    companion object {
        @Volatile
        private var INSTANCE: RideAssistantDatabase? = null

        fun getInstance(context: Context): RideAssistantDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RideAssistantDatabase::class.java,
                    "ride_assistant.db",
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
