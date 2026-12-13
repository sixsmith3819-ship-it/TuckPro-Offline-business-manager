package com.tuckpro.domain.repository

import com.tuckpro.data.local.database.daos.ExpenseDao
import com.tuckpro.data.local.database.entities.ExpenseEntity
import kotlinx.coroutines.flow.Flow

/**
 * Expense Repository Interface
 * Defines contract for expense data operations
 */
interface IExpenseRepository {
    
    suspend fun createExpense(expense: ExpenseEntity): Long
    
    suspend fun updateExpense(expense: ExpenseEntity)
    
    suspend fun deleteExpense(expense: ExpenseEntity)
    
    suspend fun getExpenseById(expenseId: Long): ExpenseEntity?
    
    suspend fun getExpensesByUser(userId: Long): List<ExpenseEntity>
    
    suspend fun getExpensesByCategory(category: String): List<ExpenseEntity>
    
    suspend fun getExpensesByDateRange(startDate: Long, endDate: Long): List<ExpenseEntity>
    
    suspend fun getExpensesByCategoryAndDateRange(category: String, startDate: Long, endDate: Long): List<ExpenseEntity>
    
    suspend fun getRecentExpenses(limit: Int = 20): List<ExpenseEntity>
    
    fun getRecentExpensesFlow(limit: Int = 20): Flow<List<ExpenseEntity>>
    
    suspend fun getTotalExpenses(startDate: Long, endDate: Long): Long
    
    suspend fun getTotalExpensesByCategory(category: String, startDate: Long, endDate: Long): Long
    
    suspend fun getExpenseCount(startDate: Long, endDate: Long): Int
}

/**
 * Expense Repository Implementation
 */
class ExpenseRepository(
    private val expenseDao: ExpenseDao
) : IExpenseRepository {
    
    override suspend fun createExpense(expense: ExpenseEntity): Long {
        return expenseDao.insertExpense(expense)
    }
    
    override suspend fun updateExpense(expense: ExpenseEntity) {
        expenseDao.updateExpense(expense)
    }
    
    override suspend fun deleteExpense(expense: ExpenseEntity) {
        expenseDao.deleteExpense(expense)
    }
    
    override suspend fun getExpenseById(expenseId: Long): ExpenseEntity? {
        return expenseDao.getExpenseById(expenseId)
    }
    
    override suspend fun getExpensesByUser(userId: Long): List<ExpenseEntity> {
        return expenseDao.getExpensesByUser(userId)
    }
    
    override suspend fun getExpensesByCategory(category: String): List<ExpenseEntity> {
        return expenseDao.getExpensesByCategory(category)
    }
    
    override suspend fun getExpensesByDateRange(startDate: Long, endDate: Long): List<ExpenseEntity> {
        return expenseDao.getExpensesByDateRange(startDate, endDate)
    }
    
    override suspend fun getExpensesByCategoryAndDateRange(category: String, startDate: Long, endDate: Long): List<ExpenseEntity> {
        return expenseDao.getExpensesByCategoryAndDateRange(category, startDate, endDate)
    }
    
    override suspend fun getRecentExpenses(limit: Int): List<ExpenseEntity> {
        return expenseDao.getRecentExpenses(limit)
    }
    
    override fun getRecentExpensesFlow(limit: Int): Flow<List<ExpenseEntity>> {
        return expenseDao.getRecentExpensesFlow(limit)
    }
    
    override suspend fun getTotalExpenses(startDate: Long, endDate: Long): Long {
        return expenseDao.getTotalExpenses(startDate, endDate) ?: 0L
    }
    
    override suspend fun getTotalExpensesByCategory(category: String, startDate: Long, endDate: Long): Long {
        return expenseDao.getTotalExpensesByCategory(category, startDate, endDate) ?: 0L
    }
    
    override suspend fun getExpenseCount(startDate: Long, endDate: Long): Int {
        return expenseDao.getExpenseCount(startDate, endDate)
    }
}
