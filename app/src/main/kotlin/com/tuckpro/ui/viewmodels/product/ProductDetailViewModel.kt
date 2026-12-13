package com.tuckpro.ui.viewmodels.product

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuckpro.data.local.database.entities.ProductEntity
import com.tuckpro.data.local.database.entities.StockMovementEntity
import com.tuckpro.domain.repository.IProductRepository
import com.tuckpro.domain.usecase.inventory.GetProductStockHistoryUseCase
import com.tuckpro.domain.usecase.product.AdjustStockResult
import com.tuckpro.domain.usecase.product.AdjustStockUseCase
import com.tuckpro.domain.usecase.product.DeactivateProductResult
import com.tuckpro.domain.usecase.product.DeactivateProductUseCase
import com.tuckpro.domain.usecase.product.UpdateProductResult
import com.tuckpro.domain.usecase.product.UpdateProductUseCase
import com.tuckpro.utils.StockStatus
import com.tuckpro.utils.StockStatusUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Product Detail State
 */
data class ProductDetailState(
    val product: ProductEntity? = null,
    val stockHistory: List<StockMovementEntity> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val isUpdating: Boolean = false
)

/**
 * Product Detail ViewModel
 * Manages product detail screen state and operations
 */
@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    private val productRepository: IProductRepository,
    private val getStockHistoryUseCase: GetProductStockHistoryUseCase,
    private val updateProductUseCase: UpdateProductUseCase,
    private val adjustStockUseCase: AdjustStockUseCase,
    private val deactivateProductUseCase: DeactivateProductUseCase
) : ViewModel() {
    
    private val _state = MutableStateFlow(ProductDetailState())
    val state = _state.asStateFlow()
    
    /**
     * Load product details and stock history
     */
    fun loadProduct(productId: Long) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            try {
                // Load product
                productRepository.getProductByIdFlow(productId).collectLatest { product ->
                    _state.value = _state.value.copy(product = product)
                    
                    if (product != null) {
                        // Load stock history
                        getStockHistoryUseCase(product.id).collectLatest { history ->
                            _state.value = _state.value.copy(
                                stockHistory = history,
                                isLoading = false
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Unknown error"
                )
            }
        }
    }
    
    /**
     * Update product details
     */
    fun updateProduct(
        productId: Long,
        name: String,
        description: String?,
        categoryId: Long?,
        sellingPrice: Long,
        costPrice: Long,
        minimumStock: Int
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isUpdating = true, error = null)
            
            updateProductUseCase(
                productId = productId,
                name = name,
                description = description,
                categoryId = categoryId,
                sellingPrice = sellingPrice,
                costPrice = costPrice,
                minimumStock = minimumStock
            ).collectLatest { result ->
                when (result) {
                    is UpdateProductResult.Success -> {
                        _state.value = _state.value.copy(
                            isUpdating = false,
                            successMessage = "Product updated successfully"
                        )
                    }
                    is UpdateProductResult.ProductNotFound -> {
                        _state.value = _state.value.copy(
                            isUpdating = false,
                            error = "Product not found"
                        )
                    }
                    is UpdateProductResult.InvalidName -> {
                        _state.value = _state.value.copy(
                            isUpdating = false,
                            error = "Invalid product name"
                        )
                    }
                    is UpdateProductResult.InvalidPrice -> {
                        _state.value = _state.value.copy(
                            isUpdating = false,
                            error = "Invalid price"
                        )
                    }
                    is UpdateProductResult.InvalidMinimumStock -> {
                        _state.value = _state.value.copy(
                            isUpdating = false,
                            error = "Invalid minimum stock level"
                        )
                    }
                    is UpdateProductResult.Error -> {
                        _state.value = _state.value.copy(
                            isUpdating = false,
                            error = result.message
                        )
                    }
                }
            }
        }
    }
    
    /**
     * Adjust product stock
     */
    fun adjustStock(
        productId: Long,
        quantityChange: Int,
        reason: String,
        userId: Long?
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isUpdating = true, error = null)
            
            adjustStockUseCase(
                productId = productId,
                quantityChange = quantityChange,
                reason = reason,
                userId = userId
            ).collectLatest { result ->
                when (result) {
                    is AdjustStockResult.Success -> {
                        _state.value = _state.value.copy(
                            isUpdating = false,
                            successMessage = "Stock adjusted successfully"
                        )
                    }
                    is AdjustStockResult.ProductNotFound -> {
                        _state.value = _state.value.copy(
                            isUpdating = false,
                            error = "Product not found"
                        )
                    }
                    is AdjustStockResult.InvalidQuantity -> {
                        _state.value = _state.value.copy(
                            isUpdating = false,
                            error = "Invalid quantity"
                        )
                    }
                    is AdjustStockResult.InsufficientStock -> {
                        _state.value = _state.value.copy(
                            isUpdating = false,
                            error = "Insufficient stock for this adjustment"
                        )
                    }
                    is AdjustStockResult.MissingReason -> {
                        _state.value = _state.value.copy(
                            isUpdating = false,
                            error = "Please provide a reason for adjustment"
                        )
                    }
                    is AdjustStockResult.Error -> {
                        _state.value = _state.value.copy(
                            isUpdating = false,
                            error = result.message
                        )
                    }
                }
            }
        }
    }
    
    /**
     * Deactivate product
     */
    fun deactivateProduct(productId: Long) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isUpdating = true, error = null)
            
            deactivateProductUseCase(productId).collectLatest { result ->
                when (result) {
                    is DeactivateProductResult.Success -> {
                        _state.value = _state.value.copy(
                            isUpdating = false,
                            successMessage = "Product deactivated successfully"
                        )
                    }
                    is DeactivateProductResult.ProductNotFound -> {
                        _state.value = _state.value.copy(
                            isUpdating = false,
                            error = "Product not found"
                        )
                    }
                    is DeactivateProductResult.Error -> {
                        _state.value = _state.value.copy(
                            isUpdating = false,
                            error = result.message
                        )
                    }
                }
            }
        }
    }
    
    /**
     * Get stock status for current product
     */
    fun getStockStatus(): StockStatus? {
        return _state.value.product?.let { StockStatusUtils.getStockStatus(it) }
    }
    
    /**
     * Get stock status description
     */
    fun getStatusDescription(): String {
        return getStockStatus()?.let { StockStatusUtils.getStatusDescription(it) } ?: "Unknown"
    }
    
    /**
     * Clear messages
     */
    fun clearMessages() {
        _state.value = _state.value.copy(error = null, successMessage = null)
    }
}
