package com.tuckpro.ui.viewmodels.sales

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuckpro.data.local.database.entities.SaleEntity
import com.tuckpro.domain.usecase.sales.GetSalesHistoryUseCase
import com.tuckpro.domain.usecase.sales.ReverseSaleResult
import com.tuckpro.domain.usecase.sales.ReverseSaleUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Sales History State
 */
data class SalesHistoryState(
    val sales: List<SaleEntity> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val selectedSale: SaleEntity? = null
)

/**
 * Sales History ViewModel
 * Manages sales history display and reversals
 */
@HiltViewModel
class SalesHistoryViewModel @Inject constructor(
    private val getSalesHistoryUseCase: GetSalesHistoryUseCase,
    private val reverseSaleUseCase: ReverseSaleUseCase
) : ViewModel() {
    
    private val _state = MutableStateFlow(SalesHistoryState())
    val state = _state.asStateFlow()
    
    /**
     * Load all sales (owner only)
     */
    fun loadAllSales() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            try {
                getSalesHistoryUseCase.getAllSales().collectLatest { sales ->
                    _state.value = _state.value.copy(
                        sales = sales,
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
     * Load user's own sales (employee)
     */
    fun loadUserSales(userId: Long) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            try {
                getSalesHistoryUseCase.getSalesByUser(userId).collectLatest { sales ->
                    _state.value = _state.value.copy(
                        sales = sales,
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
     * Select sale for details
     */
    fun selectSale(sale: SaleEntity) {
        _state.value = _state.value.copy(selectedSale = sale)
    }
    
    /**
     * Clear selection
     */
    fun clearSelection() {
        _state.value = _state.value.copy(selectedSale = null)
    }
    
    /**
     * Reverse a sale (owner only)
     */
    fun reverseSale(saleId: Long, userId: Long, reason: String = "Owner reversal") {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            reverseSaleUseCase(saleId, userId, reason).collect { result ->
                when (result) {
                    is ReverseSaleResult.Success -> {
                        _state.value = _state.value.copy(
                            isLoading = false,
                            successMessage = "Sale reversed successfully",
                            selectedSale = null
                        )
                        // Reload sales
                        loadAllSales()
                    }
                    is ReverseSaleResult.SaleNotFound -> {
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = "Sale not found"
                        )
                    }
                    is ReverseSaleResult.AlreadyReversed -> {
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = "Sale has already been reversed"
                        )
                    }
                    is ReverseSaleResult.Error -> {
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
            }
        }
    }
    
    /**
     * Clear messages
     */
    fun clearMessages() {
        _state.value = _state.value.copy(error = null, successMessage = null)
    }
}
