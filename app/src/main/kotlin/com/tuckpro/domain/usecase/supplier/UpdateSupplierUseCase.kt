package com.tuckpro.domain.usecase.supplier

import com.tuckpro.domain.repository.ISupplierRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Update Supplier Result
 */
sealed class UpdateSupplierResult {
    object Success : UpdateSupplierResult()
    object SupplierNotFound : UpdateSupplierResult()
    object InvalidName : UpdateSupplierResult()
    data class Error(val message: String) : UpdateSupplierResult()
}

/**
 * Update Supplier Use Case
 */
class UpdateSupplierUseCase(
    private val supplierRepository: ISupplierRepository
) {
    operator fun invoke(
        supplierId: Long,
        name: String,
        phoneNumber: String? = null,
        address: String? = null,
        notes: String? = null
    ): Flow<UpdateSupplierResult> = flow {
        try {
            val supplier = supplierRepository.getSupplierById(supplierId)
            if (supplier == null) {
                emit(UpdateSupplierResult.SupplierNotFound)
                return@flow
            }
            
            if (name.isBlank()) {
                emit(UpdateSupplierResult.InvalidName)
                return@flow
            }
            
            val updatedSupplier = supplier.copy(
                name = name.trim(),
                phoneNumber = phoneNumber?.trim(),
                address = address?.trim(),
                notes = notes?.trim(),
                updatedAt = System.currentTimeMillis()
            )
            
            supplierRepository.updateSupplier(updatedSupplier)
            emit(UpdateSupplierResult.Success)
            
        } catch (e: Exception) {
            emit(UpdateSupplierResult.Error(e.message ?: "Unknown error"))
        }
    }
}
