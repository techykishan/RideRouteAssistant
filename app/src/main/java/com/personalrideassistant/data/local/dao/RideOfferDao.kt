package com.personalrideassistant.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.personalrideassistant.data.local.entity.RideOfferEntity
import com.personalrideassistant.domain.model.Platform

@Dao
interface RideOfferDao {
    @Insert
    suspend fun insert(offer: RideOfferEntity): Long

    @Query("SELECT * FROM ride_offers WHERE id = :id")
    suspend fun getById(id: Long): RideOfferEntity?

    @Query("SELECT * FROM ride_offers ORDER BY createdAtUtc DESC")
    suspend fun getAll(): List<RideOfferEntity>

    @Query("SELECT * FROM ride_offers WHERE platform = :platform ORDER BY createdAtUtc DESC")
    suspend fun getByPlatform(platform: Platform): List<RideOfferEntity>

    @Query("""
        SELECT * FROM ride_offers
        WHERE createdAtUtc >= :startUtc AND createdAtUtc < :endUtc
        ORDER BY createdAtUtc DESC
    """)
    suspend fun getByDateRange(startUtc: Long, endUtc: Long): List<RideOfferEntity>

    @Delete
    suspend fun delete(offer: RideOfferEntity)

    @Query("DELETE FROM ride_offers")
    suspend fun deleteAll()
}
