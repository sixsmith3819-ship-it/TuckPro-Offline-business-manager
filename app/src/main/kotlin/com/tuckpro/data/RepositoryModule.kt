package com.tuckpro.data

import com.tuckpro.data.local.database.daos.CategoryDao
import com.tuckpro.data.local.database.daos.ExpenseDao
import com.tuckpro.data.local.database.daos.ProductDao
import com.tuckpro.data.local.database.daos.SaleDao
import com.tuckpro.data.local.database.daos.SupplierDao
import com.tuckpro.data.local.database.daos.UserDao
import com.tuckpro.domain.repository.CategoryRepository
import com.tuckpro.domain.repository.ExpenseRepository
import com.tuckpro.domain.repository.ICategoryRepository
import com.tuckpro.domain.repository.IExpenseRepository
import com.tuckpro.domain.repository.IProductRepository
import com.tuckpro.domain.repository.ISalesRepository
import com.tuckpro.domain.repository.ISaleRepository
import com.tuckpro.domain.repository.ISupplierRepository
import com.tuckpro.domain.repository.IUserRepository
import com.tuckpro.domain.repository.ProductRepository
import com.tuckpro.domain.repository.SaleRepository
import com.tuckpro.domain.repository.SalesRepository
import com.tuckpro.domain.repository.SupplierRepository
import com.tuckpro.domain.repository.UserRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt Module for repository dependency injection
 * Provides repository instances to the application
 */
@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    
    @Provides
    @Singleton
    fun provideUserRepository(userDao: UserDao): IUserRepository {
        return UserRepository(userDao)
    }
    
    @Provides
    @Singleton
    fun provideProductRepository(productDao: ProductDao): IProductRepository {
        return ProductRepository(productDao)
    }
    
    @Provides
    @Singleton
    fun provideSaleRepository(saleDao: SaleDao): ISaleRepository {
        return SaleRepository(saleDao)
    }
    
    @Provides
    @Singleton
    fun provideCategoryRepository(categoryDao: CategoryDao): ICategoryRepository {
        return CategoryRepository(categoryDao)
    }
    
    @Provides
    @Singleton
    fun provideSupplierRepository(supplierDao: SupplierDao): ISupplierRepository {
        return SupplierRepository(supplierDao)
    }
    
    @Provides
    @Singleton
    fun provideExpenseRepository(expenseDao: ExpenseDao): IExpenseRepository {
        return ExpenseRepository(expenseDao)
    }
    
    @Provides
    @Singleton
    fun provideSalesRepository(saleDao: SaleDao): ISalesRepository {
        return SalesRepository(saleDao)
    }
}
