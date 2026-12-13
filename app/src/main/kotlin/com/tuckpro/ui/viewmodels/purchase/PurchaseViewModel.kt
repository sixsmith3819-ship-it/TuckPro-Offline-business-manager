package com.tuckpro.ui.viewmodels.purchase

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuckpro.data.local.database.entities.ProductEntity
import com.tuckpro.data.local.database.entities.SupplierEntity
import com.tuckpro.data.local.datastore.SessionManager
import com.tuckpro.domain.repository.IProductRepository
import com.tuckpro.domain.repository.ISupplierRepository
import com.tuckpro.domain.usecase.purchase.CompletePurchaseResult
import com.tuckpro.domain.usecase.purchase.CompletePurchaseUseCase
import com.tuckpro.domain.usecase.purchase.PurchaseItem
import com.tuckpro.domain.usecase.product.CreateProductResult
import com.tuckpro.domain.usecase.product.CreateProductUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Purchase State
 */
data class PurchaseState(
    val suppliers: List<SupplierEntity> = emptyList(),
    val products: List<ProductEntity> = emptyList(),
    val selectedSupplier: SupplierEntity? = null,
    val purchaseItems: List<PurchaseItem> = emptyList(),
    val totalAmount: Long = 0,
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val isProcessing: Boolean = false,
    val isCreatingProduct: Boolean = false
)

/**
 * Purchase ViewModel
 * Manages purchase recording workflow
 */
