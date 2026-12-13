package com.tuckpro.domain.usecase.expenses

import com.tuckpro.data.local.database.entities.ExpenseEntity
import com.tuckpro.domain.repository.IExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Get Expenses Result
 */
sealed class GetExpensesResult {
    data class Success(val expenses: List<ExpenseEntity>) : GetExpensesResult()
    data class Error(val message: String) : GetExpensesResult()
}

/**
 * Get Expenses Use Case
 * Retrieves expenses with optional filtering
 */
class GetExpensesUseCase(
    private val expenseRepository: IExpenseRepository
) {
    operator fun invoke(
        category: String? = null,
        startDate: Long? = null,
        endDate: Long? = null,
        limit: Int? = null
    ): Flow<GetExpensesResult> = flow {
        try {
            val expenses = when {
                category != null && startDate != null && endDate != null -> {
                    // Filter by category and date range
                    expenseRepository.getExpensesByCategoryAndDateRange(category, startDate, endDate)
                }
                category != null -> {
                    // Filter by category only
                    expenseRepository.getExpensesByCategory(category)
                }
                startDate != null && endDate != null -> {
                    // Filter by date range only
                    expenseRepository.getExpensesByDateRange(startDate, endDate)
                }
                limit != null -> {
                    // Get recent expenses
                    expenseRepository.getRecentExpenses(limit)
                }
                else -> {
                    // Get all recent expenses (default limit)
                    expenseRepository.getRecentExpenses(100)
                }
            }
            
            emit(GetExpensesResult.Success(expenses))
            
        } catch (e: Exception) {
            emit(GetExpensesResult.Error(e.message ?: "Error retrieving expenses"))
        }
    }
}
