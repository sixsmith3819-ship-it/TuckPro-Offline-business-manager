package com.tuckpro.data.local.database.daos

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tuckpro.data.local.database.entities.StockMovementEntity
import kotlinx.coroutines.flow.Flow

/**
 * StockMovement Data Access Object
 * Handles database operations for stock movement history
 */
@Dao
interface StockMovementDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovement(movement: StockMovementEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovements(movements: List<StockMovementEntity>)
    
    @Delete
    suspend fun deleteMovement(movement: StockMovementEntity)
    
    @Query("SELECT * FROM stock_movements WHERE id = :movementId")
    suspend fun getMovementById(movementId: Long): StockMovementEntity?
    
    @Query("SELECT * FROM stock_movements WHERE productId = :productId ORDER BY createdAt DESC")
    suspend fun getMovementsByProduct(productId: Long): List<StockMovementEntity>
    
    @Query("SELECT * FROM stock_movements WHERE productId = :productId ORDER BY createdAt DESC")
    fun getMovementsByProductFlow(productId: Long): Flow<List<StockMovementEntity>>
    
    @Query("SELECT * FROM stock_movements WHERE userId = :userId ORDER BY createdAt DESC")
    suspend fun getMovementsByUser(userId: Long): List<StockMovementEntity>
    
    @Query("SELECT * FROM stock_movements WHERE movementType = :type ORDER BY createdAt DESC")
    suspend fun getMovementsByType(type: String): List<StockMovementEntity>
    
    @Query("SELECT * FROM stock_movements WHERE createdAt >= :startDate AND createdAt < :endDate ORDER BY createdAt DESC")
    suspend fun getMovementsByDateRange(startDate: Long, endDate: Long): List<StockMovementEntity>
    
    @Query("SELECT * FROM stock_movements WHERE productId = :productId AND createdAt >= :startDate AND createdAt < :endDate ORDER BY createdAt DESC")
    suspend fun getProductMovementsByDateRange(productId: Long, startDate: Long, endDate: Long): List<StockMovementEntity>
    
    @Query("SELECT * FROM stock_movements WHERE movementType = :type AND createdAt >= :startDate AND createdAt < :endDate ORDER BY createdAt DESC")
    suspend fun getMovementsByTypeAndDateRange(type: String, startDate: Long, endDate: Long): List<StockMovementEntity>
    
    @Query("SELECT * FROM stock_movements ORDER BY createdAt DESC LIMIT :limit")
    suspend fun getRecentMovements(limit: Int = 100): List<StockMovementEntity>
    
    @Query("SELECT * FROM stock_movements ORDER BY createdAt DESC LIMIT :limit")
    fun getRecentMovementsFlow(limit: Int = 100): Flow<List<StockMovementEntity>>
    
    @Query("SELECT SUM(quantity) FROM stock_movements WHERE productId = :productId AND movementType IN ('PURCHASE', 'ADJUSTMENT_IN', 'RETURN')")
    suspend fun getTotalStockIn(productId: Long): Int?
    
    @Query("SELECT SUM(quantity) FROM stock_movements WHERE productId = :productId AND movementType IN ('SALE', 'ADJUSTMENT_OUT', 'REVERSAL')")
    suspend fun getTotalStockOut(productId: Long): Int?
    
    @Query("SELECT COUNT(*) FROM stock_movements WHERE productId = :productId")
    suspend fun getMovementCountForProduct(productId: Long): Int
}
