package com.personalrideassistant.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.personalrideassistant.data.local.entity.RideTripEntity
import com.personalrideassistant.domain.model.Platform
import com.personalrideassistant.domain.model.RideStatus

@Dao
interface RideTripDao {
    @Insert
    suspend fun insert(trip: RideTripEntity): Long

    @Update
    suspend fun update(trip: RideTripEntity)

    @Query("SELECT * FROM ride_trips WHERE id = :id")
    suspend fun getById(id: Long): RideTripEntity?

    @Query("SELECT * FROM ride_trips ORDER BY createdAtUtc DESC")
    suspend fun getAll(): List<RideTripEntity>

    @Query("SELECT * FROM ride_trips WHERE platform = :platform ORDER BY createdAtUtc DESC")
    suspend fun getByPlatform(platform: Platform): List<RideTripEntity>

    @Query("SELECT * FROM ride_trips WHERE status = :status ORDER BY createdAtUtc DESC")
    suspend fun getByStatus(status: RideStatus): List<RideTripEntity>

    @Query("""
        SELECT * FROM ride_trips
        WHERE completedAtUtc >= :startUtc AND completedAtUtc < :endUtc
        ORDER BY completedAtUtc DESC
    """)
    suspend fun getByCompletionDateRange(startUtc: Long, endUtc: Long): List<RideTripEntity>

    @Query("""
        SELECT SUM(actualFarePaise) FROM ride_trips
        WHERE status = 'COMPLETED' AND completedAtUtc >= :startUtc AND completedAtUtc < :endUtc
    """)
    suspend fun getTotalEarningsPaise(startUtc: Long, endUtc: Long): Long?

    @Query("""
        SELECT SUM(expensePaise) FROM ride_trips
        WHERE completedAtUtc >= :startUtc AND completedAtUtc < :endUtc
    """)
    suspend fun getTotalExpensesPaise(startUtc: Long, endUtc: Long): Long?

    @Query("""
        SELECT COUNT(*) FROM ride_trips
        WHERE status = 'COMPLETED' AND completedAtUtc >= :startUtc AND completedAtUtc < :endUtc
    """)
    suspend fun getCompletedTripsCount(startUtc: Long, endUtc: Long): Int

    @Delete
    suspend fun delete(trip: RideTripEntity)

    @Query("DELETE FROM ride_trips")
    suspend fun deleteAll()
}
