package com.tuckpro.domain.usecase.inventory

import com.tuckpro.data.local.database.daos.StockMovementDao
import com.tuckpro.data.local.database.entities.StockMovementEntity
import kotlinx.coroutines.flow.Flow

/**
 * Get Product Stock History Use Case
 * Retrieves complete stock movement history for a product
 */
class GetProductStockHistoryUseCase(
    private val stockMovementDao: StockMovementDao
) {
    
    /**
     * Get all stock movements for a product, ordered by date descending
     */
    operator fun invoke(productId: Long): Flow<List<StockMovementEntity>> {
        return stockMovementDao.getMovementsByProductFlow(productId)
    }
}
