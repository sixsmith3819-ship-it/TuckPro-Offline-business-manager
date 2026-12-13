package com.tuckpro.domain.usecase.sales

import com.tuckpro.domain.repository.IProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Cart Validation Result
 */
sealed class CartValidationResult {
    object Valid : CartValidationResult()
    data class InsufficientStock(val productName: String, val available: Int, val requested: Int) : CartValidationResult()
    data class ProductNotFound(val productId: Long) : CartValidationResult()
    object EmptyCart : CartValidationResult()
    data class Error(val message: String) : CartValidationResult()
}

/**
 * Validate Cart Use Case
 * Checks all products in cart are available and quantities are valid
 */
class ValidateCartUseCase(
    private val productRepository: IProductRepository
) {
    operator fun invoke(cartItems: List<CartItem>): Flow<CartValidationResult> = flow {
        try {
            if (cartItems.isEmpty()) {
                emit(CartValidationResult.EmptyCart)
                return@flow
            }
            
            // Check each item in cart
            for (item in cartItems) {
                val product = productRepository.getProductById(item.product.id)
                if (product == null) {
                    emit(CartValidationResult.ProductNotFound(item.product.id))
                    return@flow
                }
                
                if (!product.isActive) {
                    emit(CartValidationResult.ProductNotFound(item.product.id))
                    return@flow
                }
                
                if (product.currentStock < item.quantity) {
                    emit(
                        CartValidationResult.InsufficientStock(
                            productName = product.name,
                            available = product.currentStock,
                            requested = item.quantity
                        )
                    )
                    return@flow
                }
            }
            
            emit(CartValidationResult.Valid)
            
        } catch (e: Exception) {
            emit(CartValidationResult.Error(e.message ?: "Unknown error"))
        }
    }
}
