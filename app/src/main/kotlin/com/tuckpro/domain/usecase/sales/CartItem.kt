package com.tuckpro.domain.usecase.sales

import com.tuckpro.data.local.database.entities.ProductEntity

/**
 * Cart Item Data Class
 * Represents a product in the shopping cart
 */
data class CartItem(
    val product: ProductEntity,
    val quantity: Int
) {
    // Calculated properties
    val subtotal: Long
        get() = product.sellingPrice * quantity
}
