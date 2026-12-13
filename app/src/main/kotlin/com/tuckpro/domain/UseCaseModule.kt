package com.tuckpro.domain

import android.content.Context
import com.tuckpro.data.local.database.daos.PurchaseDao
import com.tuckpro.data.local.database.daos.SaleDao
import com.tuckpro.data.local.database.daos.StockMovementDao
import com.tuckpro.data.local.datastore.SessionManager
import com.tuckpro.domain.repository.ICategoryRepository
import com.tuckpro.domain.repository.IProductRepository
import com.tuckpro.domain.repository.ISupplierRepository
import com.tuckpro.domain.repository.IUserRepository
import com.tuckpro.domain.usecase.auth.ChangePinUseCase
import com.tuckpro.domain.usecase.auth.CreateEmployeeUseCase
import com.tuckpro.domain.usecase.auth.CreateOwnerUseCase
import com.tuckpro.domain.usecase.auth.LoginUseCase
import com.tuckpro.domain.usecase.auth.LogoutUseCase
import com.tuckpro.domain.usecase.inventory.GetProductsUseCase
import com.tuckpro.domain.usecase.inventory.GetProductStockHistoryUseCase
import com.tuckpro.domain.usecase.product.AdjustStockUseCase
import com.tuckpro.domain.usecase.product.CreateProductUseCase
import com.tuckpro.domain.usecase.product.DeactivateProductUseCase
import com.tuckpro.domain.usecase.product.UpdateProductUseCase
import com.tuckpro.domain.usecase.purchase.CompletePurchaseUseCase
import com.tuckpro.domain.usecase.purchase.GetPurchaseHistoryUseCase
import com.tuckpro.domain.usecase.purchase.ReversePurchaseUseCase
import com.tuckpro.domain.usecase.sales.CompleteSaleUseCase
import com.tuckpro.domain.usecase.sales.ReverseSaleUseCase
import com.tuckpro.domain.usecase.sales.ValidateCartUseCase
import com.tuckpro.domain.usecase.sales.GetSalesHistoryUseCase
import com.tuckpro.domain.usecase.supplier.CreateSupplierUseCase
import com.tuckpro.domain.usecase.supplier.DeactivateSupplierUseCase
import com.tuckpro.domain.usecase.supplier.UpdateSupplierUseCase
import com.tuckpro.domain.usecase.expenses.CreateExpenseUseCase
import com.tuckpro.domain.usecase.expenses.UpdateExpenseUseCase
import com.tuckpro.domain.usecase.expenses.GetExpensesUseCase
import com.tuckpro.domain.usecase.expenses.DeleteExpenseUseCase
import com.tuckpro.domain.usecase.financial.CalculateFinancialsUseCase
import com.tuckpro.domain.repository.IExpenseRepository
import com.tuckpro.domain.repository.ISalesRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt Module for Use Cases
 * Provides use case instances
 */
