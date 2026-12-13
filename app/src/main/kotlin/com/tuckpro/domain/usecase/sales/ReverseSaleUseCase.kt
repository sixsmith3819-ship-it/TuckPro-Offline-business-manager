package com.tuckpro.domain.usecase.sales

import com.tuckpro.data.local.database.daos.SaleDao
import com.tuckpro.data.local.database.daos.StockMovementDao
import com.tuckpro.data.local.database.entities.SaleEntity
import com.tuckpro.data.local.database.entities.StockMovementEntity
import com.tuckpro.domain.repository.IProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Reverse Sale Result
 */
sealed class ReverseSaleResult {
    object Success : ReverseSaleResult()
    object SaleNotFound : ReverseSaleResult()
    object AlreadyReversed : ReverseSaleResult()
    data class Error(val message: String) : ReverseSaleResult()
}

/**
 * Reverse Sale Use Case
 * Reverses a completed sale:
 * 1. Mark sale as REVERSED
 * 2. Restore stock for all items
 * 3. Create reversal stock movements
 * 
 * Never silently deletes - creates audit trail
 */
class ReverseSaleUseCase(
    private val productRepository: IProductRepository,
    private val saleDao: SaleDao,
    private val stockMovementDao: StockMovementDao
) {
    operator fun invoke(
        saleId: Long,
        userId: Long,
        reason: String = "Owner reversal"
    ): Flow<ReverseSaleResult> = flow {
        try {
            // Get sale
            val sale = saleDao.getSaleById(saleId)
            if (sale == null) {
                emit(ReverseSaleResult.SaleNotFound)
                return@flow
            }
            
            // Check if already reversed
            if (sale.status == SaleEntity.STATUS_REVERSED) {
                emit(ReverseSaleResult.AlreadyReversed)
                return@flow
            }
            
            // Get sale items
            val saleItems = saleDao.getSaleItems(saleId)
            
            // Reverse each item
            for (item in saleItems) {
                // Restore stock
                val product = productRepository.getProductById(item.productId)
                if (product != null) {
                    val previousStock = product.currentStock
                    val newStock = previousStock + item.quantity
                    
                    productRepository.updateStock(item.productId, newStock)
                    
                    // Record reversal movement
                    val movement = StockMovementEntity(
                        productId = item.productId,
                        movementType = StockMovementEntity.TYPE_REVERSAL,
                        quantity = item.quantity,
                        previousStock = previousStock,
                        newStock = newStock,
                        userId = userId,
                        relatedTransactionId = sale.transactionNumber,
                        reason = reason
                    )
                    
                    stockMovementDao.insertMovement(movement)
                }
            }
            
            // Mark sale as reversed
            val reversedSale = sale.copy(
                status = SaleEntity.STATUS_REVERSED,
                notes = (sale.notes ?: "") + " [REVERSED by User $userId: $reason]"
            )
            saleDao.updateSale(reversedSale)
            
            emit(ReverseSaleResult.Success)
            
        } catch (e: Exception) {
            emit(ReverseSaleResult.Error(e.message ?: "Unknown error during sale reversal"))
        }
    }
}
