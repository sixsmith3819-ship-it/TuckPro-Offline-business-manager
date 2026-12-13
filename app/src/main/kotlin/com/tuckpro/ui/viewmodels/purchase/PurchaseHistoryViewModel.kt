package com.tuckpro.ui.viewmodels.purchase

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuckpro.data.local.database.daos.PurchaseDao
import com.tuckpro.domain.usecase.purchase.GetPurchaseHistoryResult
import com.tuckpro.domain.usecase.purchase.GetPurchaseHistoryUseCase
import com.tuckpro.domain.usecase.purchase.ReversePurchaseResult
import com.tuckpro.domain.usecase.purchase.ReversePurchaseUseCase
import com.tuckpro.domain.repository.ISupplierRepository
import com.tuckpro.data.local.datastore.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import com.tuckpro.data.local.database.entities.PurchaseEntity
import com.tuckpro.data.local.database.entities.PurchaseItemEntity
import javax.inject.Inject

/**
 * Purchase with details
 */
data class PurchaseDetail(
    val purchase: PurchaseEntity,
    val items: List<PurchaseItemEntity> = emptyList(),
    val supplierName: String = ""
)

/**
 * Purchase History State
 */
data class PurchaseHistoryState(
    val purchases: List<PurchaseDetail> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val isProcessing: Boolean = false,
    val selectedPurchaseId: Long? = null,
    val filterBySupplierId: Long? = null
)

/**
 * Purchase History ViewModel
 * Manages purchase history viewing and reversals
 */
@HiltViewModel
class PurchaseHistoryViewModel @Inject constructor(
    private val getPurchaseHistoryUseCase: GetPurchaseHistoryUseCase,
    private val reversePurchaseUseCase: ReversePurchaseUseCase,
    private val purchaseDao: PurchaseDao,
    private val supplierRepository: ISupplierRepository,
    private val sessionManager: SessionManager
) : ViewModel() {
    
    private val _state = MutableStateFlow(PurchaseHistoryState())
    val state = _state.asStateFlow()
    
    init {
        loadPurchaseHistory()
    }
    
    /**
     * Load all purchase history
     */
    fun loadPurchaseHistory() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            getPurchaseHistoryUseCase().collectLatest { result ->
                when (result) {
                    is GetPurchaseHistoryResult.Success -> {
                        // Enrich purchases with items and supplier names
                        val enrichedPurchases = result.purchases.map { purchase ->
                            val items = purchaseDao.getPurchaseItems(purchase.id)
                            val supplier = supplierRepository.getSupplierById(purchase.supplierId)
                            
                            PurchaseDetail(
                                purchase = purchase,
                                items = items,
                                supplierName = supplier?.name ?: "Unknown"
                            )
                        }
                        
                        _state.value = _state.value.copy(
                            purchases = enrichedPurchases,
                            isLoading = false
                        )
                    }
                    is GetPurchaseHistoryResult.Error -> {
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
     * Load purchases by supplier
     */
    fun loadPurchasesBySupplier(supplierId: Long) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null,
                filterBySupplierId = supplierId
            )
            
            getPurchaseHistoryUseCase(supplierId = supplierId).collectLatest { result ->
                when (result) {
                    is GetPurchaseHistoryResult.Success -> {
                        val enrichedPurchases = result.purchases.map { purchase ->
                            val items = purchaseDao.getPurchaseItems(purchase.id)
                            val supplier = supplierRepository.getSupplierById(purchase.supplierId)
                            
                            PurchaseDetail(
                                purchase = purchase,
                                items = items,
                                supplierName = supplier?.name ?: "Unknown"
                            )
                        }
                        
                        _state.value = _state.value.copy(
                            purchases = enrichedPurchases,
                            isLoading = false
                        )
                    }
                    is GetPurchaseHistoryResult.Error -> {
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
     * Load purchases by date range
     */
    fun loadPurchasesByDateRange(startDate: Long, endDate: Long) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            getPurchaseHistoryUseCase(
                startDate = startDate,
                endDate = endDate
            ).collectLatest { result ->
                when (result) {
                    is GetPurchaseHistoryResult.Success -> {
                        val enrichedPurchases = result.purchases.map { purchase ->
                            val items = purchaseDao.getPurchaseItems(purchase.id)
                            val supplier = supplierRepository.getSupplierById(purchase.supplierId)
                            
                            PurchaseDetail(
                                purchase = purchase,
                                items = items,
                                supplierName = supplier?.name ?: "Unknown"
                            )
                        }
                        
                        _state.value = _state.value.copy(
                            purchases = enrichedPurchases,
                            isLoading = false
                        )
                    }
                    is GetPurchaseHistoryResult.Error -> {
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
     * Load recent purchases
     */
    fun loadRecentPurchases(limit: Int = 20) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            getPurchaseHistoryUseCase(limit = limit).collectLatest { result ->
                when (result) {
                    is GetPurchaseHistoryResult.Success -> {
                        val enrichedPurchases = result.purchases.map { purchase ->
                            val items = purchaseDao.getPurchaseItems(purchase.id)
                            val supplier = supplierRepository.getSupplierById(purchase.supplierId)
                            
                            PurchaseDetail(
                                purchase = purchase,
                                items = items,
                                supplierName = supplier?.name ?: "Unknown"
                            )
                        }
                        
                        _state.value = _state.value.copy(
                            purchases = enrichedPurchases,
                            isLoading = false
                        )
                    }
                    is GetPurchaseHistoryResult.Error -> {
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
     * Select a purchase for detailed view
     */
    fun selectPurchase(purchaseId: Long) {
        _state.value = _state.value.copy(selectedPurchaseId = purchaseId)
    }
    
    /**
     * Clear selection
     */
    fun clearSelection() {
        _state.value = _state.value.copy(selectedPurchaseId = null)
    }
    
    /**
     * Reverse a purchase (with safe error handling)
     */
    fun reversePurchase(purchaseId: Long, reason: String = "Owner reversal") {
        viewModelScope.launch {
            _state.value = _state.value.copy(isProcessing = true, error = null)
            
            // Get current user ID from session
            sessionManager.getCurrentUserId().collectLatest { userId ->
                if (userId == null) {
                    _state.value = _state.value.copy(
                        isProcessing = false,
                        error = "User session not found"
                    )
                    return@collectLatest
                }
                
                reversePurchaseUseCase(purchaseId, userId, reason).collectLatest { result ->
                    when (result) {
                        is ReversePurchaseResult.Success -> {
                            _state.value = _state.value.copy(
                                isProcessing = false,
                                successMessage = "Purchase reversed successfully",
                                selectedPurchaseId = null
                            )
                            loadPurchaseHistory()
                        }
                        is ReversePurchaseResult.PurchaseNotFound -> {
                            _state.value = _state.value.copy(
                                isProcessing = false,
                                error = "Purchase not found"
                            )
                        }
                        is ReversePurchaseResult.InsufficientStock -> {
                            _state.value = _state.value.copy(
                                isProcessing = false,
                                error = "Cannot reverse: Insufficient stock for one or more items"
                            )
                        }
                        is ReversePurchaseResult.Error -> {
                            _state.value = _state.value.copy(
                                isProcessing = false,
                                error = result.message
                            )
                        }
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
