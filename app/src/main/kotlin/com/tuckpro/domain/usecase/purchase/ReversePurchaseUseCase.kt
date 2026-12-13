package com.tuckpro.domain.usecase.purchase

import com.tuckpro.data.local.database.daos.PurchaseDao
import com.tuckpro.data.local.database.daos.StockMovementDao
import com.tuckpro.data.local.database.entities.StockMovementEntity
import com.tuckpro.domain.repository.IProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Reverse Purchase Result
 */
sealed class ReversePurchaseResult {
    object Success : ReversePurchaseResult()
    object PurchaseNotFound : ReversePurchaseResult()
    object InsufficientStock : ReversePurchaseResult()
    data class Error(val message: String) : ReversePurchaseResult()
}

/**
 * Reverse Purchase Use Case
 * Reverses a purchase:
 * 1. Fetch purchase items
 * 2. For each item: check stock, reduce stock, create reversal movement
 * 3. Delete purchase record (safe, no history needed separately)
 */
class ReversePurchaseUseCase(
    private val productRepository: IProductRepository,
    private val purchaseDao: PurchaseDao,
    private val stockMovementDao: StockMovementDao
) {
    operator fun invoke(
        purchaseId: Long,
        userId: Long,
        reason: String = "Owner reversal"
    ): Flow<ReversePurchaseResult> = flow {
        try {
            // Get purchase
            val purchase = purchaseDao.getPurchaseById(purchaseId)
            if (purchase == null) {
                emit(ReversePurchaseResult.PurchaseNotFound)
                return@flow
            }
            
            // Get purchase items
            val purchaseItems = purchaseDao.getPurchaseItems(purchaseId)
            
            // Verify sufficient stock before reversing any
            for (item in purchaseItems) {
                val product = productRepository.getProductById(item.productId)
                if (product == null || product.currentStock < item.quantity) {
                    emit(ReversePurchaseResult.InsufficientStock)
                    return@flow
                }
            }
            
            // Reverse each item
            for (item in purchaseItems) {
                val product = productRepository.getProductById(item.productId)
                if (product != null) {
                    val previousStock = product.currentStock
                    val newStock = previousStock - item.quantity
                    
                    productRepository.updateStock(item.productId, newStock)
                    
                    // Record reversal movement
                    val movement = StockMovementEntity(
                        productId = item.productId,
                        movementType = StockMovementEntity.TYPE_REVERSAL,
                        quantity = -item.quantity,
                        previousStock = previousStock,
                        newStock = newStock,
                        userId = userId,
                        reason = reason
                    )
                    
                    stockMovementDao.insertMovement(movement)
                }
            }
            
            // Delete the purchase record
            purchaseDao.deletePurchase(purchase)
            
            emit(ReversePurchaseResult.Success)
            
        } catch (e: Exception) {
            emit(ReversePurchaseResult.Error(e.message ?: "Unknown error during purchase reversal"))
        }
    }
}
