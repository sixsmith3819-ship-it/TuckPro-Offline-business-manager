package com.tuckpro.utils

import com.tuckpro.data.local.database.entities.ProductEntity

/**
 * Stock Status Utilities
 * Calculates and determines stock status based on inventory levels
 */
enum class StockStatus {
    IN_STOCK,
    LOW_STOCK,
    OUT_OF_STOCK
}

object StockStatusUtils {
    
    /**
     * Determines stock status for a product
     */
    fun getStockStatus(product: ProductEntity): StockStatus {
        return when {
            product.currentStock <= 0 -> StockStatus.OUT_OF_STOCK
            product.currentStock <= product.minimumStock -> StockStatus.LOW_STOCK
            else -> StockStatus.IN_STOCK
        }
    }
    
    /**
     * Get human-readable stock status description
     */
    fun getStatusDescription(status: StockStatus): String = when (status) {
        StockStatus.IN_STOCK -> "In Stock"
        StockStatus.LOW_STOCK -> "Low Stock"
        StockStatus.OUT_OF_STOCK -> "Out of Stock"
    }
    
    /**
     * Check if product is in stock
     */
    fun isInStock(product: ProductEntity): Boolean {
        return product.currentStock > 0
    }
    
    /**
     * Check if product stock is low
     */
    fun isLowStock(product: ProductEntity): Boolean {
        return product.currentStock in 1..product.minimumStock
    }
    
    /**
     * Check if product is out of stock
     */
    fun isOutOfStock(product: ProductEntity): Boolean {
        return product.currentStock <= 0
    }
    
    /**
     * Get stock percentage relative to minimum stock level
     * Returns 0-100+ percentage
     */
    fun getStockPercentage(product: ProductEntity): Int {
        return if (product.minimumStock > 0) {
            ((product.currentStock.toFloat() / product.minimumStock) * 100).toInt()
        } else {
            if (product.currentStock > 0) 100 else 0
        }
    }
}
