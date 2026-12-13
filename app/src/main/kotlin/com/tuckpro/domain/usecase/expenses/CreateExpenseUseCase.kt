package com.tuckpro.domain.usecase.expenses

import com.tuckpro.data.local.database.entities.ExpenseEntity
import com.tuckpro.domain.repository.IExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Create Expense Result
 */
sealed class CreateExpenseResult {
    data class Success(val expenseId: Long) : CreateExpenseResult()
    object InvalidDescription : CreateExpenseResult()
    object InvalidAmount : CreateExpenseResult()
    object InvalidCategory : CreateExpenseResult()
    data class Error(val message: String) : CreateExpenseResult()
}

/**
 * Create Expense Use Case
 */
class CreateExpenseUseCase(
    private val expenseRepository: IExpenseRepository
) {
    operator fun invoke(
        description: String,
        category: String,
        amount: Long,
        userId: Long,
        notes: String? = null
    ): Flow<CreateExpenseResult> = flow {
        try {
            if (description.isBlank()) {
                emit(CreateExpenseResult.InvalidDescription)
                return@flow
            }
            
            if (category.isBlank()) {
                emit(CreateExpenseResult.InvalidCategory)
                return@flow
            }
            
            if (amount <= 0) {
                emit(CreateExpenseResult.InvalidAmount)
                return@flow
            }
            
            val expense = ExpenseEntity(
                description = description.trim(),
                category = category.trim(),
                amount = amount,
                userId = userId,
                notes = notes?.trim()
            )
            
            val expenseId = expenseRepository.createExpense(expense)
            emit(CreateExpenseResult.Success(expenseId))
            
        } catch (e: Exception) {
            emit(CreateExpenseResult.Error(e.message ?: "Unknown error"))
        }
    }
}
