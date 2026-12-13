package com.tuckpro.data.local.database.daos

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tuckpro.data.local.database.entities.SupplierEntity
import kotlinx.coroutines.flow.Flow

/**
 * Supplier Data Access Object
 * Handles database operations for suppliers
 */
@Dao
interface SupplierDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupplier(supplier: SupplierEntity): Long
    
    @Update
    suspend fun updateSupplier(supplier: SupplierEntity)
    
    @Delete
    suspend fun deleteSupplier(supplier: SupplierEntity)
    
    @Query("SELECT * FROM suppliers WHERE id = :supplierId")
    suspend fun getSupplierById(supplierId: Long): SupplierEntity?
    
    @Query("SELECT * FROM suppliers WHERE id = :supplierId")
    fun getSupplierByIdFlow(supplierId: Long): Flow<SupplierEntity?>
    
    @Query("SELECT * FROM suppliers WHERE isActive = 1 ORDER BY name ASC")
    suspend fun getAllActiveSuppliers(): List<SupplierEntity>
    
    @Query("SELECT * FROM suppliers WHERE isActive = 1 ORDER BY name ASC")
    fun getAllActiveSuppliersFlow(): Flow<List<SupplierEntity>>
    
    @Query("SELECT * FROM suppliers WHERE isActive = 1 AND name LIKE '%' || :query || '%' ORDER BY name ASC")
    suspend fun searchSuppliers(query: String): List<SupplierEntity>
    
    @Query("SELECT * FROM suppliers WHERE isActive = 1 AND name LIKE '%' || :query || '%' ORDER BY name ASC")
    fun searchSuppliersFlow(query: String): Flow<List<SupplierEntity>>
    
    @Query("SELECT * FROM suppliers ORDER BY updatedAt DESC LIMIT :limit")
    suspend fun getRecentlyUpdatedSuppliers(limit: Int = 10): List<SupplierEntity>
    
    @Query("SELECT COUNT(*) FROM suppliers WHERE isActive = 1")
    suspend fun getActiveSuppliersCount(): Int
}
