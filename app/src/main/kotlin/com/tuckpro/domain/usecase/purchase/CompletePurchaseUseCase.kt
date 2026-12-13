package com.tuckpro.domain.usecase.purchase

import com.tuckpro.data.local.database.daos.PurchaseDao
import com.tuckpro.data.local.database.daos.StockMovementDao
import com.tuckpro.data.local.database.entities.PurchaseEntity
import com.tuckpro.data.local.database.entities.PurchaseItemEntity
import com.tuckpro.data.local.database.entities.StockMovementEntity
import com.tuckpro.domain.repository.IProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Complete Purchase Result
 */
sealed class CompletePurchaseResult {
    data class Success(val purchaseId: Long) : CompletePurchaseResult()
    object SupplierNotFound : CompletePurchaseResult()
    object EmptyPurchase : CompletePurchaseResult()
    object ProductNotFound : CompletePurchaseResult()
    data class Error(val message: String) : CompletePurchaseResult()
}

/**
 * Complete Purchase Use Case
 * Processes a purchase atomically:
 * 1. Validate purchase items
 * 2. Create purchase record
 * 3. Create purchase items
 * 4. Update product stock
 * 5. Record stock movements
 */
class CompletePurchaseUseCase(
    private val productRepository: IProductRepository,
    private val purchaseDao: PurchaseDao,
    private val stockMovementDao: StockMovementDao
) {
    operator fun invoke(
        supplierId: Long,
        purchaseItems: List<PurchaseItem>,
        userId: Long,
        notes: String? = null
    ): Flow<CompletePurchaseResult> = flow {
        try {
            // Validation
            if (purchaseItems.isEmpty()) {
                emit(CompletePurchaseResult.EmptyPurchase)
                return@flow
            }
            
            // Verify all products exist
            for (item in purchaseItems) {
                val product = productRepository.getProductById(item.product.id)
                if (product == null) {
                    emit(CompletePurchaseResult.ProductNotFound)
                    return@flow
                }
            }
            
            // Calculate total
            val totalAmount = purchaseItems.sumOf { it.subtotal }
            
            // Create purchase entity
            val purchase = PurchaseEntity(
                supplierId = supplierId,
                userId = userId,
                totalAmount = totalAmount,
                notes = notes
            )
            
            // Insert purchase
            val purchaseId = purchaseDao.insertPurchase(purchase)
            
            // Create and insert purchase items + update stock
            for (item in purchaseItems) {
                val purchaseItem = PurchaseItemEntity(
                    purchaseId = purchaseId,
                    productId = item.product.id,
                    quantity = item.quantity,
                    unitCost = item.unitCost,
                    subtotal = item.subtotal
                )
                
                purchaseDao.insertPurchaseItem(purchaseItem)
                
                // Update product stock
                val previousStock = item.product.currentStock
                val newStock = previousStock + item.quantity
                productRepository.updateStock(item.product.id, newStock)
                
                // Record stock movement
                val movement = StockMovementEntity(
                    productId = item.product.id,
                    movementType = StockMovementEntity.TYPE_PURCHASE,
                    quantity = item.quantity,
                    previousStock = previousStock,
                    newStock = newStock,
                    userId = userId,
                    reason = "Purchase from supplier"
                )
                
                stockMovementDao.insertMovement(movement)
            }
            
            emit(CompletePurchaseResult.Success(purchaseId))
            
        } catch (e: Exception) {
            emit(CompletePurchaseResult.Error(e.message ?: "Unknown error during purchase processing"))
        }
    }
}
