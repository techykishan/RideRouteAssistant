package com.personalrideassistant.data.repository

import com.personalrideassistant.data.local.dao.DriverPreferencesDao
import com.personalrideassistant.data.local.entity.DriverPreferencesEntity
import com.personalrideassistant.domain.model.DriverPreferences
import com.personalrideassistant.domain.model.Platform
import com.personalrideassistant.domain.model.RecommendationMode
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class PreferencesRepository(private val dao: DriverPreferencesDao) {

    suspend fun getPreferences(): DriverPreferences? {
        return dao.getPreferences()?.toDomain()
    }

    suspend fun savePreferences(prefs: DriverPreferences) {
        val entity = prefs.toEntity()
        val existing = dao.getPreferences()
        if (existing != null) {
            dao.update(entity)
        } else {
            dao.insert(entity)
        }
    }

    private fun DriverPreferencesEntity.toDomain(): DriverPreferences {
        val platforms = try {
            Json.decodeFromString<List<String>>(enabledPlatformsJson)
                .mapNotNull { Platform.values().find { p -> p.name == it } }
                .toSet()
        } catch (e: Exception) {
            emptySet()
        }

        return DriverPreferences(
            minFarePaise = minFarePaise,
            maxFarePaise = maxFarePaise,
            minTripDistanceMeters = minTripDistanceMeters,
            maxTripDistanceMeters = maxTripDistanceMeters,
            minFarePerKmPaise = minFarePerKmPaise,
            maxPickupDistanceMeters = maxPickupDistanceMeters,
            enabledPlatforms = platforms,
            recommendationMode = RecommendationMode.valueOf(recommendationMode),
            requireKnownFare = requireKnownFare,
            requireKnownDistance = requireKnownDistance,
        )
    }

    private fun DriverPreferences.toEntity(): DriverPreferencesEntity {
        val platformsJson = Json.encodeToString(enabledPlatforms.map { it.name })
        return DriverPreferencesEntity(
            id = 1,
            minFarePaise = minFarePaise,
            maxFarePaise = maxFarePaise,
            minTripDistanceMeters = minTripDistanceMeters,
            maxTripDistanceMeters = maxTripDistanceMeters,
            minFarePerKmPaise = minFarePerKmPaise,
            maxPickupDistanceMeters = maxPickupDistanceMeters,
            enabledPlatformsJson = platformsJson,
            recommendationMode = recommendationMode.name,
            requireKnownFare = requireKnownFare,
            requireKnownDistance = requireKnownDistance,
            updatedAtUtc = System.currentTimeMillis(),
        )
    }
}
