package com.tuckpro.ui.viewmodels.product

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuckpro.domain.repository.ICategoryRepository
import com.tuckpro.domain.usecase.product.CreateProductResult
import com.tuckpro.domain.usecase.product.CreateProductUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import com.tuckpro.data.local.database.entities.CategoryEntity
import javax.inject.Inject

/**
 * Product Management State
 */
data class ProductManagementState(
    val categories: List<CategoryEntity> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val isCreating: Boolean = false
)

/**
 * Product Management ViewModel
 * Manages product creation and registration
 */
@HiltViewModel
class ProductManagementViewModel @Inject constructor(
    private val createProductUseCase: CreateProductUseCase,
    private val categoryRepository: ICategoryRepository
) : ViewModel() {
    
    private val _state = MutableStateFlow(ProductManagementState())
    val state = _state.asStateFlow()
    
    init {
        loadCategories()
    }
    
    /**
     * Load available categories
     */
    private fun loadCategories() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            try {
                categoryRepository.getAllCategoriesFlow().collectLatest { categories ->
                    _state.value = _state.value.copy(
                        categories = categories,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load categories"
                )
            }
        }
    }
    
    /**
     * Create a new product
     */
    fun createProduct(
        name: String,
        description: String?,
        categoryId: Long?,
        sellingPrice: Long,
        costPrice: Long,
        initialStock: Int,
        minimumStock: Int,
        unitOfMeasurement: String
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isCreating = true, error = null)
            
            createProductUseCase(
                name = name,
                description = description,
                categoryId = categoryId,
                sellingPrice = sellingPrice,
                costPrice = costPrice,
                initialStock = initialStock,
                minimumStock = minimumStock,
                unitOfMeasurement = unitOfMeasurement
            ).collectLatest { result ->
                when (result) {
                    is CreateProductResult.Success -> {
                        _state.value = _state.value.copy(
                            isCreating = false,
                            successMessage = "Product created successfully (ID: ${result.productId})"
                        )
                    }
                    is CreateProductResult.InvalidName -> {
                        _state.value = _state.value.copy(
                            isCreating = false,
                            error = "Product name cannot be empty"
                        )
                    }
                    is CreateProductResult.InvalidPrice -> {
                        _state.value = _state.value.copy(
                            isCreating = false,
                            error = "Invalid price (must be positive)"
                        )
                    }
                    is CreateProductResult.InvalidStock -> {
                        _state.value = _state.value.copy(
                            isCreating = false,
                            error = "Invalid stock quantity"
                        )
                    }
                    is CreateProductResult.InvalidMinimumStock -> {
                        _state.value = _state.value.copy(
                            isCreating = false,
                            error = "Invalid minimum stock level"
                        )
                    }
                    is CreateProductResult.Error -> {
                        _state.value = _state.value.copy(
                            isCreating = false,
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
