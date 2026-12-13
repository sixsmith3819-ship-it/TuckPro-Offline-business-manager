package com.tuckpro.domain.repository

import com.tuckpro.data.local.database.daos.ProductDao
import com.tuckpro.data.local.database.entities.ProductEntity
import kotlinx.coroutines.flow.Flow

/**
 * Product Repository Interface
 * Defines contract for product data operations
 */
interface IProductRepository {
    
    suspend fun createProduct(product: ProductEntity): Long
    
    suspend fun updateProduct(product: ProductEntity)
    
    suspend fun deleteProduct(product: ProductEntity)
    
    suspend fun getProductById(productId: Long): ProductEntity?
    
    fun getProductByIdFlow(productId: Long): Flow<ProductEntity?>
    
    suspend fun getAllActiveProducts(): List<ProductEntity>
    
    fun getAllActiveProductsFlow(): Flow<List<ProductEntity>>
    
    suspend fun getProductsByCategory(categoryId: Long): List<ProductEntity>
    
    fun getProductsByCategoryFlow(categoryId: Long): Flow<List<ProductEntity>>
    
    suspend fun searchProducts(query: String): List<ProductEntity>
    
    fun searchProductsFlow(query: String): Flow<List<ProductEntity>>
    
    suspend fun getLowStockProducts(): List<ProductEntity>
    
    fun getLowStockProductsFlow(): Flow<List<ProductEntity>>
    
    suspend fun updateStock(productId: Long, newStock: Int)
    
    suspend fun getActiveProductCount(): Int
    
    suspend fun getTotalInventoryValue(): Long?
    
    suspend fun getRecentlyUpdatedProducts(limit: Int = 10): List<ProductEntity>
}

/**
 * Product Repository Implementation
 */
class ProductRepository(
    private val productDao: ProductDao
) : IProductRepository {
    
    override suspend fun createProduct(product: ProductEntity): Long {
        return productDao.insertProduct(product)
    }
    
    override suspend fun updateProduct(product: ProductEntity) {
        productDao.updateProduct(product)
    }
    
    override suspend fun deleteProduct(product: ProductEntity) {
        productDao.deleteProduct(product)
    }
    
    override suspend fun getProductById(productId: Long): ProductEntity? {
        return productDao.getProductById(productId)
    }
    
    override fun getProductByIdFlow(productId: Long): Flow<ProductEntity?> {
        return productDao.getProductByIdFlow(productId)
    }
    
    override suspend fun getAllActiveProducts(): List<ProductEntity> {
        return productDao.getAllActiveProducts()
    }
    
    override fun getAllActiveProductsFlow(): Flow<List<ProductEntity>> {
        return productDao.getAllActiveProductsFlow()
    }
    
    override suspend fun getProductsByCategory(categoryId: Long): List<ProductEntity> {
        return productDao.getProductsByCategory(categoryId)
    }
    
    override fun getProductsByCategoryFlow(categoryId: Long): Flow<List<ProductEntity>> {
        return productDao.getProductsByCategoryFlow(categoryId)
    }
    
    override suspend fun searchProducts(query: String): List<ProductEntity> {
        return productDao.searchProducts(query)
    }
    
    override fun searchProductsFlow(query: String): Flow<List<ProductEntity>> {
        return productDao.searchProductsFlow(query)
    }
    
    override suspend fun getLowStockProducts(): List<ProductEntity> {
        return productDao.getLowStockProducts()
    }
    
    override fun getLowStockProductsFlow(): Flow<List<ProductEntity>> {
        return productDao.getLowStockProductsFlow()
    }
    
    override suspend fun updateStock(productId: Long, newStock: Int) {
        productDao.updateStock(productId, newStock)
    }
    
    override suspend fun getActiveProductCount(): Int {
        return productDao.getActiveProductCount()
    }
    
    override suspend fun getTotalInventoryValue(): Long? {
        return productDao.getTotalInventoryValue()
    }
    
    override suspend fun getRecentlyUpdatedProducts(limit: Int): List<ProductEntity> {
        return productDao.getRecentlyUpdatedProducts(limit)
    }
}
