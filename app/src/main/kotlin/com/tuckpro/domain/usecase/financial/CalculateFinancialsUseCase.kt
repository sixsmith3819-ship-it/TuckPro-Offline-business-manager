package com.tuckpro.domain.usecase.financial

import com.tuckpro.data.local.database.daos.PurchaseDao
import com.tuckpro.data.local.database.daos.SaleDao
import com.tuckpro.domain.repository.IExpenseRepository
import com.tuckpro.domain.repository.IProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Financial Summary Data
 */
data class FinancialSummary(
    // Revenue (from completed sales)
    val totalSalesRevenue: Long = 0L,
    val saleCount: Int = 0,
    
    // Cost of Goods Sold (from purchases)
    val totalPurchases: Long = 0L,
    val purchaseCount: Int = 0,
    
    // Operating Expenses
    val totalOperatingExpenses: Long = 0L,
    val expenseCount: Int = 0,
    
    // Calculated Profits
    val grossProfit: Long = 0L,  // Revenue - COGS
    val netProfit: Long = 0L,     // Gross Profit - Operating Expenses
    
    // Cost of Goods Sold calculation details
    val costOfGoodsSold: Long = 0L
)

/**
 * Calculate Financials Result
 */
sealed class CalculateFinancialsResult {
    data class Success(val summary: FinancialSummary) : CalculateFinancialsResult()
    data class Error(val message: String) : CalculateFinancialsResult()
}

/**
 * Calculate Financial Metrics Use Case
 * 
 * Calculates:
 * - Total Sales Revenue (from completed sales only)
 * - Total Purchases (actual purchases made)
 * - Total Operating Expenses
 * - Gross Profit = Sales Revenue - Cost of Goods Sold
 * - Net Profit = Gross Profit - Operating Expenses
 * 
 * Important: COGS uses cost price of items sold, not total purchase amounts
 */
class CalculateFinancialsUseCase(
    private val saleDao: SaleDao,
    private val purchaseDao: PurchaseDao,
    private val expenseRepository: IExpenseRepository,
    private val productRepository: IProductRepository
) {
    operator fun invoke(startDate: Long, endDate: Long): Flow<CalculateFinancialsResult> = flow {
        try {
            // Get all completed sales in date range
            val sales = saleDao.getSalesByDateRange(startDate, endDate)
                .filter { it.status == "COMPLETED" }
            
            val totalSalesRevenue = sales.sumOf { it.totalAmount }
            val saleCount = sales.size
            
            // Calculate Cost of Goods Sold (COGS)
            // COGS = sum of (quantity sold * cost price at time of sale)
            var costOfGoodsSold = 0L
            
            for (sale in sales) {
                val saleItems = saleDao.getSaleItems(sale.id)
                for (item in saleItems) {
                    val product = productRepository.getProductById(item.productId)
                    if (product != null) {
                        // Cost = quantity * cost price
                        costOfGoodsSold += (item.quantity * product.costPrice)
                    }
                }
            }
            
            // Calculate Gross Profit
            val grossProfit = totalSalesRevenue - costOfGoodsSold
            
            // Get total purchases (actual cash spent on inventory)
            val purchases = purchaseDao.getRecentPurchases(10000)
            val totalPurchases = purchases.sumOf { it.totalAmount }
            val purchaseCount = purchases.size
            
            // Get total operating expenses
            val totalOperatingExpenses = expenseRepository.getTotalExpenses(startDate, endDate)
            val expenseCount = expenseRepository.getExpenseCount(startDate, endDate)
            
            // Calculate Net Profit
            val netProfit = grossProfit - totalOperatingExpenses
            
            val summary = FinancialSummary(
                totalSalesRevenue = totalSalesRevenue,
                saleCount = saleCount,
                totalPurchases = totalPurchases,
                purchaseCount = purchaseCount,
                totalOperatingExpenses = totalOperatingExpenses,
                expenseCount = expenseCount,
                grossProfit = grossProfit,
                netProfit = netProfit,
                costOfGoodsSold = costOfGoodsSold
            )
            
            emit(CalculateFinancialsResult.Success(summary))
            
        } catch (e: Exception) {
            emit(CalculateFinancialsResult.Error(e.message ?: "Error calculating financials"))
        }
    }
}
