package com.tuckpro.domain.repository

import com.tuckpro.data.local.database.daos.CategoryDao
import com.tuckpro.data.local.database.entities.CategoryEntity
import kotlinx.coroutines.flow.Flow

/**
 * Category Repository Interface
 */
interface ICategoryRepository {
    suspend fun createCategory(category: CategoryEntity): Long
    suspend fun updateCategory(category: CategoryEntity)
    suspend fun deleteCategory(category: CategoryEntity)
    suspend fun getCategoryById(categoryId: Long): CategoryEntity?
    fun getCategoryByIdFlow(categoryId: Long): Flow<CategoryEntity?>
    suspend fun getAllCategories(): List<CategoryEntity>
    fun getAllCategoriesFlow(): Flow<List<CategoryEntity>>
}

/**
 * Category Repository Implementation
 */
class CategoryRepository(
    private val categoryDao: CategoryDao
) : ICategoryRepository {
    
    override suspend fun createCategory(category: CategoryEntity): Long {
        return categoryDao.insertCategory(category)
    }
    
    override suspend fun updateCategory(category: CategoryEntity) {
        categoryDao.updateCategory(category)
    }
    
    override suspend fun deleteCategory(category: CategoryEntity) {
        categoryDao.deleteCategory(category)
    }
    
    override suspend fun getCategoryById(categoryId: Long): CategoryEntity? {
        return categoryDao.getCategoryById(categoryId)
    }
    
    override fun getCategoryByIdFlow(categoryId: Long): Flow<CategoryEntity?> {
        return categoryDao.getCategoryByIdFlow(categoryId)
    }
    
    override suspend fun getAllCategories(): List<CategoryEntity> {
        return categoryDao.getAllCategories()
    }
    
    override fun getAllCategoriesFlow(): Flow<List<CategoryEntity>> {
        return categoryDao.getAllCategoriesFlow()
    }
}
