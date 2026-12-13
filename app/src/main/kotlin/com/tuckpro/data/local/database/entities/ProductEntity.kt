package com.tuckpro.data.local.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Product Entity
 * Represents inventory products
 */
@Entity(
    tableName = "products",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("categoryId"),
        Index("name")
    ]
)
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val name: String,
    val description: String? = null,
    val categoryId: Long?,
    
    // Pricing - stored in cents to avoid floating point errors
    val sellingPrice: Long,      // Price in cents (e.g., 1500 = $15.00)
    val costPrice: Long,         // Cost price in cents
    
    // Stock Management
    val currentStock: Int = 0,
    val minimumStock: Int = 10,
    val unitOfMeasurement: String = "UNIT",  // UNIT, KG, LITER, etc.
    
    // Status and Timestamps
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Unit of measurement constants
 */
object UnitOfMeasurement {
    const val UNIT = "UNIT"
    const val KILOGRAM = "KG"
    const val GRAM = "G"
    const val LITER = "L"
    const val MILLILITER = "ML"
    const val BOX = "BOX"
    const val CRATE = "CRATE"
    const val PACK = "PACK"
}
