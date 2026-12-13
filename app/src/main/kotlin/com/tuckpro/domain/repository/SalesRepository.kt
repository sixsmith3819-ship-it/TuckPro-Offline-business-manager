package com.tuckpro.domain.repository

import com.tuckpro.data.local.database.daos.SaleDao
import com.tuckpro.data.local.database.entities.SaleEntity
import com.tuckpro.data.local.database.entities.SaleItemEntity
import kotlinx.coroutines.flow.Flow

/**
 * Sales Repository Interface
 * Defines contract for sales data operations
 */
interface ISalesRepository {
    
    suspend fun createSale(sale: SaleEntity): Long
    
    suspend fun updateSale(sale: SaleEntity)
    
    suspend fun getSaleById(saleId: Long): SaleEntity?
    
    suspend fun getSalesByDateRange(startDate: Long, endDate: Long): List<SaleEntity>
    
    suspend fun getCompletedSalesByDateRange(startDate: Long, endDate: Long): List<SaleEntity>
    
    suspend fun getSaleItems(saleId: Long): List<SaleItemEntity>
    
    suspend fun getTotalSaleRevenue(startDate: Long, endDate: Long): Long
    
    suspend fun getSaleCount(startDate: Long, endDate: Long): Int
    
    fun getCompletedSalesFlow(): Flow<List<SaleEntity>>
    
    suspend fun getAllSales(): List<SaleEntity>
}

/**
 * Sales Repository Implementation
 */
class SalesRepository(
    private val saleDao: SaleDao
) : ISalesRepository {
    
    override suspend fun createSale(sale: SaleEntity): Long {
        return saleDao.insertSale(sale)
    }
    
    override suspend fun updateSale(sale: SaleEntity) {
        saleDao.updateSale(sale)
    }
    
    override suspend fun getSaleById(saleId: Long): SaleEntity? {
        return saleDao.getSaleById(saleId)
    }
    
    override suspend fun getSalesByDateRange(startDate: Long, endDate: Long): List<SaleEntity> {
        return saleDao.getSalesByDateRange(startDate, endDate)
    }
    
    override suspend fun getCompletedSalesByDateRange(startDate: Long, endDate: Long): List<SaleEntity> {
        return saleDao.getSalesByDateRange(startDate, endDate)
            .filter { it.status == SaleEntity.STATUS_COMPLETED }
    }
    
    override suspend fun getSaleItems(saleId: Long): List<SaleItemEntity> {
        return saleDao.getSaleItems(saleId)
    }
    
    override suspend fun getTotalSaleRevenue(startDate: Long, endDate: Long): Long {
        val total = saleDao.getTotalSaleAmount(SaleEntity.STATUS_COMPLETED, startDate, endDate)
        return total ?: 0L
    }
    
    override suspend fun getSaleCount(startDate: Long, endDate: Long): Int {
        return saleDao.getSaleCount(SaleEntity.STATUS_COMPLETED, startDate, endDate)
    }
    
    override fun getCompletedSalesFlow(): Flow<List<SaleEntity>> {
        return saleDao.getCompletedSalesFlow()
    }
    
    override suspend fun getAllSales(): List<SaleEntity> {
        return saleDao.getRecentSales(10000)
    }
}
