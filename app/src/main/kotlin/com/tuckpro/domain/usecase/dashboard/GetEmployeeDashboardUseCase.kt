package com.tuckpro.domain.usecase.dashboard

import com.tuckpro.data.local.database.daos.SaleDao
import com.tuckpro.data.local.database.entities.SaleEntity
import com.tuckpro.data.local.database.entities.ProductEntity
import com.tuckpro.domain.repository.IProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.Calendar

/**
 * Employee Dashboard Data
 * Limited view - no profit/cost information
 */
data class EmployeeDashboardData(
    val todaysSalesRevenue: Long = 0L,
    val todaysSalesCount: Int = 0,
    val availableProducts: List<ProductEntity> = emptyList(),
    val lowStockProducts: List<ProductEntity> = emptyList(),
    val recentSales: List<SaleEntity> = emptyList()
)

/**
 * Employee Dashboard Result
 */
sealed class GetEmployeeDashboardResult {
    data class Success(val dashboard: EmployeeDashboardData) : GetEmployeeDashboardResult()
    data class Error(val message: String) : GetEmployeeDashboardResult()
}

/**
 * Get Employee Dashboard Use Case
 * Restricted view - no sensitive business data
 */
class GetEmployeeDashboardUseCase(
    private val saleDao: SaleDao,
    private val productRepository: IProductRepository
) {
    operator fun invoke(): Flow<GetEmployeeDashboardResult> = flow {
        try {
            // Get today's dates
            val calendar = Calendar.getInstance()
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            val todayStart = calendar.timeInMillis
            
            calendar.set(Calendar.HOUR_OF_DAY, 23)
            calendar.set(Calendar.MINUTE, 59)
            calendar.set(Calendar.SECOND, 59)
            val todayEnd = calendar.timeInMillis
            
            // Today's sales (visible to employee)
            val todaysSales = saleDao.getSalesByDateRange(todayStart, todayEnd)
                .filter { it.status == SaleEntity.STATUS_COMPLETED }
            val todaysSalesRevenue = todaysSales.sumOf { it.totalAmount }
            val todaysSalesCount = todaysSales.size
            
            // Product information (stock visibility)
            val allProducts = productRepository.getAllProducts()
            val availableProducts = allProducts.filter { 
                it.isActive && it.currentStock > 0 
            }
            val lowStockProducts = allProducts.filter { 
                it.isActive && it.currentStock > 0 && it.currentStock <= it.minimumStock 
            }
            
            // Recent sales (without profit/cost details)
            val recentSales = saleDao.getRecentSales(5)
                .filter { it.status == SaleEntity.STATUS_COMPLETED }
            
            val dashboard = EmployeeDashboardData(
                todaysSalesRevenue = todaysSalesRevenue,
                todaysSalesCount = todaysSalesCount,
                availableProducts = availableProducts,
                lowStockProducts = lowStockProducts,
                recentSales = recentSales
            )
            
            emit(GetEmployeeDashboardResult.Success(dashboard))
            
        } catch (e: Exception) {
            emit(GetEmployeeDashboardResult.Error(e.message ?: "Error loading dashboard"))
        }
    }
}
