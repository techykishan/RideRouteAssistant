package com.personalrideassistant.core.export

import com.personalrideassistant.data.local.entity.DriverPreferencesEntity
import com.personalrideassistant.data.local.entity.RideTripEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class BackupData(
    val version: Int = 1,
    val exportedAt: Long,
    val rides: List<RideBackup>,
    val preferences: PreferencesBackup?,
)

@Serializable
data class RideBackup(
    val id: Long,
    val platform: String,
    val status: String,
    val farePaise: Long?,
    val tipPaise: Long,
    val expensePaise: Long,
    val distanceMeters: Long?,
    val notes: String?,
    val createdAtUtc: Long,
    val completedAtUtc: Long?,
)

@Serializable
data class PreferencesBackup(
    val minFarePaise: Long?,
    val maxFarePaise: Long?,
    val minTripDistanceMeters: Long?,
    val maxTripDistanceMeters: Long?,
    val minFarePerKmPaise: Long?,
    val maxPickupDistanceMeters: Long?,
    val enabledPlatformsJson: String,
    val recommendationMode: String,
    val requireKnownFare: Boolean,
    val requireKnownDistance: Boolean,
)

object JsonExporter {
    fun buildJson(trips: List<RideTripEntity>, prefs: DriverPreferencesEntity?): String {
        val ridesBackup = trips.map { trip ->
            RideBackup(
                id = trip.id,
                platform = trip.platform.name,
                status = trip.status.name,
                farePaise = trip.actualFarePaise,
                tipPaise = trip.tipPaise,
                expensePaise = trip.expensePaise,
                distanceMeters = trip.actualDistanceMeters,
                notes = trip.notes,
                createdAtUtc = trip.createdAtUtc,
                completedAtUtc = trip.completedAtUtc,
            )
        }

        val prefsBackup = prefs?.let {
            PreferencesBackup(
                minFarePaise = it.minFarePaise,
                maxFarePaise = it.maxFarePaise,
                minTripDistanceMeters = it.minTripDistanceMeters,
                maxTripDistanceMeters = it.maxTripDistanceMeters,
                minFarePerKmPaise = it.minFarePerKmPaise,
                maxPickupDistanceMeters = it.maxPickupDistanceMeters,
                enabledPlatformsJson = it.enabledPlatformsJson,
                recommendationMode = it.recommendationMode,
                requireKnownFare = it.requireKnownFare,
                requireKnownDistance = it.requireKnownDistance,
            )
        }

        val backup = BackupData(
            exportedAt = System.currentTimeMillis(),
            rides = ridesBackup,
            preferences = prefsBackup,
        )

        return Json.encodeToString(backup)
    }
}

object JsonImporter {
    fun parseJson(jsonString: String): Result<BackupData> {
        return try {
            val backup = Json.decodeFromString<BackupData>(jsonString)
            if (backup.rides.isEmpty() && backup.preferences == null) {
                Result.failure(Exception("Backup file is empty"))
            } else {
                Result.success(backup)
            }
        } catch (e: Exception) {
            Result.failure(Exception("Invalid backup file format: ${e.message}"))
        }
    }
}
