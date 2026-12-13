package com.tuckpro.domain.repository

import com.tuckpro.data.local.database.daos.SaleDao
import com.tuckpro.data.local.database.entities.SaleEntity
import com.tuckpro.data.local.database.entities.SaleItemEntity
import kotlinx.coroutines.flow.Flow

/**
 * Sale Repository Interface
 * Defines contract for sales data operations
 */
interface ISaleRepository {
    
    suspend fun createSale(sale: SaleEntity, items: List<SaleItemEntity>): Long
    
    suspend fun getSaleById(saleId: Long): SaleEntity?
    
    suspend fun getSaleByTransactionNumber(transactionNumber: String): SaleEntity?
    
    suspend fun getSalesByUser(userId: Long): List<SaleEntity>
    
    fun getSalesByUserFlow(userId: Long): Flow<List<SaleEntity>>
    
    suspend fun getSalesByDateRange(startDate: Long, endDate: Long): List<SaleEntity>
    
    suspend fun getRecentSales(limit: Int = 20): List<SaleEntity>
    
    fun getRecentSalesFlow(limit: Int = 20): Flow<List<SaleEntity>>
    
    suspend fun getSaleItems(saleId: Long): List<SaleItemEntity>
    
    suspend fun getTotalSaleAmount(startDate: Long, endDate: Long): Long?
    
    suspend fun getSaleCount(startDate: Long, endDate: Long): Int
    
    suspend fun getTotalItemsSold(startDate: Long, endDate: Long): Int?
}

/**
 * Sale Repository Implementation
 */
class SaleRepository(
    private val saleDao: SaleDao
) : ISaleRepository {
    
    override suspend fun createSale(sale: SaleEntity, items: List<SaleItemEntity>): Long {
        return saleDao.insertSaleWithItems(sale, items)
    }
    
    override suspend fun getSaleById(saleId: Long): SaleEntity? {
        return saleDao.getSaleById(saleId)
    }
    
    override suspend fun getSaleByTransactionNumber(transactionNumber: String): SaleEntity? {
        return saleDao.getSaleByTransactionNumber(transactionNumber)
    }
    
    override suspend fun getSalesByUser(userId: Long): List<SaleEntity> {
        return saleDao.getSalesByUser(userId)
    }
    
    override fun getSalesByUserFlow(userId: Long): Flow<List<SaleEntity>> {
        return saleDao.getSalesByUserFlow(userId)
    }
    
    override suspend fun getSalesByDateRange(startDate: Long, endDate: Long): List<SaleEntity> {
        return saleDao.getSalesByDateRange(startDate, endDate)
    }
    
    override suspend fun getRecentSales(limit: Int): List<SaleEntity> {
        return saleDao.getRecentSales(limit)
    }
    
    override fun getRecentSalesFlow(limit: Int): Flow<List<SaleEntity>> {
        return saleDao.getRecentSalesFlow(limit)
    }
    
    override suspend fun getSaleItems(saleId: Long): List<SaleItemEntity> {
        return saleDao.getSaleItems(saleId)
    }
    
    override suspend fun getTotalSaleAmount(startDate: Long, endDate: Long): Long? {
        return saleDao.getTotalSaleAmount(SaleEntity.STATUS_COMPLETED, startDate, endDate)
    }
    
    override suspend fun getSaleCount(startDate: Long, endDate: Long): Int {
        return saleDao.getSaleCount(SaleEntity.STATUS_COMPLETED, startDate, endDate)
    }
    
    override suspend fun getTotalItemsSold(startDate: Long, endDate: Long): Int? {
        return saleDao.getTotalItemsSold(startDate, endDate)
    }
}
