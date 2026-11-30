package com.personalrideassistant.data.repository

import com.personalrideassistant.data.local.dao.RideOfferDao
import com.personalrideassistant.data.local.entity.RideOfferEntity
import com.personalrideassistant.domain.model.Platform

class RideOfferRepository(private val dao: RideOfferDao) {

    suspend fun insertOffer(offer: RideOfferEntity): Long {
        return dao.insert(offer)
    }

    suspend fun getOfferById(id: Long): RideOfferEntity? {
        return dao.getById(id)
    }

    suspend fun getAllOffers(): List<RideOfferEntity> {
        return dao.getAll()
    }

    suspend fun getOffersByPlatform(platform: Platform): List<RideOfferEntity> {
        return dao.getByPlatform(platform)
    }

    suspend fun getOffersByDateRange(startUtc: Long, endUtc: Long): List<RideOfferEntity> {
        return dao.getByDateRange(startUtc, endUtc)
    }

    suspend fun deleteOffer(offer: RideOfferEntity) {
        dao.delete(offer)
    }

    suspend fun deleteAllOffers() {
        dao.deleteAll()
    }
}
