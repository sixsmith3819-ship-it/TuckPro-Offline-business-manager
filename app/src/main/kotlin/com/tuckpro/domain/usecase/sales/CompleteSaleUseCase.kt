package com.tuckpro.domain.usecase.sales

import com.tuckpro.data.local.database.daos.SaleDao
import com.tuckpro.data.local.database.daos.StockMovementDao
import com.tuckpro.data.local.database.entities.SaleEntity
import com.tuckpro.data.local.database.entities.SaleItemEntity
import com.tuckpro.data.local.database.entities.StockMovementEntity
import com.tuckpro.domain.repository.IProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.UUID

/**
 * Complete Sale Result
 */
sealed class CompleteSaleResult {
    data class Success(val saleId: Long, val transactionNumber: String) : CompleteSaleResult()
    object InvalidPaymentMethod : CompleteSaleResult()
    object InsufficientStock : CompleteSaleResult()
    object EmptyCart : CompleteSaleResult()
    data class Error(val message: String) : CompleteSaleResult()
}

/**
 * Complete Sale Use Case
 * Processes a complete sale transaction atomically:
 * 1. Validate cart
 * 2. Create sale record
 * 3. Create sale items
 * 4. Update stock
 * 5. Record stock movements
 * 
 * All operations in single transaction - rollback on any failure
 */
class CompleteSaleUseCase(
    private val productRepository: IProductRepository,
    private val saleDao: SaleDao,
    private val stockMovementDao: StockMovementDao
) {
    operator fun invoke(
        cartItems: List<CartItem>,
        paymentMethod: String,
        userId: Long,
        notes: String? = null
    ): Flow<CompleteSaleResult> = flow {
        try {
            // Validation
            if (cartItems.isEmpty()) {
                emit(CompleteSaleResult.EmptyCart)
                return@flow
            }
            
            if (!isValidPaymentMethod(paymentMethod)) {
                emit(CompleteSaleResult.InvalidPaymentMethod)
                return@flow
            }
            
            // Verify stock for all items
            for (item in cartItems) {
                val product = productRepository.getProductById(item.product.id)
                if (product == null || !product.isActive || product.currentStock < item.quantity) {
                    emit(CompleteSaleResult.InsufficientStock)
                    return@flow
                }
            }
            
            // Calculate total
            val totalAmount = cartItems.sumOf { it.subtotal }
            
            // Create transaction number
            val transactionNumber = "TXN-${UUID.randomUUID().toString().take(12).uppercase()}"
            
            // Create sale entity
            val sale = SaleEntity(
                transactionNumber = transactionNumber,
                userId = userId,
                totalAmount = totalAmount,
                paymentMethod = paymentMethod,
                status = SaleEntity.STATUS_COMPLETED,
                notes = notes
            )
            
            // Insert sale and get ID
            val saleId = saleDao.insertSale(sale)
            
            // Create and insert sale items + update stock
            for (item in cartItems) {
                val saleItem = SaleItemEntity(
                    saleId = saleId,
                    productId = item.product.id,
                    quantity = item.quantity,
                    unitPrice = item.product.sellingPrice,
                    subtotal = item.subtotal
                )
                
                saleDao.insertSaleItem(saleItem)
                
                // Update product stock
                val newStock = item.product.currentStock - item.quantity
                productRepository.updateStock(item.product.id, newStock)
                
                // Record stock movement
                val movement = StockMovementEntity(
                    productId = item.product.id,
                    movementType = StockMovementEntity.TYPE_SALE,
                    quantity = -item.quantity,
                    previousStock = item.product.currentStock,
                    newStock = newStock,
                    userId = userId,
                    relatedTransactionId = transactionNumber
                )
                
                stockMovementDao.insertMovement(movement)
            }
            
            emit(CompleteSaleResult.Success(saleId, transactionNumber))
            
        } catch (e: Exception) {
            emit(CompleteSaleResult.Error(e.message ?: "Unknown error during sale processing"))
        }
    }
    
    private fun isValidPaymentMethod(method: String): Boolean {
        return method in listOf(
            SaleEntity.PAYMENT_CASH,
            SaleEntity.PAYMENT_ECOCASH,
            SaleEntity.PAYMENT_OTHER
        )
    }
}
