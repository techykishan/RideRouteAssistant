package com.personalrideassistant.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.personalrideassistant.data.local.entity.PlatformStatusEntity

@Dao
interface PlatformStatusDao {
    @Insert
    suspend fun insert(status: PlatformStatusEntity)

    @Update
    suspend fun update(status: PlatformStatusEntity)

    @Query("SELECT * FROM platform_status WHERE platform = :platform")
    suspend fun getByPlatform(platform: String): PlatformStatusEntity?

    @Query("SELECT * FROM platform_status")
    suspend fun getAll(): List<PlatformStatusEntity>

    @Query("DELETE FROM platform_status")
    suspend fun deleteAll()
}
