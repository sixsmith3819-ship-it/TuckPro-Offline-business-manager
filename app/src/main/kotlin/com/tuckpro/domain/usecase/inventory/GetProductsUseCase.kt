package com.tuckpro.domain.usecase.inventory

import com.tuckpro.data.local.database.entities.ProductEntity
import com.tuckpro.domain.repository.IProductRepository
import com.tuckpro.utils.StockStatus
import com.tuckpro.utils.StockStatusUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Product data with computed stock status
 */
data class ProductWithStatus(
    val product: ProductEntity,
    val stockStatus: StockStatus
)

/**
 * Get Products Use Case
 * Retrieves products with various filters and sorting
 */
class GetProductsUseCase(
    private val productRepository: IProductRepository
) {
    
    /**
     * Get all active products with stock status
     */
    fun getAllProducts(): Flow<List<ProductWithStatus>> {
        return productRepository.getAllActiveProductsFlow().map { products ->
            products.map { product ->
                ProductWithStatus(
                    product = product,
                    stockStatus = StockStatusUtils.getStockStatus(product)
                )
            }
        }
    }
    
    /**
     * Get products by stock status filter
     */
    fun getProductsByStatus(status: StockStatus): Flow<List<ProductWithStatus>> {
        return productRepository.getAllActiveProductsFlow().map { products ->
            products
                .map { product ->
                    ProductWithStatus(
                        product = product,
                        stockStatus = StockStatusUtils.getStockStatus(product)
                    )
                }
                .filter { it.stockStatus == status }
        }
    }
    
    /**
     * Get in-stock products
     */
    fun getInStockProducts(): Flow<List<ProductWithStatus>> {
        return getProductsByStatus(StockStatus.IN_STOCK)
    }
    
    /**
     * Get low-stock products
     */
    fun getLowStockProducts(): Flow<List<ProductWithStatus>> {
        return getProductsByStatus(StockStatus.LOW_STOCK)
    }
    
    /**
     * Get out-of-stock products
     */
    fun getOutOfStockProducts(): Flow<List<ProductWithStatus>> {
        return getProductsByStatus(StockStatus.OUT_OF_STOCK)
    }
    
    /**
     * Search products by name
     */
    fun searchProducts(query: String): Flow<List<ProductWithStatus>> {
        return productRepository.searchProductsFlow(query).map { products ->
            products.map { product ->
                ProductWithStatus(
                    product = product,
                    stockStatus = StockStatusUtils.getStockStatus(product)
                )
            }
        }
    }
    
    /**
     * Get products by category
     */
    fun getProductsByCategory(categoryId: Long): Flow<List<ProductWithStatus>> {
        return productRepository.getProductsByCategoryFlow(categoryId).map { products ->
            products.map { product ->
                ProductWithStatus(
                    product = product,
                    stockStatus = StockStatusUtils.getStockStatus(product)
                )
            }
        }
    }
}
