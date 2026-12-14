package com.tuckpro.domain.usecase.reports

import com.tuckpro.data.local.database.daos.SaleDao
import com.tuckpro.data.local.database.entities.SaleEntity
import com.tuckpro.data.local.database.entities.SaleItemEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Sales Report Data
 */
data class SalesReportData(
    val totalRevenue: Long = 0L,
    val totalTransactions: Int = 0,
    val averageTransaction: Long = 0L,
    val paymentMethods: Map<String, Long> = emptyMap(),
    val salesByDay: List<DailySalesData> = emptyList(),
    val topProducts: List<ProductSalesData> = emptyList(),
    val sales: List<SaleEntity> = emptyList(),
    val period: String = ""
)

/**
 * Daily Sales Data
 */
data class DailySalesData(
    val date: Long,
    val revenue: Long,
    val transactionCount: Int
)

/**
 * Product Sales Data
 */
data class ProductSalesData(
    val productId: Long,
    val productName: String,
    val quantitySold: Int,
    val revenue: Long
)

/**
 * Sales Report Result
 */
sealed class GetSalesReportResult {
    data class Success(val report: SalesReportData) : GetSalesReportResult()
    data class Error(val message: String) : GetSalesReportResult()
}

/**
 * Get Sales Report Use Case
 * Generates comprehensive sales reports
 */
class GetSalesReportUseCase(
    private val saleDao: SaleDao
) {
    operator fun invoke(
        startDate: Long,
        endDate: Long,
        period: String = "custom"
    ): Flow<GetSalesReportResult> = flow {
        try {
            // Get all completed sales in date range
            val sales = saleDao.getSalesByDateRange(startDate, endDate)
                .filter { it.status == SaleEntity.STATUS_COMPLETED }
            
            if (sales.isEmpty()) {
                emit(GetSalesReportResult.Success(
                    SalesReportData(period = period)
                ))
                return@flow
            }
            
            // Calculate totals
            val totalRevenue = sales.sumOf { it.totalAmount }
            val totalTransactions = sales.size
            val averageTransaction = if (totalTransactions > 0) totalRevenue / totalTransactions else 0L
            
            // Group by payment method
            val paymentMethods = sales.groupingBy { it.paymentMethod }
                .eachSumming { it.totalAmount }
            
            // Calculate sales by day (if date range is not too large)
            val salesByDay = mutableMapOf<Long, Pair<Long, Int>>()
            sales.forEach { sale ->
                val dayStart = getDayStart(sale.createdAt)
                val current = salesByDay[dayStart] ?: (0L to 0)
                salesByDay[dayStart] = (current.first + sale.totalAmount) to (current.second + 1)
            }
            
            val dailyData = salesByDay.map { (date, pair) ->
                DailySalesData(date, pair.first, pair.second)
            }.sortedBy { it.date }
            
            val report = SalesReportData(
                totalRevenue = totalRevenue,
                totalTransactions = totalTransactions,
                averageTransaction = averageTransaction,
                paymentMethods = paymentMethods,
                salesByDay = dailyData,
                sales = sales,
                period = period
            )
            
            emit(GetSalesReportResult.Success(report))
            
        } catch (e: Exception) {
            emit(GetSalesReportResult.Error(e.message ?: "Error generating sales report"))
        }
    }
    
    private fun getDayStart(timestamp: Long): Long {
        val calendar = java.util.Calendar.getInstance()
        calendar.timeInMillis = timestamp
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
        calendar.set(java.util.Calendar.MINUTE, 0)
        calendar.set(java.util.Calendar.SECOND, 0)
        calendar.set(java.util.Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
}
