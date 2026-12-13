package com.tuckpro.domain.usecase.purchase

import com.tuckpro.data.local.database.entities.ProductEntity

/**
 * Purchase Item Data Class
 * Represents a product in a purchase order
 */
data class PurchaseItem(
    val product: ProductEntity,
    val quantity: Int,
    val unitCost: Long  // Cost per unit in cents
) {
    // Calculated properties
    val subtotal: Long
        get() = unitCost * quantity
}
