package com.tuckpro.domain.usecase.sales

import com.tuckpro.data.local.database.daos.SaleDao
import com.tuckpro.data.local.database.entities.SaleEntity
import kotlinx.coroutines.flow.Flow

/**
 * Get Sales History Use Case
 * Retrieves sales with filtering options
 */
class GetSalesHistoryUseCase(
    private val saleDao: SaleDao
) {
    
    /**
     * Get all sales (owner only)
     */
    fun getAllSales(): Flow<List<SaleEntity>> {
        return saleDao.getAllSalesFlow()
    }
    
    /**
     * Get sales by user (employee can only view their own)
     */
    fun getSalesByUser(userId: Long): Flow<List<SaleEntity>> {
        return saleDao.getSalesByUserFlow(userId)
    }
    
    /**
     * Get sales within date range
     */
    suspend fun getSalesByDateRange(startDate: Long, endDate: Long): List<SaleEntity> {
        return saleDao.getSalesByDateRange(startDate, endDate)
    }
    
    /**
     * Get sales by payment method
     */
    suspend fun getSalesByPaymentMethod(method: String): List<SaleEntity> {
        return saleDao.getSalesByPaymentMethod(method)
    }
    
    /**
     * Get completed sales only
     */
    fun getCompletedSales(): Flow<List<SaleEntity>> {
        return saleDao.getCompletedSalesFlow()
    }
    
    /**
     * Get reversed sales
     */
    suspend fun getReversedSales(): List<SaleEntity> {
        return saleDao.getReversedSales()
    }
}
