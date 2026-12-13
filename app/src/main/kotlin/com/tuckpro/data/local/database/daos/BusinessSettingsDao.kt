package com.tuckpro.data.local.database.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tuckpro.data.local.database.entities.BusinessSettingsEntity
import kotlinx.coroutines.flow.Flow

/**
 * BusinessSettings Data Access Object
 * Handles database operations for business settings
 * Uses singleton pattern - only one record with ID = 1
 */
@Dao
interface BusinessSettingsDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSettings(settings: BusinessSettingsEntity)
    
    @Update
    suspend fun updateSettings(settings: BusinessSettingsEntity)
    
    @Query("SELECT * FROM business_settings WHERE id = 1")
    suspend fun getSettings(): BusinessSettingsEntity?
    
    @Query("SELECT * FROM business_settings WHERE id = 1")
    fun getSettingsFlow(): Flow<BusinessSettingsEntity?>
}
