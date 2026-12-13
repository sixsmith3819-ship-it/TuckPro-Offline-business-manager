package com.tuckpro.data.local.database.daos

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tuckpro.data.local.database.entities.ProductEntity
import kotlinx.coroutines.flow.Flow

/**
 * Product Data Access Object
 * Handles database operations for products
 */
@Dao
interface ProductDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity): Long
    
    @Update
    suspend fun updateProduct(product: ProductEntity)
    
    @Delete
    suspend fun deleteProduct(product: ProductEntity)
    
    @Query("SELECT * FROM products WHERE id = :productId")
    suspend fun getProductById(productId: Long): ProductEntity?
    
    @Query("SELECT * FROM products WHERE id = :productId")
    fun getProductByIdFlow(productId: Long): Flow<ProductEntity?>
    
    @Query("SELECT * FROM products WHERE isActive = 1 ORDER BY name ASC")
    suspend fun getAllActiveProducts(): List<ProductEntity>
    
    @Query("SELECT * FROM products WHERE isActive = 1 ORDER BY name ASC")
    fun getAllActiveProductsFlow(): Flow<List<ProductEntity>>
    
    @Query("SELECT * FROM products WHERE isActive = 1 AND categoryId = :categoryId ORDER BY name ASC")
    suspend fun getProductsByCategory(categoryId: Long): List<ProductEntity>
    
    @Query("SELECT * FROM products WHERE isActive = 1 AND categoryId = :categoryId ORDER BY name ASC")
    fun getProductsByCategoryFlow(categoryId: Long): Flow<List<ProductEntity>>
    
    @Query("SELECT * FROM products WHERE isActive = 1 AND name LIKE '%' || :query || '%' ORDER BY name ASC")
    suspend fun searchProducts(query: String): List<ProductEntity>
    
    @Query("SELECT * FROM products WHERE isActive = 1 AND name LIKE '%' || :query || '%' ORDER BY name ASC")
    fun searchProductsFlow(query: String): Flow<List<ProductEntity>>
    
    @Query("SELECT * FROM products WHERE isActive = 1 AND currentStock <= minimumStock ORDER BY currentStock ASC")
    suspend fun getLowStockProducts(): List<ProductEntity>
    
    @Query("SELECT * FROM products WHERE isActive = 1 AND currentStock <= minimumStock ORDER BY currentStock ASC")
    fun getLowStockProductsFlow(): Flow<List<ProductEntity>>
    
    @Query("UPDATE products SET currentStock = :newStock, updatedAt = :timestamp WHERE id = :productId")
    suspend fun updateStock(productId: Long, newStock: Int, timestamp: Long = System.currentTimeMillis())
    
    @Query("SELECT COUNT(*) FROM products WHERE isActive = 1")
    suspend fun getActiveProductCount(): Int
    
    @Query("SELECT SUM(currentStock * costPrice) FROM products WHERE isActive = 1")
    suspend fun getTotalInventoryValue(): Long?
    
    @Query("SELECT * FROM products ORDER BY updatedAt DESC LIMIT :limit")
    suspend fun getRecentlyUpdatedProducts(limit: Int = 10): List<ProductEntity>
}
