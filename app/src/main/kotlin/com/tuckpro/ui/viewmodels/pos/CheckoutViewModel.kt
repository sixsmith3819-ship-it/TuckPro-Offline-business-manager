package com.tuckpro.ui.viewmodels.pos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuckpro.domain.usecase.sales.CartItem
import com.tuckpro.domain.usecase.sales.CompleteSaleResult
import com.tuckpro.domain.usecase.sales.CompleteSaleUseCase
import com.tuckpro.data.local.database.entities.SaleEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Checkout State
 */
data class CheckoutState(
    val isProcessing: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val saleId: Long? = null,
    val transactionNumber: String? = null
)

/**
 * Checkout ViewModel
 * Manages checkout and payment processing
 */
@HiltViewModel
class CheckoutViewModel @Inject constructor(
    private val completeSaleUseCase: CompleteSaleUseCase
) : ViewModel() {
    
    private val _state = MutableStateFlow(CheckoutState())
    val state = _state.asStateFlow()
    
    /**
     * Process payment and complete sale
     */
    fun processPayment(
        cartItems: List<CartItem>,
        paymentMethod: String,
        userId: Long,
        notes: String? = null
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isProcessing = true, error = null)
            
            completeSaleUseCase(
                cartItems = cartItems,
                paymentMethod = paymentMethod,
                userId = userId,
                notes = notes
            ).collect { result ->
                when (result) {
                    is CompleteSaleResult.Success -> {
                        _state.value = _state.value.copy(
                            isProcessing = false,
                            successMessage = "Sale completed",
                            saleId = result.saleId,
                            transactionNumber = result.transactionNumber
                        )
                    }
                    is CompleteSaleResult.InvalidPaymentMethod -> {
                        _state.value = _state.value.copy(
                            isProcessing = false,
                            error = "Invalid payment method"
                        )
                    }
                    is CompleteSaleResult.InsufficientStock -> {
                        _state.value = _state.value.copy(
                            isProcessing = false,
                            error = "Insufficient stock for one or more items"
                        )
                    }
                    is CompleteSaleResult.EmptyCart -> {
                        _state.value = _state.value.copy(
                            isProcessing = false,
                            error = "Cart is empty"
                        )
                    }
                    is CompleteSaleResult.Error -> {
                        _state.value = _state.value.copy(
                            isProcessing = false,
                            error = result.message
                        )
                    }
                }
            }
        }
    }
    
    /**
     * Clear state
     */
    fun clearState() {
        _state.value = CheckoutState()
    }
    
    /**
     * Get payment methods
     */
    fun getPaymentMethods(): List<Pair<String, String>> {
        return listOf(
            SaleEntity.PAYMENT_CASH to "Cash",
            SaleEntity.PAYMENT_ECOCASH to "EcoCash",
            SaleEntity.PAYMENT_OTHER to "Other"
        )
    }
}
