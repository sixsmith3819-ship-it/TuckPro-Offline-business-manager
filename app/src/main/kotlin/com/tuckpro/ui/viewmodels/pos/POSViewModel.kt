package com.tuckpro.ui.viewmodels.pos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuckpro.domain.usecase.inventory.GetProductsUseCase
import com.tuckpro.domain.usecase.inventory.ProductWithStatus
import com.tuckpro.utils.StockStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * POS State
 */
data class POSState(
    val products: List<ProductWithStatus> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val selectedCategory: Long? = null
)

/**
 * POS ViewModel
 * Manages point of sale product browsing
 */
@HiltViewModel
class POSViewModel @Inject constructor(
    private val getProductsUseCase: GetProductsUseCase
) : ViewModel() {
    
    private val _state = MutableStateFlow(POSState())
    val state = _state.asStateFlow()
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()
    
    init {
        loadProducts()
        observeSearchChanges()
    }
    
    /**
     * Load products based on current filters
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
                        getProductsUseCase.getInStockProducts()
                    }
                }
                
                productsFlow.collectLatest { products ->
                    _state.value = _state.value.copy(
                        products = products.filter { it.stockStatus == StockStatus.IN_STOCK },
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
     * Observe search changes with debounce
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
     * Show all in-stock products
     */
    fun showAllProducts() {
        _searchQuery.value = ""
        _state.value = _state.value.copy(selectedCategory = null)
        loadProducts()
    }
}
