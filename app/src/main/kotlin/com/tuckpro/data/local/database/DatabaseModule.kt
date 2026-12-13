package com.tuckpro.data.local.database

import android.content.Context
import com.tuckpro.data.local.database.daos.BusinessSettingsDao
import com.tuckpro.data.local.database.daos.CategoryDao
import com.tuckpro.data.local.database.daos.ExpenseDao
import com.tuckpro.data.local.database.daos.ProductDao
import com.tuckpro.data.local.database.daos.PurchaseDao
import com.tuckpro.data.local.database.daos.SaleDao
import com.tuckpro.data.local.database.daos.ShiftDao
import com.tuckpro.data.local.database.daos.StockMovementDao
import com.tuckpro.data.local.database.daos.SupplierDao
import com.tuckpro.data.local.database.daos.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt Module for database dependency injection
 * Provides database and DAO instances to the application
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return AppDatabase.getInstance(context)
    }
    
    @Provides
    @Singleton
    fun provideUserDao(database: AppDatabase): UserDao {
        return database.userDao()
    }
    
    @Provides
    @Singleton
    fun provideCategoryDao(database: AppDatabase): CategoryDao {
        return database.categoryDao()
    }
    
    @Provides
    @Singleton
    fun provideProductDao(database: AppDatabase): ProductDao {
        return database.productDao()
    }
    
    @Provides
    @Singleton
    fun provideSupplierDao(database: AppDatabase): SupplierDao {
        return database.supplierDao()
    }
    
    @Provides
    @Singleton
    fun provideSaleDao(database: AppDatabase): SaleDao {
        return database.saleDao()
    }
    
    @Provides
    @Singleton
    fun providePurchaseDao(database: AppDatabase): PurchaseDao {
        return database.purchaseDao()
    }
    
    @Provides
    @Singleton
    fun provideStockMovementDao(database: AppDatabase): StockMovementDao {
        return database.stockMovementDao()
    }
    
    @Provides
    @Singleton
    fun provideExpenseDao(database: AppDatabase): ExpenseDao {
        return database.expenseDao()
    }
    
    @Provides
    @Singleton
    fun provideShiftDao(database: AppDatabase): ShiftDao {
        return database.shiftDao()
    }
    
    @Provides
    @Singleton
    fun provideBusinessSettingsDao(database: AppDatabase): BusinessSettingsDao {
        return database.businessSettingsDao()
    }
}
