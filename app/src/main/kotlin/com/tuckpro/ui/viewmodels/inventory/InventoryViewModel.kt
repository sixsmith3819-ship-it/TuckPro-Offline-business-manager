package com.tuckpro.ui.viewmodels.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuckpro.data.local.database.entities.ProductEntity
import com.tuckpro.domain.usecase.inventory.GetProductsUseCase
import com.tuckpro.domain.usecase.inventory.ProductWithStatus
import com.tuckpro.utils.StockStatus
import com.tuckpro.utils.StockStatusUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Inventory View State
 */
data class InventoryState(
    val products: List<ProductWithStatus> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val selectedFilter: InventoryFilter = InventoryFilter.ALL,
    val selectedCategory: Long? = null
)

/**
 * Inventory Filter Options
 */
enum class InventoryFilter {
    ALL, IN_STOCK, LOW_STOCK, OUT_OF_STOCK
}

/**
 * Inventory ViewModel
 * Manages inventory screen state and operations
 */
@HiltViewModel
class InventoryViewModel @Inject constructor(
    private val getProductsUseCase: GetProductsUseCase
) : ViewModel() {
    
    private val _state = MutableStateFlow(InventoryState())
    val state = _state.asStateFlow()
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()
    
    init {
        loadProducts()
        observeSearchChanges()
    }
    
    /**
     * Load products based on current filters and search
     */
    private fun loadProducts() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            try {
                val productsFlow = when {
                    _searchQuery.value.isNotEmpty() -> {
                        getProductsUseCase.searchProducts(_searchQuery.value)
                    }
                    _state.value.selectedCategory != null -> {
                        getProductsUseCase.getProductsByCategory(_state.value.selectedCategory!!)
                    }
                    else -> {
                        when (_state.value.selectedFilter) {
                            InventoryFilter.ALL -> getProductsUseCase.getAllProducts()
                            InventoryFilter.IN_STOCK -> getProductsUseCase.getInStockProducts()
                            InventoryFilter.LOW_STOCK -> getProductsUseCase.getLowStockProducts()
                            InventoryFilter.OUT_OF_STOCK -> getProductsUseCase.getOutOfStockProducts()
                        }
                    }
                }
                
                productsFlow.collectLatest { products ->
                    _state.value = _state.value.copy(
                        products = products,
                        isLoading = false
                    )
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
     * Observe search query changes with debounce
     */
    private fun observeSearchChanges() {
        viewModelScope.launch {
            _searchQuery
                .debounce(300)
                .collectLatest { query ->
                    loadProducts()
                }
        }
    }
    
    /**
     * Update search query
     */
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }
    
    /**
     * Update inventory filter
     */
    fun updateFilter(filter: InventoryFilter) {
        _state.value = _state.value.copy(selectedFilter = filter, selectedCategory = null)
        loadProducts()
    }
    
    /**
     * Filter by category
     */
    fun filterByCategory(categoryId: Long) {
        _state.value = _state.value.copy(selectedCategory = categoryId)
        loadProducts()
    }
    
    /**
     * Clear category filter
     */
    fun clearCategoryFilter() {
        _state.value = _state.value.copy(selectedCategory = null)
        loadProducts()
    }
    
    /**
     * Get stock status for a product
     */
    fun getStockStatus(product: ProductEntity): StockStatus {
        return StockStatusUtils.getStockStatus(product)
    }
    
    /**
     * Get stock status description
     */
    fun getStatusDescription(status: StockStatus): String {
        return StockStatusUtils.getStatusDescription(status)
    }
}
