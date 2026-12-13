package com.tuckpro.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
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
import com.tuckpro.data.local.database.entities.BusinessSettingsEntity
import com.tuckpro.data.local.database.entities.CategoryEntity
import com.tuckpro.data.local.database.entities.ExpenseEntity
import com.tuckpro.data.local.database.entities.ProductEntity
import com.tuckpro.data.local.database.entities.PurchaseEntity
import com.tuckpro.data.local.database.entities.PurchaseItemEntity
import com.tuckpro.data.local.database.entities.SaleEntity
import com.tuckpro.data.local.database.entities.SaleItemEntity
import com.tuckpro.data.local.database.entities.ShiftEntity
import com.tuckpro.data.local.database.entities.StockMovementEntity
import com.tuckpro.data.local.database.entities.SupplierEntity
import com.tuckpro.data.local.database.entities.UserEntity

/**
 * TuckPro Main Database
 * Implements the complete local database with all entities
 */
@Database(
    entities = [
        UserEntity::class,
        CategoryEntity::class,
        ProductEntity::class,
        SupplierEntity::class,
        SaleEntity::class,
        SaleItemEntity::class,
        PurchaseEntity::class,
        PurchaseItemEntity::class,
        StockMovementEntity::class,
        ExpenseEntity::class,
        ShiftEntity::class,
        BusinessSettingsEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    
    // DAOs
    abstract fun userDao(): UserDao
    abstract fun categoryDao(): CategoryDao
    abstract fun productDao(): ProductDao
    abstract fun supplierDao(): SupplierDao
    abstract fun saleDao(): SaleDao
    abstract fun purchaseDao(): PurchaseDao
    abstract fun stockMovementDao(): StockMovementDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun shiftDao(): ShiftDao
    abstract fun businessSettingsDao(): BusinessSettingsDao
    
    companion object {
        private const val DATABASE_NAME = "tuckpro.db"
        
        @Volatile
        private var instance: AppDatabase? = null
        
        /**
         * Get the database instance (singleton pattern)
         */
        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: createDatabase(context).also { instance = it }
            }
        }
        
        /**
         * Create database with Room
         */
        private fun createDatabase(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                DATABASE_NAME
            )
                .fallbackToDestructiveMigration()  // For development
                .build()
        }
    }
}
