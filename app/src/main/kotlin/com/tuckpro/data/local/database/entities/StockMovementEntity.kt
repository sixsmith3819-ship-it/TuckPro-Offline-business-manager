package com.tuckpro.data.local.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * StockMovement Entity
 * Maintains complete history of all stock changes
 */
@Entity(
    tableName = "stock_movements",
    foreignKeys = [
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("productId"),
        Index("userId"),
        Index("createdAt"),
        Index("movementType")
    ]
)
data class StockMovementEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val productId: Long,
    val movementType: String,       // Type of movement
    
    val quantity: Int,              // Quantity changed (positive or negative)
    val previousStock: Int,         // Stock level before movement
    val newStock: Int,              // Stock level after movement
    
    val userId: Long?,              // User who made the movement
    val createdAt: Long = System.currentTimeMillis(),
    
    val relatedTransactionId: String?,  // Reference to sale/purchase/adjustment ID
    val reason: String? = null      // Additional notes about the movement
) {
    companion object {
        // Movement Types
        const val TYPE_PURCHASE = "PURCHASE"
        const val TYPE_SALE = "SALE"
        const val TYPE_ADJUSTMENT_IN = "ADJUSTMENT_IN"
        const val TYPE_ADJUSTMENT_OUT = "ADJUSTMENT_OUT"
        const val TYPE_RETURN = "RETURN"
        const val TYPE_REVERSAL = "REVERSAL"
        
        // Movement type descriptions
        fun getTypeDescription(type: String): String = when (type) {
            TYPE_PURCHASE -> "Stock Purchase"
            TYPE_SALE -> "Sale"
            TYPE_ADJUSTMENT_IN -> "Stock Adjustment (In)"
            TYPE_ADJUSTMENT_OUT -> "Stock Adjustment (Out)"
            TYPE_RETURN -> "Product Return"
            TYPE_REVERSAL -> "Transaction Reversal"
            else -> "Unknown"
        }
    }
}
