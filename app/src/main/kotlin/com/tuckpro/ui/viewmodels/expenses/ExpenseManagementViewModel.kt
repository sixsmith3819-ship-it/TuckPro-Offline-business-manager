package com.tuckpro.ui.viewmodels.expenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuckpro.data.local.database.entities.ExpenseEntity
import com.tuckpro.data.local.datastore.SessionManager
import com.tuckpro.domain.usecase.expenses.CreateExpenseResult
import com.tuckpro.domain.usecase.expenses.CreateExpenseUseCase
import com.tuckpro.domain.usecase.expenses.DeleteExpenseResult
import com.tuckpro.domain.usecase.expenses.DeleteExpenseUseCase
import com.tuckpro.domain.usecase.expenses.GetExpensesResult
import com.tuckpro.domain.usecase.expenses.GetExpensesUseCase
import com.tuckpro.domain.usecase.expenses.UpdateExpenseResult
import com.tuckpro.domain.usecase.expenses.UpdateExpenseUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Expense Management State
 */
data class ExpenseManagementState(
    val expenses: List<ExpenseEntity> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val isProcessing: Boolean = false,
    val selectedExpense: ExpenseEntity? = null,
    val filterCategory: String? = null
)

/**
 * Expense Management ViewModel
 */
@HiltViewModel
class ExpenseManagementViewModel @Inject constructor(
    private val createExpenseUseCase: CreateExpenseUseCase,
    private val updateExpenseUseCase: UpdateExpenseUseCase,
    private val getExpensesUseCase: GetExpensesUseCase,
    private val deleteExpenseUseCase: DeleteExpenseUseCase,
    private val sessionManager: SessionManager
) : ViewModel() {
    
    private val _state = MutableStateFlow(ExpenseManagementState())
    val state = _state.asStateFlow()
    
    init {
        loadExpenses()
    }
    
    /**
     * Load all recent expenses
     */
    fun loadExpenses() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            getExpensesUseCase(limit = 100).collectLatest { result ->
                when (result) {
                    is GetExpensesResult.Success -> {
                        _state.value = _state.value.copy(
                            expenses = result.expenses,
                            isLoading = false
                        )
                    }
                    is GetExpensesResult.Error -> {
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
     * Load expenses by category
     */
    fun loadExpensesByCategory(category: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null, filterCategory = category)
            
            getExpensesUseCase(category = category).collectLatest { result ->
                when (result) {
                    is GetExpensesResult.Success -> {
                        _state.value = _state.value.copy(
                            expenses = result.expenses,
                            isLoading = false
                        )
                    }
                    is GetExpensesResult.Error -> {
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
     * Load expenses by date range
     */
    fun loadExpensesByDateRange(startDate: Long, endDate: Long) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            getExpensesUseCase(startDate = startDate, endDate = endDate).collectLatest { result ->
                when (result) {
                    is GetExpensesResult.Success -> {
                        _state.value = _state.value.copy(
                            expenses = result.expenses,
                            isLoading = false
                        )
                    }
                    is GetExpensesResult.Error -> {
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
     * Create a new expense
     */
    fun createExpense(
        description: String,
        category: String,
        amount: Long,
        notes: String? = null
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isProcessing = true, error = null)
            
            sessionManager.getCurrentUserId().collectLatest { userId ->
                if (userId == null) {
                    _state.value = _state.value.copy(
                        isProcessing = false,
                        error = "User session not found"
                    )
                    return@collectLatest
                }
                
                createExpenseUseCase(description, category, amount, userId, notes)
                    .collectLatest { result ->
                        when (result) {
                            is CreateExpenseResult.Success -> {
                                _state.value = _state.value.copy(
                                    isProcessing = false,
                                    successMessage = "Expense recorded successfully"
                                )
                                loadExpenses()
                            }
                            is CreateExpenseResult.InvalidDescription -> {
                                _state.value = _state.value.copy(
                                    isProcessing = false,
                                    error = "Description is required"
                                )
                            }
                            is CreateExpenseResult.InvalidCategory -> {
                                _state.value = _state.value.copy(
                                    isProcessing = false,
                                    error = "Category is required"
                                )
                            }
                            is CreateExpenseResult.InvalidAmount -> {
                                _state.value = _state.value.copy(
                                    isProcessing = false,
                                    error = "Amount must be greater than zero"
                                )
                            }
                            is CreateExpenseResult.Error -> {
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
     * Update an expense
     */
    fun updateExpense(
        expenseId: Long,
        description: String,
        category: String,
        amount: Long,
        notes: String? = null
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isProcessing = true, error = null)
            
            updateExpenseUseCase(expenseId, description, category, amount, notes)
                .collectLatest { result ->
                    when (result) {
                        is UpdateExpenseResult.Success -> {
                            _state.value = _state.value.copy(
                                isProcessing = false,
                                successMessage = "Expense updated successfully"
                            )
                            loadExpenses()
                        }
                        is UpdateExpenseResult.ExpenseNotFound -> {
                            _state.value = _state.value.copy(
                                isProcessing = false,
                                error = "Expense not found"
                            )
                        }
                        is UpdateExpenseResult.InvalidDescription -> {
                            _state.value = _state.value.copy(
                                isProcessing = false,
                                error = "Description is required"
                            )
                        }
                        is UpdateExpenseResult.InvalidCategory -> {
                            _state.value = _state.value.copy(
                                isProcessing = false,
                                error = "Category is required"
                            )
                        }
                        is UpdateExpenseResult.InvalidAmount -> {
                            _state.value = _state.value.copy(
                                isProcessing = false,
                                error = "Amount must be greater than zero"
                            )
                        }
                        is UpdateExpenseResult.Error -> {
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
     * Delete an expense
     */
    fun deleteExpense(expenseId: Long) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isProcessing = true, error = null)
            
            deleteExpenseUseCase(expenseId).collectLatest { result ->
                when (result) {
                    is DeleteExpenseResult.Success -> {
                        _state.value = _state.value.copy(
                            isProcessing = false,
                            successMessage = "Expense deleted successfully"
                        )
                        loadExpenses()
                    }
                    is DeleteExpenseResult.ExpenseNotFound -> {
                        _state.value = _state.value.copy(
                            isProcessing = false,
                            error = "Expense not found"
                        )
                    }
                    is DeleteExpenseResult.Error -> {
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
     * Select an expense for editing
     */
    fun selectExpense(expense: ExpenseEntity) {
        _state.value = _state.value.copy(selectedExpense = expense)
    }
    
    /**
     * Clear selection
     */
    fun clearSelection() {
        _state.value = _state.value.copy(selectedExpense = null)
    }
    
    /**
     * Clear messages
     */
    fun clearMessages() {
        _state.value = _state.value.copy(error = null, successMessage = null)
    }
}
