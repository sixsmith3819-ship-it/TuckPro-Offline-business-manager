package com.tuckpro.domain.usecase.purchase

import com.tuckpro.data.local.database.daos.PurchaseDao
import com.tuckpro.data.local.database.entities.PurchaseEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Get Purchase History Result
 */
sealed class GetPurchaseHistoryResult {
    data class Success(val purchases: List<PurchaseEntity>) : GetPurchaseHistoryResult()
    data class Error(val message: String) : GetPurchaseHistoryResult()
}

/**
 * Get Purchase History Use Case
 */
class GetPurchaseHistoryUseCase(
    private val purchaseDao: PurchaseDao
) {
    
    /**
     * Get purchases with optional filtering
     */
    operator fun invoke(
        supplierId: Long? = null,
        startDate: Long? = null,
        endDate: Long? = null,
        limit: Int? = null
    ): Flow<GetPurchaseHistoryResult> = flow {
        try {
            val purchases = when {
                supplierId != null -> purchaseDao.getPurchasesBySupplier(supplierId)
                startDate != null && endDate != null -> 
                    purchaseDao.getPurchasesByDateRange(startDate, endDate)
                limit != null -> purchaseDao.getRecentPurchases(limit)
                else -> purchaseDao.getRecentPurchases(1000)
            }
            
            emit(GetPurchaseHistoryResult.Success(purchases))
        } catch (e: Exception) {
            emit(GetPurchaseHistoryResult.Error(e.message ?: "Unknown error retrieving purchase history"))
        }
    }
}
