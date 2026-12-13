package com.tuckpro.domain.usecase.product

import com.tuckpro.data.local.database.daos.StockMovementDao
import com.tuckpro.data.local.database.entities.StockMovementEntity
import com.tuckpro.domain.repository.IProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Adjust Stock Use Case
 * Allows owner to manually increase or decrease stock with reason tracking
 */
sealed class AdjustStockResult {
    object Success : AdjustStockResult()
    object ProductNotFound : AdjustStockResult()
    object InvalidQuantity : AdjustStockResult()
    object InsufficientStock : AdjustStockResult()
    object MissingReason : AdjustStockResult()
    data class Error(val message: String) : AdjustStockResult()
}

class AdjustStockUseCase(
    private val productRepository: IProductRepository,
    private val stockMovementDao: StockMovementDao
) {
    operator fun invoke(
        productId: Long,
        quantityChange: Int,  // Positive for increase, negative for decrease
        reason: String,
        userId: Long?
    ): Flow<AdjustStockResult> = flow {
        try {
            val product = productRepository.getProductById(productId)
            if (product == null) {
                emit(AdjustStockResult.ProductNotFound)
                return@flow
            }
            
            if (quantityChange == 0) {
                emit(AdjustStockResult.InvalidQuantity)
                return@flow
            }
            
            if (reason.isBlank()) {
                emit(AdjustStockResult.MissingReason)
                return@flow
            }
            
            // Check if decrease would result in negative stock
            if (quantityChange < 0 && (product.currentStock + quantityChange) < 0) {
                emit(AdjustStockResult.InsufficientStock)
                return@flow
            }
            
            val previousStock = product.currentStock
            val newStock = previousStock + quantityChange
            
            // Update product stock
            productRepository.updateStock(productId, newStock)
            
            // Record stock movement
            val movementType = if (quantityChange > 0) {
                StockMovementEntity.TYPE_ADJUSTMENT_IN
            } else {
                StockMovementEntity.TYPE_ADJUSTMENT_OUT
            }
            
            val movement = StockMovementEntity(
                productId = productId,
                movementType = movementType,
                quantity = quantityChange,
                previousStock = previousStock,
                newStock = newStock,
                userId = userId,
                reason = reason.trim()
            )
            
            stockMovementDao.insertMovement(movement)
            emit(AdjustStockResult.Success)
            
        } catch (e: Exception) {
            emit(AdjustStockResult.Error(e.message ?: "Unknown error"))
        }
    }
}
