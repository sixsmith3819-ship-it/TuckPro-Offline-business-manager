package com.tuckpro.domain.usecase.product

import com.tuckpro.data.local.database.entities.ProductEntity
import com.tuckpro.domain.repository.IProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Create Product Use Case
 * Validates and creates new products
 */
sealed class CreateProductResult {
    data class Success(val productId: Long) : CreateProductResult()
    object InvalidName : CreateProductResult()
    object InvalidPrice : CreateProductResult()
    object InvalidStock : CreateProductResult()
    object InvalidMinimumStock : CreateProductResult()
    data class Error(val message: String) : CreateProductResult()
}

class CreateProductUseCase(
    private val productRepository: IProductRepository
) {
    operator fun invoke(
        name: String,
        description: String?,
        categoryId: Long?,
        sellingPrice: Long,
        costPrice: Long,
        initialStock: Int,
        minimumStock: Int,
        unitOfMeasurement: String
    ): Flow<CreateProductResult> = flow {
        try {
            // Validation
            if (name.isBlank()) {
                emit(CreateProductResult.InvalidName)
                return@flow
            }
            
            if (sellingPrice <= 0 || costPrice < 0) {
                emit(CreateProductResult.InvalidPrice)
                return@flow
            }
            
            if (initialStock < 0) {
                emit(CreateProductResult.InvalidStock)
                return@flow
            }
            
            if (minimumStock < 0) {
                emit(CreateProductResult.InvalidMinimumStock)
                return@flow
            }
            
            val product = ProductEntity(
                name = name.trim(),
                description = description?.trim(),
                categoryId = categoryId,
                sellingPrice = sellingPrice,
                costPrice = costPrice,
                currentStock = initialStock,
                minimumStock = minimumStock,
                unitOfMeasurement = unitOfMeasurement,
                isActive = true
            )
            
            val productId = productRepository.createProduct(product)
            emit(CreateProductResult.Success(productId))
            
        } catch (e: Exception) {
            emit(CreateProductResult.Error(e.message ?: "Unknown error"))
        }
    }
}
