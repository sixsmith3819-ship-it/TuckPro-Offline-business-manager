package com.tuckpro.domain.usecase.reports

import com.tuckpro.data.local.database.entities.ProductEntity
import com.tuckpro.domain.repository.IProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Inventory Report Data
 */
data class InventoryReportData(
    val totalProducts: Int = 0,
    val totalValue: Long = 0L,  // Current stock * cost price
    val lowStockProducts: List<ProductEntity> = emptyList(),
    val outOfStockProducts: List<ProductEntity> = emptyList(),
    val inStockProducts: List<ProductEntity> = emptyList(),
    val allProducts: List<ProductEntity> = emptyList()
)

/**
 * Inventory Report Result
 */
sealed class GetInventoryReportResult {
    data class Success(val report: InventoryReportData) : GetInventoryReportResult()
    data class Error(val message: String) : GetInventoryReportResult()
}

/**
 * Get Inventory Report Use Case
 */
class GetInventoryReportUseCase(
    private val productRepository: IProductRepository
) {
    operator fun invoke(): Flow<GetInventoryReportResult> = flow {
        try {
            val allProducts = productRepository.getAllProducts()
            
            val lowStockProducts = allProducts.filter { product ->
                product.isActive && 
                product.currentStock > 0 && 
                product.currentStock <= product.minimumStock
            }
            
            val outOfStockProducts = allProducts.filter { product ->
                product.isActive && product.currentStock == 0
            }
            
            val inStockProducts = allProducts.filter { product ->
                product.isActive && product.currentStock > product.minimumStock
            }
            
            val totalValue = allProducts.sumOf { product ->
                product.currentStock * product.costPrice
            }
            
            val report = InventoryReportData(
                totalProducts = allProducts.count { it.isActive },
                totalValue = totalValue,
                lowStockProducts = lowStockProducts,
                outOfStockProducts = outOfStockProducts,
                inStockProducts = inStockProducts,
                allProducts = allProducts
            )
            
            emit(GetInventoryReportResult.Success(report))
            
        } catch (e: Exception) {
            emit(GetInventoryReportResult.Error(e.message ?: "Error generating inventory report"))
        }
    }
}
