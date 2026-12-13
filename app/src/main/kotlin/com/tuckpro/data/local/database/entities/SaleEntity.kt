package com.tuckpro.data.local.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Sale Entity
 * Represents a sales transaction
 */
@Entity(
    tableName = "sales",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("userId"),
        Index("createdAt")
    ]
)
data class SaleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val transactionNumber: String,  // Unique transaction reference
    val userId: Long,                // User who made the sale
    
    // Amount in cents to avoid floating point errors
    val totalAmount: Long,           // Total amount in cents
    
    val paymentMethod: String,       // CASH, ECOCASH, OTHER
    val createdAt: Long = System.currentTimeMillis(),
    val status: String = STATUS_COMPLETED,  // COMPLETED, REVERSED
    val notes: String? = null
) {
    companion object {
        const val STATUS_COMPLETED = "COMPLETED"
        const val STATUS_REVERSED = "REVERSED"
        
        const val PAYMENT_CASH = "CASH"
        const val PAYMENT_ECOCASH = "ECOCASH"
        const val PAYMENT_OTHER = "OTHER"
    }
}

/**
 * SaleItem Entity
 * Represents individual items in a sale
 */
@Entity(
    tableName = "sale_items",
    foreignKeys = [
        ForeignKey(
            entity = SaleEntity::class,
            parentColumns = ["id"],
            childColumns = ["saleId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index("saleId"),
        Index("productId")
    ]
)
data class SaleItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val saleId: Long,
    val productId: Long,
    
    val quantity: Int,
    
    // Prices in cents - captures price at time of transaction
    val unitPrice: Long,            // Price per unit in cents
    val subtotal: Long              // quantity * unitPrice
)