@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {
    
    @Provides
    @Singleton
    fun provideSessionManager(
        @ApplicationContext context: Context
    ): SessionManager {
        return SessionManager(context)
    }
    
    @Provides
    @Singleton
    fun provideLoginUseCase(
        userRepository: IUserRepository,
        sessionManager: SessionManager
    ): LoginUseCase {
        return LoginUseCase(userRepository, sessionManager)
    }
    
    @Provides
    @Singleton
    fun provideCreateOwnerUseCase(
        userRepository: IUserRepository
    ): CreateOwnerUseCase {
        return CreateOwnerUseCase(userRepository)
    }
    
    @Provides
    @Singleton
    fun provideCreateEmployeeUseCase(
        userRepository: IUserRepository
    ): CreateEmployeeUseCase {
        return CreateEmployeeUseCase(userRepository)
    }
    
    @Provides
    @Singleton
    fun provideLogoutUseCase(
        sessionManager: SessionManager
    ): LogoutUseCase {
        return LogoutUseCase(sessionManager)
    }
    
    @Provides
    @Singleton
    fun provideChangePinUseCase(
        userRepository: IUserRepository
    ): ChangePinUseCase {
        return ChangePinUseCase(userRepository)
    }
    
    // Product Management Use Cases
    
    @Provides
    @Singleton
    fun provideCreateProductUseCase(
        productRepository: IProductRepository
    ): CreateProductUseCase {
        return CreateProductUseCase(productRepository)
    }
    
    @Provides
    @Singleton
    fun provideUpdateProductUseCase(
        productRepository: IProductRepository
    ): UpdateProductUseCase {
        return UpdateProductUseCase(productRepository)
    }
    
    @Provides
    @Singleton
    fun provideDeactivateProductUseCase(
        productRepository: IProductRepository
    ): DeactivateProductUseCase {
        return DeactivateProductUseCase(productRepository)
    }
    
    @Provides
    @Singleton
    fun provideAdjustStockUseCase(
        productRepository: IProductRepository,
        stockMovementDao: StockMovementDao
    ): AdjustStockUseCase {
        return AdjustStockUseCase(productRepository, stockMovementDao)
    }
    
    @Provides
    @Singleton
    fun provideGetProductsUseCase(
        productRepository: IProductRepository
    ): GetProductsUseCase {
        return GetProductsUseCase(productRepository)
    }
    
    @Provides
    @Singleton
    fun provideGetProductStockHistoryUseCase(
        stockMovementDao: StockMovementDao
    ): GetProductStockHistoryUseCase {
        return GetProductStockHistoryUseCase(stockMovementDao)
    }
    
    // Sales Use Cases
    
    @Provides
    @Singleton
    fun provideValidateCartUseCase(
        productRepository: IProductRepository
    ): ValidateCartUseCase {
        return ValidateCartUseCase(productRepository)
    }
    
    @Provides
    @Singleton
    fun provideCompleteSaleUseCase(
        productRepository: IProductRepository,
        saleDao: SaleDao,
        stockMovementDao: StockMovementDao
    ): CompleteSaleUseCase {
        return CompleteSaleUseCase(productRepository, saleDao, stockMovementDao)
    }
    
    @Provides
    @Singleton
    fun provideReverseSaleUseCase(
        productRepository: IProductRepository,
        saleDao: SaleDao,
        stockMovementDao: StockMovementDao
    ): ReverseSaleUseCase {
        return ReverseSaleUseCase(productRepository, saleDao, stockMovementDao)
    }
    
    @Provides
    @Singleton
    fun provideGetSalesHistoryUseCase(
        saleDao: SaleDao
    ): GetSalesHistoryUseCase {
        return GetSalesHistoryUseCase(saleDao)
    }
    
    // Supplier Use Cases
    
    @Provides
    @Singleton
    fun provideCreateSupplierUseCase(
        supplierRepository: ISupplierRepository
    ): CreateSupplierUseCase {
        return CreateSupplierUseCase(supplierRepository)
    }
    
    @Provides
    @Singleton
    fun provideUpdateSupplierUseCase(
        supplierRepository: ISupplierRepository
    ): UpdateSupplierUseCase {
        return UpdateSupplierUseCase(supplierRepository)
    }
    
    @Provides
    @Singleton
    fun provideDeactivateSupplierUseCase(
        supplierRepository: ISupplierRepository
    ): DeactivateSupplierUseCase {
        return DeactivateSupplierUseCase(supplierRepository)
    }
    
    // Purchase Use Cases
    
    @Provides
    @Singleton
    fun provideCompletePurchaseUseCase(
        productRepository: IProductRepository,
        purchaseDao: PurchaseDao,
        stockMovementDao: StockMovementDao
    ): CompletePurchaseUseCase {
        return CompletePurchaseUseCase(productRepository, purchaseDao, stockMovementDao)
    }
    
    @Provides
    @Singleton
    fun provideReversePurchaseUseCase(
        productRepository: IProductRepository,
        purchaseDao: PurchaseDao,
        stockMovementDao: StockMovementDao
    ): ReversePurchaseUseCase {
        return ReversePurchaseUseCase(productRepository, purchaseDao, stockMovementDao)
    }
    
    @Provides
    @Singleton
    fun provideGetPurchaseHistoryUseCase(
        purchaseDao: PurchaseDao
    ): GetPurchaseHistoryUseCase {
        return GetPurchaseHistoryUseCase(purchaseDao)
    }
    
    // Expense Management Use Cases
    
    @Provides
    @Singleton
    fun provideCreateExpenseUseCase(
        expenseRepository: IExpenseRepository
    ): CreateExpenseUseCase {
        return CreateExpenseUseCase(expenseRepository)
    }
    
    @Provides
    @Singleton
    fun provideUpdateExpenseUseCase(
        expenseRepository: IExpenseRepository
    ): UpdateExpenseUseCase {
        return UpdateExpenseUseCase(expenseRepository)
    }
    
    @Provides
    @Singleton
    fun provideGetExpensesUseCase(
        expenseRepository: IExpenseRepository
    ): GetExpensesUseCase {
        return GetExpensesUseCase(expenseRepository)
    }
    
    @Provides
    @Singleton
    fun provideDeleteExpenseUseCase(
        expenseRepository: IExpenseRepository
    ): DeleteExpenseUseCase {
        return DeleteExpenseUseCase(expenseRepository)
    }
    
    // Financial Calculations Use Case
    
    @Provides
    @Singleton
    fun provideCalculateFinancialsUseCase(
        saleDao: SaleDao,
        purchaseDao: PurchaseDao,
        expenseRepository: IExpenseRepository,
        productRepository: IProductRepository
    ): CalculateFinancialsUseCase {
        return CalculateFinancialsUseCase(saleDao, purchaseDao, expenseRepository, productRepository)
    }
}
