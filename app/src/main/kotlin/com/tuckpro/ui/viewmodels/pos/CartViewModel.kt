package com.tuckpro.ui.viewmodels.pos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuckpro.domain.usecase.sales.CartItem
import com.tuckpro.domain.usecase.sales.ValidateCartUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.tuckpro.data.local.database.entities.ProductEntity
import javax.inject.Inject

/**
 * Cart State
 */
data class CartState(
    val items: List<CartItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

/**
 * Cart ViewModel
 * Manages shopping cart state and operations
 */
@HiltViewModel
class CartViewModel @Inject constructor(
    private val validateCartUseCase: ValidateCartUseCase
) : ViewModel() {
    
    private val _state = MutableStateFlow(CartState())
    val state = _state.asStateFlow()
    
    /**
     * Add product to cart
     */
    fun addToCart(product: ProductEntity, quantity: Int = 1) {
        val currentItems = _state.value.items.toMutableList()
        
        // Check if product already in cart
        val existingItem = currentItems.find { it.product.id == product.id }
        
        if (existingItem != null) {
            // Update quantity
            val newQuantity = existingItem.quantity + quantity
            val updatedItem = existingItem.copy(quantity = newQuantity)
            currentItems[currentItems.indexOf(existingItem)] = updatedItem
        } else {
            // Add new item
            currentItems.add(CartItem(product, quantity))
        }
        
        _state.value = _state.value.copy(items = currentItems)
    }
    
    /**
     * Remove product from cart
     */
    fun removeFromCart(productId: Long) {
        val updatedItems = _state.value.items.filterNot { it.product.id == productId }
        _state.value = _state.value.copy(items = updatedItems)
    }
    
    /**
     * Update quantity
     */
    fun updateQuantity(productId: Long, newQuantity: Int) {
        if (newQuantity <= 0) {
            removeFromCart(productId)
            return
        }
        
        val updatedItems = _state.value.items.map { item ->
            if (item.product.id == productId) {
                item.copy(quantity = newQuantity)
            } else {
                item
            }
        }
        
        _state.value = _state.value.copy(items = updatedItems)
    }
    
    /**
     * Increase quantity by 1
     */
    fun increaseQuantity(productId: Long) {
        val item = _state.value.items.find { it.product.id == productId }
        if (item != null) {
            updateQuantity(productId, item.quantity + 1)
        }
    }
    
    /**
     * Decrease quantity by 1
     */
    fun decreaseQuantity(productId: Long) {
        val item = _state.value.items.find { it.product.id == productId }
        if (item != null && item.quantity > 1) {
            updateQuantity(productId, item.quantity - 1)
        }
    }
    
    /**
     * Clear entire cart
     */
    fun clearCart() {
        _state.value = _state.value.copy(items = emptyList())
    }
    
    /**
     * Get cart subtotal in cents
     */
    fun getSubtotal(): Long {
        return _state.value.items.sumOf { it.subtotal }
    }
    
    /**
     * Get total items count
     */
    fun getItemCount(): Int {
        return _state.value.items.sumOf { it.quantity }
    }
    
    /**
     * Check if cart is empty
     */
    fun isCartEmpty(): Boolean {
        return _state.value.items.isEmpty()
    }
    
    /**
     * Validate cart (check stock availability)
     */
    fun validateCart() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            validateCartUseCase(_state.value.items).collect { result ->
                when (result) {
                    is com.tuckpro.domain.usecase.sales.CartValidationResult.Valid -> {
                        _state.value = _state.value.copy(isLoading = false)
                    }
                    is com.tuckpro.domain.usecase.sales.CartValidationResult.InsufficientStock -> {
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = "${result.productName}: ${result.available} available, ${result.requested} requested"
                        )
                    }
                    is com.tuckpro.domain.usecase.sales.CartValidationResult.ProductNotFound -> {
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = "Product not found or inactive"
                        )
                    }
                    is com.tuckpro.domain.usecase.sales.CartValidationResult.EmptyCart -> {
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = "Cart is empty"
                        )
                    }
                    is com.tuckpro.domain.usecase.sales.CartValidationResult.Error -> {
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
            }
        }
    }
}
