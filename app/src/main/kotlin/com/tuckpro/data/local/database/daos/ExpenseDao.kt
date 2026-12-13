package com.tuckpro.data.local.database.daos

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tuckpro.data.local.database.entities.ExpenseEntity
import kotlinx.coroutines.flow.Flow

/**
 * Expense Data Access Object
 * Handles database operations for business expenses
 */
@Dao
interface ExpenseDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity): Long
    
    @Update
    suspend fun updateExpense(expense: ExpenseEntity)
    
    @Delete
    suspend fun deleteExpense(expense: ExpenseEntity)
    
    @Query("SELECT * FROM expenses WHERE id = :expenseId")
    suspend fun getExpenseById(expenseId: Long): ExpenseEntity?
    
    @Query("SELECT * FROM expenses WHERE userId = :userId ORDER BY createdAt DESC")
    suspend fun getExpensesByUser(userId: Long): List<ExpenseEntity>
    
    @Query("SELECT * FROM expenses WHERE category = :category ORDER BY createdAt DESC")
    suspend fun getExpensesByCategory(category: String): List<ExpenseEntity>
    
    @Query("SELECT * FROM expenses WHERE createdAt >= :startDate AND createdAt < :endDate ORDER BY createdAt DESC")
    suspend fun getExpensesByDateRange(startDate: Long, endDate: Long): List<ExpenseEntity>
    
    @Query("SELECT * FROM expenses WHERE category = :category AND createdAt >= :startDate AND createdAt < :endDate ORDER BY createdAt DESC")
    suspend fun getExpensesByCategoryAndDateRange(category: String, startDate: Long, endDate: Long): List<ExpenseEntity>
    
    @Query("SELECT * FROM expenses ORDER BY createdAt DESC LIMIT :limit")
    suspend fun getRecentExpenses(limit: Int = 20): List<ExpenseEntity>
    
    @Query("SELECT * FROM expenses ORDER BY createdAt DESC LIMIT :limit")
    fun getRecentExpensesFlow(limit: Int = 20): Flow<List<ExpenseEntity>>
    
    @Query("SELECT SUM(amount) FROM expenses WHERE createdAt >= :startDate AND createdAt < :endDate")
    suspend fun getTotalExpenses(startDate: Long, endDate: Long): Long?
    
    @Query("SELECT SUM(amount) FROM expenses WHERE category = :category AND createdAt >= :startDate AND createdAt < :endDate")
    suspend fun getTotalExpensesByCategory(category: String, startDate: Long, endDate: Long): Long?
    
    @Query("SELECT COUNT(*) FROM expenses WHERE createdAt >= :startDate AND createdAt < :endDate")
    suspend fun getExpenseCount(startDate: Long, endDate: Long): Int
}
