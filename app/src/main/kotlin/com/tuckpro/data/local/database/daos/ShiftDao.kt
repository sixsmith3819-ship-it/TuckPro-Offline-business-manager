package com.tuckpro.data.local.database.daos

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tuckpro.data.local.database.entities.ShiftEntity
import kotlinx.coroutines.flow.Flow

/**
 * Shift Data Access Object
 * Handles database operations for employee shifts
 */
@Dao
interface ShiftDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShift(shift: ShiftEntity): Long
    
    @Update
    suspend fun updateShift(shift: ShiftEntity)
    
    @Delete
    suspend fun deleteShift(shift: ShiftEntity)
    
    @Query("SELECT * FROM shifts WHERE id = :shiftId")
    suspend fun getShiftById(shiftId: Long): ShiftEntity?
    
    @Query("SELECT * FROM shifts WHERE userId = :userId AND status = :status")
    suspend fun getUserOpenShift(userId: Long, status: String): ShiftEntity?
    
    @Query("SELECT * FROM shifts WHERE userId = :userId ORDER BY startTime DESC")
    suspend fun getShiftsByUser(userId: Long): List<ShiftEntity>
    
    @Query("SELECT * FROM shifts WHERE userId = :userId ORDER BY startTime DESC")
    fun getShiftsByUserFlow(userId: Long): Flow<List<ShiftEntity>>
    
    @Query("SELECT * FROM shifts WHERE startTime >= :startDate AND startTime < :endDate ORDER BY startTime DESC")
    suspend fun getShiftsByDateRange(startDate: Long, endDate: Long): List<ShiftEntity>
    
    @Query("SELECT * FROM shifts WHERE status = :status ORDER BY startTime DESC")
    suspend fun getShiftsByStatus(status: String): List<ShiftEntity>
    
    @Query("SELECT * FROM shifts WHERE userId = :userId AND startTime >= :startDate AND startTime < :endDate ORDER BY startTime DESC")
    suspend fun getUserShiftsByDateRange(userId: Long, startDate: Long, endDate: Long): List<ShiftEntity>
    
    @Query("SELECT * FROM shifts ORDER BY startTime DESC LIMIT :limit")
    suspend fun getRecentShifts(limit: Int = 20): List<ShiftEntity>
    
    @Query("SELECT SUM(totalSales) FROM shifts WHERE userId = :userId AND startTime >= :startDate AND startTime < :endDate")
    suspend fun getUserTotalSalesByDateRange(userId: Long, startDate: Long, endDate: Long): Long?
    
    @Query("SELECT AVG(totalSales) FROM shifts WHERE userId = :userId AND status = :status")
    suspend fun getUserAverageSalesPerShift(userId: Long, status: String): Double?
    
    @Query("SELECT COUNT(*) FROM shifts WHERE userId = :userId AND status = :status AND startTime >= :startDate AND startTime < :endDate")
    suspend fun getShiftCount(userId: Long, status: String, startDate: Long, endDate: Long): Int
}
