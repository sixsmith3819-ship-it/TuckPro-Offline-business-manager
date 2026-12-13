package com.tuckpro.data.local.database.daos

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.tuckpro.data.local.database.entities.PurchaseEntity
import com.tuckpro.data.local.database.entities.PurchaseItemEntity
import kotlinx.coroutines.flow.Flow

/**
 * Purchase Data Access Object
 * Handles database operations for stock purchases
 */
@Dao
interface PurchaseDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchase(purchase: PurchaseEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchaseItem(item: PurchaseItemEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchaseItems(items: List<PurchaseItemEntity>)
    
    @Update
    suspend fun updatePurchase(purchase: PurchaseEntity)
    
    @Delete
    suspend fun deletePurchase(purchase: PurchaseEntity)
    
    @Query("SELECT * FROM purchases WHERE id = :purchaseId")
    suspend fun getPurchaseById(purchaseId: Long): PurchaseEntity?
    
    @Query("SELECT * FROM purchases WHERE supplierId = :supplierId ORDER BY createdAt DESC")
    suspend fun getPurchasesBySupplier(supplierId: Long): List<PurchaseEntity>
    
    @Query("SELECT * FROM purchases WHERE userId = :userId ORDER BY createdAt DESC")
    suspend fun getPurchasesByUser(userId: Long): List<PurchaseEntity>
    
    @Query("SELECT * FROM purchases WHERE createdAt >= :startDate AND createdAt < :endDate ORDER BY createdAt DESC")
    suspend fun getPurchasesByDateRange(startDate: Long, endDate: Long): List<PurchaseEntity>
    
    @Query("SELECT * FROM purchases ORDER BY createdAt DESC LIMIT :limit")
    suspend fun getRecentPurchases(limit: Int = 20): List<PurchaseEntity>
    
    @Query("SELECT * FROM purchases ORDER BY createdAt DESC LIMIT :limit")
    fun getRecentPurchasesFlow(limit: Int = 20): Flow<List<PurchaseEntity>>
    
    @Query("SELECT * FROM purchase_items WHERE purchaseId = :purchaseId")
    suspend fun getPurchaseItems(purchaseId: Long): List<PurchaseItemEntity>
    
    @Query("SELECT * FROM purchase_items WHERE purchaseId = :purchaseId")
    fun getPurchaseItemsFlow(purchaseId: Long): Flow<List<PurchaseItemEntity>>
    
    @Query("SELECT SUM(totalAmount) FROM purchases WHERE createdAt >= :startDate AND createdAt < :endDate")
    suspend fun getTotalPurchaseAmount(startDate: Long, endDate: Long): Long?
    
    @Query("SELECT COUNT(*) FROM purchases WHERE createdAt >= :startDate AND createdAt < :endDate")
    suspend fun getPurchaseCount(startDate: Long, endDate: Long): Int
    
    // Transaction for atomic insertion of purchase and items
    @Transaction
    suspend fun insertPurchaseWithItems(purchase: PurchaseEntity, items: List<PurchaseItemEntity>): Long {
        val purchaseId = insertPurchase(purchase)
        insertPurchaseItems(items.map { it.copy(purchaseId = purchaseId) })
        return purchaseId
    }
}
