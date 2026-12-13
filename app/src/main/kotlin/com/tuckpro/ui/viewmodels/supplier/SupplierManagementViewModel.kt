package com.tuckpro.ui.viewmodels.supplier

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuckpro.data.local.database.entities.SupplierEntity
import com.tuckpro.domain.usecase.supplier.CreateSupplierResult
import com.tuckpro.domain.usecase.supplier.CreateSupplierUseCase
import com.tuckpro.domain.usecase.supplier.DeactivateSupplierUseCase
import com.tuckpro.domain.usecase.supplier.UpdateSupplierResult
import com.tuckpro.domain.usecase.supplier.UpdateSupplierUseCase
import com.tuckpro.domain.repository.ISupplierRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Supplier Management State
 */
data class SupplierManagementState(
    val suppliers: List<SupplierEntity> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val isProcessing: Boolean = false,
    val selectedSupplier: SupplierEntity? = null
)

/**
 * Supplier Management ViewModel
 * Manages supplier CRUD operations
 */
@HiltViewModel
class SupplierManagementViewModel @Inject constructor(
    private val createSupplierUseCase: CreateSupplierUseCase,
    private val updateSupplierUseCase: UpdateSupplierUseCase,
    private val deactivateSupplierUseCase: DeactivateSupplierUseCase,
    private val supplierRepository: ISupplierRepository
) : ViewModel() {
    
    private val _state = MutableStateFlow(SupplierManagementState())
    val state = _state.asStateFlow()
    
    init {
        loadSuppliers()
    }
    
    /**
     * Load all active suppliers
     */
    fun loadSuppliers() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            try {
                supplierRepository.getAllActiveSuppliersFlow().collectLatest { suppliers ->
                    _state.value = _state.value.copy(
                        suppliers = suppliers,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load suppliers"
                )
            }
        }
    }
    
    /**
     * Search suppliers by name
     */
    fun searchSuppliers(query: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            try {
                if (query.isEmpty()) {
                    loadSuppliers()
                } else {
                    supplierRepository.searchSuppliersFlow(query).collectLatest { suppliers ->
                        _state.value = _state.value.copy(
                            suppliers = suppliers,
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Search failed"
                )
            }
        }
    }
    
    /**
     * Create a new supplier
     */
    fun createSupplier(
        name: String,
        phoneNumber: String? = null,
        address: String? = null,
        notes: String? = null
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isProcessing = true, error = null)
            
            createSupplierUseCase(
                name = name,
                phoneNumber = phoneNumber,
                address = address,
                notes = notes
            ).collectLatest { result ->
                when (result) {
                    is CreateSupplierResult.Success -> {
                        _state.value = _state.value.copy(
                            isProcessing = false,
                            successMessage = "Supplier created successfully (ID: ${result.supplierId})"
                        )
                        loadSuppliers()
                    }
                    is CreateSupplierResult.InvalidName -> {
                        _state.value = _state.value.copy(
                            isProcessing = false,
                            error = "Supplier name cannot be empty"
                        )
                    }
                    is CreateSupplierResult.Error -> {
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
     * Update an existing supplier
     */
    fun updateSupplier(
        supplierId: Long,
        name: String,
        phoneNumber: String? = null,
        address: String? = null,
        notes: String? = null
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isProcessing = true, error = null)
            
            updateSupplierUseCase(
                supplierId = supplierId,
                name = name,
                phoneNumber = phoneNumber,
                address = address,
                notes = notes
            ).collectLatest { result ->
                when (result) {
                    is UpdateSupplierResult.Success -> {
                        _state.value = _state.value.copy(
                            isProcessing = false,
                            successMessage = "Supplier updated successfully"
                        )
                        loadSuppliers()
                    }
                    is UpdateSupplierResult.InvalidName -> {
                        _state.value = _state.value.copy(
                            isProcessing = false,
                            error = "Supplier name cannot be empty"
                        )
                    }
                    is UpdateSupplierResult.SupplierNotFound -> {
                        _state.value = _state.value.copy(
                            isProcessing = false,
                            error = "Supplier not found"
                        )
                    }
                    is UpdateSupplierResult.Error -> {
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
     * Deactivate a supplier (soft delete)
     */
    fun deactivateSupplier(supplierId: Long) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isProcessing = true, error = null)
            
            deactivateSupplierUseCase(supplierId).collectLatest { result ->
                when (result) {
                    is DeactivateSupplierResult.Success -> {
                        _state.value = _state.value.copy(
                            isProcessing = false,
                            successMessage = "Supplier deactivated successfully"
                        )
                        loadSuppliers()
                    }
                    is DeactivateSupplierResult.SupplierNotFound -> {
                        _state.value = _state.value.copy(
                            isProcessing = false,
                            error = "Supplier not found"
                        )
                    }
                    is DeactivateSupplierResult.Error -> {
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
     * Select a supplier for detailed view
     */
    fun selectSupplier(supplier: SupplierEntity) {
        _state.value = _state.value.copy(selectedSupplier = supplier)
    }
    
    /**
     * Clear selection
     */
    fun clearSelection() {
        _state.value = _state.value.copy(selectedSupplier = null)
    }
    
    /**
     * Clear messages
     */
    fun clearMessages() {
        _state.value = _state.value.copy(error = null, successMessage = null)
    }
}
