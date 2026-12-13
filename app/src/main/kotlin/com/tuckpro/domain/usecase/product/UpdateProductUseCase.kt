package com.tuckpro.domain.usecase.product

import com.tuckpro.data.local.database.entities.ProductEntity
import com.tuckpro.domain.repository.IProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Update Product Use Case
 * Validates and updates existing products
 */
sealed class UpdateProductResult {
    object Success : UpdateProductResult()
    object ProductNotFound : UpdateProductResult()
    object InvalidName : UpdateProductResult()
    object InvalidPrice : UpdateProductResult()
    object InvalidMinimumStock : UpdateProductResult()
    data class Error(val message: String) : UpdateProductResult()
}

class UpdateProductUseCase(
    private val productRepository: IProductRepository
) {
    operator fun invoke(
        productId: Long,
        name: String,
        description: String?,
        categoryId: Long?,
        sellingPrice: Long,
        costPrice: Long,
        minimumStock: Int
    ): Flow<UpdateProductResult> = flow {
        try {
            val product = productRepository.getProductById(productId)
            if (product == null) {
                emit(UpdateProductResult.ProductNotFound)
                return@flow
            }
            
            // Validation
            if (name.isBlank()) {
                emit(UpdateProductResult.InvalidName)
                return@flow
            }
            
            if (sellingPrice <= 0 || costPrice < 0) {
                emit(UpdateProductResult.InvalidPrice)
                return@flow
            }
            
            if (minimumStock < 0) {
                emit(UpdateProductResult.InvalidMinimumStock)
                return@flow
            }
            
            val updatedProduct = product.copy(
                name = name.trim(),
                description = description?.trim(),
                categoryId = categoryId,
                sellingPrice = sellingPrice,
                costPrice = costPrice,
                minimumStock = minimumStock,
                updatedAt = System.currentTimeMillis()
            )
            
            productRepository.updateProduct(updatedProduct)
            emit(UpdateProductResult.Success)
            
        } catch (e: Exception) {
            emit(UpdateProductResult.Error(e.message ?: "Unknown error"))
        }
    }
}