@HiltViewModel
class PurchaseViewModel @Inject constructor(
    private val supplierRepository: ISupplierRepository,
    private val productRepository: IProductRepository,
    private val completePurchaseUseCase: CompletePurchaseUseCase,
    private val createProductUseCase: CreateProductUseCase,
    private val sessionManager: SessionManager
) : ViewModel() {
    
    private val _state = MutableStateFlow(PurchaseState())
    val state = _state.asStateFlow()
    
    init {
        loadData()
    }
    
    /**
     * Load suppliers and products
     */
    private fun loadData() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            try {
                supplierRepository.getAllActiveSuppliersFlow().collectLatest { suppliers ->
                    _state.value = _state.value.copy(suppliers = suppliers)
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    error = e.message ?: "Failed to load suppliers"
                )
            }
        }
        
        viewModelScope.launch {
            try {
                productRepository.getAllActiveProductsFlow().collectLatest { products ->
                    _state.value = _state.value.copy(
                        products = products,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    error = e.message ?: "Failed to load products"
                )
            }
        }
    }
    
    /**
     * Select a supplier
     */
    fun selectSupplier(supplier: SupplierEntity) {
        _state.value = _state.value.copy(selectedSupplier = supplier)
    }
    
    /**
     * Search products
     */
    fun searchProducts(query: String) {
        viewModelScope.launch {
            try {
                if (query.isEmpty()) {
                    productRepository.getAllActiveProductsFlow().collectLatest { products ->
                        _state.value = _state.value.copy(products = products)
                    }
                } else {
                    productRepository.searchProductsFlow(query).collectLatest { products ->
                        _state.value = _state.value.copy(products = products)
                    }
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message ?: "Search failed")
            }
        }
    }
    
    /**
     * Add an item to the purchase
     */
    fun addPurchaseItem(product: ProductEntity, quantity: Int, unitCost: Long) {
        if (quantity <= 0 || unitCost <= 0) {
            _state.value = _state.value.copy(error = "Invalid quantity or unit cost")
            return
        }
        
        val newItem = PurchaseItem(
            product = product,
            quantity = quantity,
            unitCost = unitCost
        )
        
        val existingItems = _state.value.purchaseItems.toMutableList()
        
        // Check if product already exists in purchase
        val existingIndex = existingItems.indexOfFirst { it.product.id == product.id }
        
        if (existingIndex >= 0) {
            // Update quantity
            val existing = existingItems[existingIndex]
            existingItems[existingIndex] = existing.copy(quantity = existing.quantity + quantity)
        } else {
            existingItems.add(newItem)
        }
        
        updatePurchaseItems(existingItems)
    }
    
    /**
     * Update a purchase item
     */
    fun updatePurchaseItem(productId: Long, quantity: Int, unitCost: Long) {
        if (quantity <= 0 || unitCost <= 0) {
            _state.value = _state.value.copy(error = "Invalid quantity or unit cost")
            return
        }
        
        val items = _state.value.purchaseItems.toMutableList()
        val index = items.indexOfFirst { it.product.id == productId }
        
        if (index >= 0) {
            items[index] = items[index].copy(quantity = quantity, unitCost = unitCost)
            updatePurchaseItems(items)
        }
    }
    
    /**
     * Remove an item from the purchase
     */
    fun removePurchaseItem(productId: Long) {
        val items = _state.value.purchaseItems
            .filterNot { it.product.id == productId }
            .toMutableList()
        updatePurchaseItems(items)
    }
    
    /**
     * Update purchase items and recalculate total
     */
    private fun updatePurchaseItems(items: List<PurchaseItem>) {
        val total = items.sumOf { it.subtotal }
        _state.value = _state.value.copy(
            purchaseItems = items,
            totalAmount = total,
            error = null
        )
    }
    
    /**
     * Create a new product during purchase entry
     */
    fun createProductQuick(
        name: String,
        sellingPrice: Long,
        costPrice: Long,
        minimumStock: Int,
        unitOfMeasurement: String
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isCreatingProduct = true, error = null)
            
            createProductUseCase(
                name = name,
                description = null,
                categoryId = null,
                sellingPrice = sellingPrice,
                costPrice = costPrice,
                initialStock = 0, // Initial stock will be set by purchase
                minimumStock = minimumStock,
                unitOfMeasurement = unitOfMeasurement
            ).collectLatest { result ->
                when (result) {
                    is CreateProductResult.Success -> {
                        _state.value = _state.value.copy(
                            isCreatingProduct = false,
                            successMessage = "Product created successfully"
                        )
                        loadData()
                    }
                    is CreateProductResult.InvalidName -> {
                        _state.value = _state.value.copy(
                            isCreatingProduct = false,
                            error = "Product name cannot be empty"
                        )
                    }
                    else -> {
                        _state.value = _state.value.copy(
                            isCreatingProduct = false,
                            error = "Failed to create product"
                        )
                    }
                }
            }
        }
    }
    
    /**
     * Complete the purchase
     */
    fun completePurchase(notes: String? = null) {
        val supplier = _state.value.selectedSupplier
        val items = _state.value.purchaseItems
        
        if (supplier == null) {
            _state.value = _state.value.copy(error = "Please select a supplier")
            return
        }
        
        if (items.isEmpty()) {
            _state.value = _state.value.copy(error = "No items in purchase")
            return
        }
        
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
                
                completePurchaseUseCase(
                    supplierId = supplier.id,
                    purchaseItems = items,
                    userId = userId,
                    notes = notes
                ).collectLatest { result ->
                    when (result) {
                        is CompletePurchaseResult.Success -> {
                            _state.value = _state.value.copy(
                                isProcessing = false,
                                successMessage = "Purchase completed successfully (ID: ${result.purchaseId})",
                                selectedSupplier = null,
                                purchaseItems = emptyList(),
                                totalAmount = 0
                            )
                        }
                        is CompletePurchaseResult.EmptyPurchase -> {
                            _state.value = _state.value.copy(
                                isProcessing = false,
                                error = "Cannot save empty purchase"
                            )
                        }
                        is CompletePurchaseResult.SupplierNotFound -> {
                            _state.value = _state.value.copy(
                                isProcessing = false,
                                error = "Supplier not found"
                            )
                        }
                        is CompletePurchaseResult.ProductNotFound -> {
                            _state.value = _state.value.copy(
                                isProcessing = false,
                                error = "One or more products not found"
                            )
                        }
                        is CompletePurchaseResult.Error -> {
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
     * Clear the current purchase
     */
    fun clearPurchase() {
        _state.value = _state.value.copy(
            selectedSupplier = null,
            purchaseItems = emptyList(),
            totalAmount = 0,
            error = null
        )
    }
    
    /**
     * Clear messages
     */
    fun clearMessages() {
        _state.value = _state.value.copy(error = null, successMessage = null)
    }
}
