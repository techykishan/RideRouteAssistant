package com.personalrideassistant.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.personalrideassistant.data.local.entity.RideDecisionEntity

@Dao
interface RideDecisionDao {
    @Insert
    suspend fun insert(decision: RideDecisionEntity): Long

    @Query("SELECT * FROM ride_decisions WHERE id = :id")
    suspend fun getById(id: Long): RideDecisionEntity?

    @Query("SELECT * FROM ride_decisions WHERE offerId = :offerId")
    suspend fun getByOfferId(offerId: Long): RideDecisionEntity?

    @Query("SELECT * FROM ride_decisions ORDER BY evaluatedAtUtc DESC")
    suspend fun getAll(): List<RideDecisionEntity>

    @Delete
    suspend fun delete(decision: RideDecisionEntity)

    @Query("DELETE FROM ride_decisions")
    suspend fun deleteAll()
}
