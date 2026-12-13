package com.tuckpro.domain.usecase.expenses

import com.tuckpro.domain.repository.IExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Update Expense Result
 */
sealed class UpdateExpenseResult {
    object Success : UpdateExpenseResult()
    object ExpenseNotFound : UpdateExpenseResult()
    object InvalidDescription : UpdateExpenseResult()
    object InvalidAmount : UpdateExpenseResult()
    object InvalidCategory : UpdateExpenseResult()
    data class Error(val message: String) : UpdateExpenseResult()
}

/**
 * Update Expense Use Case
 */
class UpdateExpenseUseCase(
    private val expenseRepository: IExpenseRepository
) {
    operator fun invoke(
        expenseId: Long,
        description: String,
        category: String,
        amount: Long,
        notes: String? = null
    ): Flow<UpdateExpenseResult> = flow {
        try {
            val expense = expenseRepository.getExpenseById(expenseId)
            if (expense == null) {
                emit(UpdateExpenseResult.ExpenseNotFound)
                return@flow
            }
            
            if (description.isBlank()) {
                emit(UpdateExpenseResult.InvalidDescription)
                return@flow
            }
            
            if (category.isBlank()) {
                emit(UpdateExpenseResult.InvalidCategory)
                return@flow
            }
            
            if (amount <= 0) {
                emit(UpdateExpenseResult.InvalidAmount)
                return@flow
            }
            
            val updatedExpense = expense.copy(
                description = description.trim(),
                category = category.trim(),
                amount = amount,
                notes = notes?.trim()
            )
            
            expenseRepository.updateExpense(updatedExpense)
            emit(UpdateExpenseResult.Success)
            
        } catch (e: Exception) {
            emit(UpdateExpenseResult.Error(e.message ?: "Unknown error"))
        }
    }
}
