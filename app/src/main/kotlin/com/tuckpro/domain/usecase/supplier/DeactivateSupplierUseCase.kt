package com.tuckpro.domain.usecase.supplier

import com.tuckpro.domain.repository.ISupplierRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Deactivate Supplier Result
 */
sealed class DeactivateSupplierResult {
    object Success : DeactivateSupplierResult()
    object SupplierNotFound : DeactivateSupplierResult()
    data class Error(val message: String) : DeactivateSupplierResult()
}

/**
 * Deactivate Supplier Use Case
 */
class DeactivateSupplierUseCase(
    private val supplierRepository: ISupplierRepository
) {
    operator fun invoke(supplierId: Long): Flow<DeactivateSupplierResult> = flow {
        try {
            val supplier = supplierRepository.getSupplierById(supplierId)
            if (supplier == null) {
                emit(DeactivateSupplierResult.SupplierNotFound)
                return@flow
            }
            
            val deactivatedSupplier = supplier.copy(
                isActive = false,
                updatedAt = System.currentTimeMillis()
            )
            
            supplierRepository.updateSupplier(deactivatedSupplier)
            emit(DeactivateSupplierResult.Success)
            
        } catch (e: Exception) {
            emit(DeactivateSupplierResult.Error(e.message ?: "Unknown error"))
        }
    }
}
