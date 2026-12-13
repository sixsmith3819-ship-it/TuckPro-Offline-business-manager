package com.tuckpro.data.local.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Purchase Entity
 * Represents a stock purchase order
 */
@Entity(
    tableName = "purchases",
    foreignKeys = [
        ForeignKey(
            entity = SupplierEntity::class,
            parentColumns = ["id"],
            childColumns = ["supplierId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("supplierId"),
        Index("userId"),
        Index("createdAt")
    ]
)
data class PurchaseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val supplierId: Long,
    val userId: Long,                // User who recorded the purchase
    
    // Total in cents
    val totalAmount: Long,           // Total purchase cost in cents
    
    val createdAt: Long = System.currentTimeMillis(),
    val notes: String? = null
)

/**
 * PurchaseItem Entity
 * Represents individual items in a purchase order
 */
@Entity(
    tableName = "purchase_items",
    foreignKeys = [
        ForeignKey(
            entity = PurchaseEntity::class,
            parentColumns = ["id"],
            childColumns = ["purchaseId"],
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
        Index("purchaseId"),
        Index("productId")
    ]
)
data class PurchaseItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val purchaseId: Long,
    val productId: Long,
    
    val quantity: Int,
    
    // Unit cost in cents
    val unitCost: Long,              // Cost per unit in cents
    val subtotal: Long               // quantity * unitCost
)
