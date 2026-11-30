package com.personalrideassistant.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.personalrideassistant.data.local.entity.DriverPreferencesEntity

@Dao
interface DriverPreferencesDao {
    @Insert
    suspend fun insert(prefs: DriverPreferencesEntity)

    @Update
    suspend fun update(prefs: DriverPreferencesEntity)

    @Query("SELECT * FROM driver_preferences WHERE id = 1")
    suspend fun getPreferences(): DriverPreferencesEntity?

    @Query("DELETE FROM driver_preferences")
    suspend fun deleteAll()
}
