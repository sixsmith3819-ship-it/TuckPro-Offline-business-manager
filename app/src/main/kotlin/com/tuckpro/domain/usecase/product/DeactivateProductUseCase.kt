package com.tuckpro.domain.usecase.product

import com.tuckpro.domain.repository.IProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Deactivate Product Use Case
 * Deactivates a product, protecting its historical transaction records
 */
sealed class DeactivateProductResult {
    object Success : DeactivateProductResult()
    object ProductNotFound : DeactivateProductResult()
    data class Error(val message: String) : DeactivateProductResult()
}

class DeactivateProductUseCase(
    private val productRepository: IProductRepository
) {
    operator fun invoke(productId: Long): Flow<DeactivateProductResult> = flow {
        try {
            val product = productRepository.getProductById(productId)
            if (product == null) {
                emit(DeactivateProductResult.ProductNotFound)
                return@flow
            }
            
            val deactivatedProduct = product.copy(
                isActive = false,
                updatedAt = System.currentTimeMillis()
            )
            
            productRepository.updateProduct(deactivatedProduct)
            emit(DeactivateProductResult.Success)
            
        } catch (e: Exception) {
            emit(DeactivateProductResult.Error(e.message ?: "Unknown error"))
        }
    }
}
