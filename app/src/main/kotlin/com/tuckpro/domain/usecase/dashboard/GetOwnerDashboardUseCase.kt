package com.tuckpro.domain.usecase.dashboard

import com.tuckpro.domain.repository.IProductRepository
import com.tuckpro.domain.repository.IExpenseRepository
import com.tuckpro.domain.usecase.financial.CalculateFinancialsUseCase
import com.tuckpro.data.local.database.daos.SaleDao
import com.tuckpro.data.local.database.entities.SaleEntity
import com.tuckpro.data.local.database.entities.ProductEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.Calendar

/**
 * Owner Dashboard Data
 */
data class OwnerDashboardData(
    val todaysSalesRevenue: Long = 0L,
    val todaysSalesCount: Int = 0,
    val monthlySalesRevenue: Long = 0L,
    val monthlySalesCount: Int = 0,
    val totalProducts: Int = 0,
    val lowStockProducts: List<ProductEntity> = emptyList(),
    val outOfStockProducts: List<ProductEntity> = emptyList(),
    val totalExpenses: Long = 0L,
    val grossProfit: Long = 0L,
    val netProfit: Long = 0L,
    val recentSales: List<SaleEntity> = emptyList(),
    val bestSellingProducts: List<Pair<String, Int>> = emptyList()  // Product name, quantity
)

/**
 * Owner Dashboard Result
 */
sealed class GetOwnerDashboardResult {
    data class Success(val dashboard: OwnerDashboardData) : GetOwnerDashboardResult()
    data class Error(val message: String) : GetOwnerDashboardResult()
}

/**
 * Get Owner Dashboard Use Case
 */
class GetOwnerDashboardUseCase(
    private val saleDao: SaleDao,
    private val productRepository: IProductRepository,
    private val expenseRepository: IExpenseRepository,
    private val calculateFinancialsUseCase: CalculateFinancialsUseCase
) {
    operator fun invoke(): Flow<GetOwnerDashboardResult> = flow {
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
            
            // Get month's dates
            calendar.set(Calendar.DAY_OF_MONTH, 1)
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            val monthStart = calendar.timeInMillis
            
            calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
            calendar.set(Calendar.HOUR_OF_DAY, 23)
            calendar.set(Calendar.MINUTE, 59)
            calendar.set(Calendar.SECOND, 59)
            val monthEnd = calendar.timeInMillis
            
            // Today's sales
            val todaysSales = saleDao.getSalesByDateRange(todayStart, todayEnd)
                .filter { it.status == SaleEntity.STATUS_COMPLETED }
            val todaysSalesRevenue = todaysSales.sumOf { it.totalAmount }
            val todaysSalesCount = todaysSales.size
            
            // Monthly sales
            val monthlySales = saleDao.getSalesByDateRange(monthStart, monthEnd)
                .filter { it.status == SaleEntity.STATUS_COMPLETED }
            val monthlySalesRevenue = monthlySales.sumOf { it.totalAmount }
            val monthlySalesCount = monthlySales.size
            
            // Product information
            val allProducts = productRepository.getAllProducts()
            val totalProducts = allProducts.count { it.isActive }
            val lowStockProducts = allProducts.filter { 
                it.isActive && it.currentStock > 0 && it.currentStock <= it.minimumStock 
            }
            val outOfStockProducts = allProducts.filter { 
                it.isActive && it.currentStock == 0 
            }
            
            // Expenses today
            val todayExpenses = expenseRepository.getExpensesByDateRange(todayStart, todayEnd)
            val totalExpenses = todayExpenses.sumOf { it.amount }
            
            // Financial summary
            var grossProfit = 0L
            var netProfit = 0L
            calculateFinancialsUseCase(monthStart, monthEnd).collect { result ->
                when (result) {
                    is com.tuckpro.domain.usecase.financial.CalculateFinancialsResult.Success -> {
                        grossProfit = result.summary.grossProfit
                        netProfit = result.summary.netProfit
                    }
                    else -> {}
                }
            }
            
            // Recent sales
            val recentSales = saleDao.getRecentSales(10)
                .filter { it.status == SaleEntity.STATUS_COMPLETED }
            
            val dashboard = OwnerDashboardData(
                todaysSalesRevenue = todaysSalesRevenue,
                todaysSalesCount = todaysSalesCount,
                monthlySalesRevenue = monthlySalesRevenue,
                monthlySalesCount = monthlySalesCount,
                totalProducts = totalProducts,
                lowStockProducts = lowStockProducts,
                outOfStockProducts = outOfStockProducts,
                totalExpenses = totalExpenses,
                grossProfit = grossProfit,
                netProfit = netProfit,
                recentSales = recentSales,
                bestSellingProducts = emptyList()  // TODO: Calculate from sales data
            )
            
            emit(GetOwnerDashboardResult.Success(dashboard))
            
        } catch (e: Exception) {
            emit(GetOwnerDashboardResult.Error(e.message ?: "Error loading dashboard"))
        }
    }
}
