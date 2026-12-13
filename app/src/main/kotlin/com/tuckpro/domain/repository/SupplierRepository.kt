package com.tuckpro.domain.repository

import com.tuckpro.data.local.database.daos.SupplierDao
import com.tuckpro.data.local.database.entities.SupplierEntity
import kotlinx.coroutines.flow.Flow

/**
 * Supplier Repository Interface
 * Defines contract for supplier data operations
 */
interface ISupplierRepository {
    
    suspend fun createSupplier(supplier: SupplierEntity): Long
    
    suspend fun updateSupplier(supplier: SupplierEntity)
    
    suspend fun getSupplierById(supplierId: Long): SupplierEntity?
    
    fun getSupplierByIdFlow(supplierId: Long): Flow<SupplierEntity?>
    
    suspend fun getAllActiveSuppliers(): List<SupplierEntity>
    
    fun getAllActiveSuppliersFlow(): Flow<List<SupplierEntity>>
    
    suspend fun searchSuppliers(query: String): List<SupplierEntity>
    
    fun searchSuppliersFlow(query: String): Flow<List<SupplierEntity>>
    
    suspend fun getRecentlyUpdatedSuppliers(limit: Int = 10): List<SupplierEntity>
    
    suspend fun getActiveSuppliersCount(): Int
}

/**
 * Supplier Repository Implementation
 */
class SupplierRepository(
    private val supplierDao: SupplierDao
) : ISupplierRepository {
    
    override suspend fun createSupplier(supplier: SupplierEntity): Long {
        return supplierDao.insertSupplier(supplier)
    }
    
    override suspend fun updateSupplier(supplier: SupplierEntity) {
        supplierDao.updateSupplier(supplier)
    }
    
    override suspend fun getSupplierById(supplierId: Long): SupplierEntity? {
        return supplierDao.getSupplierById(supplierId)
    }
    
    override fun getSupplierByIdFlow(supplierId: Long): Flow<SupplierEntity?> {
        return supplierDao.getSupplierByIdFlow(supplierId)
    }
    
    override suspend fun getAllActiveSuppliers(): List<SupplierEntity> {
        return supplierDao.getAllActiveSuppliers()
    }
    
    override fun getAllActiveSuppliersFlow(): Flow<List<SupplierEntity>> {
        return supplierDao.getAllActiveSuppliersFlow()
    }
    
    override suspend fun searchSuppliers(query: String): List<SupplierEntity> {
        return supplierDao.searchSuppliers(query)
    }
    
    override fun searchSuppliersFlow(query: String): Flow<List<SupplierEntity>> {
        return supplierDao.searchSuppliersFlow(query)
    }
    
    override suspend fun getRecentlyUpdatedSuppliers(limit: Int): List<SupplierEntity> {
        return supplierDao.getRecentlyUpdatedSuppliers(limit)
    }
    
    override suspend fun getActiveSuppliersCount(): Int {
        return supplierDao.getActiveSuppliersCount()
    }
}
