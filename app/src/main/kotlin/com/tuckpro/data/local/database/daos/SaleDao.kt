package com.tuckpro.data.local.database.daos

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.tuckpro.data.local.database.entities.SaleEntity
import com.tuckpro.data.local.database.entities.SaleItemEntity
import kotlinx.coroutines.flow.Flow

/**
 * Sale Data Access Object
 * Handles database operations for sales transactions
 */
@Dao
interface SaleDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSale(sale: SaleEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSaleItem(saleItem: SaleItemEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSaleItems(saleItems: List<SaleItemEntity>)
    
    @Update
    suspend fun updateSale(sale: SaleEntity)
    
    @Delete
    suspend fun deleteSale(sale: SaleEntity)
    
    @Query("SELECT * FROM sales WHERE id = :saleId")
    suspend fun getSaleById(saleId: Long): SaleEntity?
    
    @Query("SELECT * FROM sales WHERE transactionNumber = :transactionNumber")
    suspend fun getSaleByTransactionNumber(transactionNumber: String): SaleEntity?
    
    @Query("SELECT * FROM sales WHERE userId = :userId ORDER BY createdAt DESC")
    suspend fun getSalesByUser(userId: Long): List<SaleEntity>
    
    @Query("SELECT * FROM sales WHERE userId = :userId ORDER BY createdAt DESC")
    fun getSalesByUserFlow(userId: Long): Flow<List<SaleEntity>>
    
    @Query("SELECT * FROM sales WHERE createdAt >= :startDate AND createdAt < :endDate ORDER BY createdAt DESC")
    suspend fun getSalesByDateRange(startDate: Long, endDate: Long): List<SaleEntity>
    
    @Query("SELECT * FROM sales WHERE status = :status ORDER BY createdAt DESC")
    suspend fun getSalesByStatus(status: String): List<SaleEntity>
    
    @Query("SELECT * FROM sales ORDER BY createdAt DESC LIMIT :limit")
    suspend fun getRecentSales(limit: Int = 20): List<SaleEntity>
    
    @Query("SELECT * FROM sales ORDER BY createdAt DESC LIMIT :limit")
    fun getRecentSalesFlow(limit: Int = 20): Flow<List<SaleEntity>>
    
    @Query("SELECT * FROM sale_items WHERE saleId = :saleId")
    suspend fun getSaleItems(saleId: Long): List<SaleItemEntity>
    
    @Query("SELECT * FROM sale_items WHERE saleId = :saleId")
    fun getSaleItemsFlow(saleId: Long): Flow<List<SaleItemEntity>>
    
    @Query("SELECT SUM(totalAmount) FROM sales WHERE status = :status AND createdAt >= :startDate AND createdAt < :endDate")
    suspend fun getTotalSaleAmount(status: String, startDate: Long, endDate: Long): Long?
    
    @Query("SELECT COUNT(*) FROM sales WHERE status = :status AND createdAt >= :startDate AND createdAt < :endDate")
    suspend fun getSaleCount(status: String, startDate: Long, endDate: Long): Int
    
    @Query("SELECT SUM(quantity) FROM sale_items WHERE saleId IN (SELECT id FROM sales WHERE createdAt >= :startDate AND createdAt < :endDate)")
    suspend fun getTotalItemsSold(startDate: Long, endDate: Long): Int?
    
    @Query("SELECT * FROM sales ORDER BY createdAt DESC")
    fun getAllSalesFlow(): Flow<List<SaleEntity>>
    
    @Query("SELECT * FROM sales WHERE status = 'COMPLETED' ORDER BY createdAt DESC")
    fun getCompletedSalesFlow(): Flow<List<SaleEntity>>
    
    @Query("SELECT * FROM sales WHERE status = 'REVERSED' ORDER BY createdAt DESC")
    suspend fun getReversedSales(): List<SaleEntity>
    
    @Query("SELECT * FROM sales WHERE paymentMethod = :method ORDER BY createdAt DESC")
    suspend fun getSalesByPaymentMethod(method: String): List<SaleEntity>
    
    // Transaction for atomic insertion of sale and items
    @Transaction
    suspend fun insertSaleWithItems(sale: SaleEntity, items: List<SaleItemEntity>): Long {
        val saleId = insertSale(sale)
        insertSaleItems(items.map { it.copy(saleId = saleId) })
        return saleId
    }
}
