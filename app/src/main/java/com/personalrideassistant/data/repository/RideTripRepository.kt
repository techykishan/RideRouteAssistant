package com.personalrideassistant.data.repository

import com.personalrideassistant.data.local.dao.RideTripDao
import com.personalrideassistant.data.local.entity.RideTripEntity
import com.personalrideassistant.domain.model.Platform
import com.personalrideassistant.domain.model.RideStatus

class RideTripRepository(private val dao: RideTripDao) {

    suspend fun insertTrip(trip: RideTripEntity): Long {
        return dao.insert(trip)
    }

    suspend fun updateTrip(trip: RideTripEntity) {
        dao.update(trip)
    }

    suspend fun getTripById(id: Long): RideTripEntity? {
        return dao.getById(id)
    }

    suspend fun getAllTrips(): List<RideTripEntity> {
        return dao.getAll()
    }

    suspend fun getTripsByPlatform(platform: Platform): List<RideTripEntity> {
        return dao.getByPlatform(platform)
    }

    suspend fun getTripsByStatus(status: RideStatus): List<RideTripEntity> {
        return dao.getByStatus(status)
    }

    suspend fun getTripsByCompletionDateRange(startUtc: Long, endUtc: Long): List<RideTripEntity> {
        return dao.getByCompletionDateRange(startUtc, endUtc)
    }

    suspend fun getTotalEarnings(startUtc: Long, endUtc: Long): Long {
        return dao.getTotalEarningsPaise(startUtc, endUtc) ?: 0
    }

    suspend fun getTotalExpenses(startUtc: Long, endUtc: Long): Long {
        return dao.getTotalExpensesPaise(startUtc, endUtc) ?: 0
    }

    suspend fun getCompletedTripsCount(startUtc: Long, endUtc: Long): Int {
        return dao.getCompletedTripsCount(startUtc, endUtc)
    }

    suspend fun deleteTrip(trip: RideTripEntity) {
        dao.delete(trip)
    }

    suspend fun deleteAllTrips() {
        dao.deleteAll()
    }
}
