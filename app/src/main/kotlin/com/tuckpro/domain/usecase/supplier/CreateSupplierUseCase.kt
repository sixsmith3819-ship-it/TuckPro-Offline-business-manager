package com.tuckpro.domain.usecase.supplier

import com.tuckpro.data.local.database.entities.SupplierEntity
import com.tuckpro.domain.repository.ISupplierRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Create Supplier Result
 */
sealed class CreateSupplierResult {
    data class Success(val supplierId: Long) : CreateSupplierResult()
    object InvalidName : CreateSupplierResult()
    data class Error(val message: String) : CreateSupplierResult()
}

/**
 * Create Supplier Use Case
 */
class CreateSupplierUseCase(
    private val supplierRepository: ISupplierRepository
) {
    operator fun invoke(
        name: String,
        phoneNumber: String? = null,
        address: String? = null,
        notes: String? = null
    ): Flow<CreateSupplierResult> = flow {
        try {
            if (name.isBlank()) {
                emit(CreateSupplierResult.InvalidName)
                return@flow
            }
            
            val supplier = SupplierEntity(
                name = name.trim(),
                phoneNumber = phoneNumber?.trim(),
                address = address?.trim(),
                notes = notes?.trim(),
                isActive = true
            )
            
            val supplierId = supplierRepository.createSupplier(supplier)
            emit(CreateSupplierResult.Success(supplierId))
            
        } catch (e: Exception) {
            emit(CreateSupplierResult.Error(e.message ?: "Unknown error"))
        }
    }
}
