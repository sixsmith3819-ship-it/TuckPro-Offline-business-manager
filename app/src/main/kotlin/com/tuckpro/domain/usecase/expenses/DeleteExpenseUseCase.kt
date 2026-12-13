package com.tuckpro.domain.usecase.expenses

import com.tuckpro.domain.repository.IExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Delete Expense Result
 */
sealed class DeleteExpenseResult {
    object Success : DeleteExpenseResult()
    object ExpenseNotFound : DeleteExpenseResult()
    data class Error(val message: String) : DeleteExpenseResult()
}

/**
 * Delete Expense Use Case
 */
class DeleteExpenseUseCase(
    private val expenseRepository: IExpenseRepository
) {
    operator fun invoke(expenseId: Long): Flow<DeleteExpenseResult> = flow {
        try {
            val expense = expenseRepository.getExpenseById(expenseId)
            if (expense == null) {
                emit(DeleteExpenseResult.ExpenseNotFound)
                return@flow
            }
            
            expenseRepository.deleteExpense(expense)
            emit(DeleteExpenseResult.Success)
            
        } catch (e: Exception) {
            emit(DeleteExpenseResult.Error(e.message ?: "Unknown error"))
        }
    }
}
