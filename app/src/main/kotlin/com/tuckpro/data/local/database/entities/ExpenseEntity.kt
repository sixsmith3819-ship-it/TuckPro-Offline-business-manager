package com.tuckpro.data.local.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Expense Entity
 * Records business expenses
 */
@Entity(
    tableName = "expenses",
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
        Index("createdAt"),
        Index("category")
    ]
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val category: String,
    
    // Amount in cents
    val amount: Long,
    
    val description: String,
    val userId: Long,
    val createdAt: Long = System.currentTimeMillis(),
    val notes: String? = null
) {
    companion object {
        // Common expense categories
        const val CATEGORY_RENT = "RENT"
        const val CATEGORY_UTILITIES = "UTILITIES"
        const val CATEGORY_MAINTENANCE = "MAINTENANCE"
        const val CATEGORY_STAFFING = "STAFFING"
        const val CATEGORY_TRANSPORTATION = "TRANSPORTATION"
        const val CATEGORY_MISCELLANEOUS = "MISCELLANEOUS"
        
        fun getCategories(): List<String> = listOf(
            CATEGORY_RENT,
            CATEGORY_UTILITIES,
            CATEGORY_MAINTENANCE,
            CATEGORY_STAFFING,
            CATEGORY_TRANSPORTATION,
            CATEGORY_MISCELLANEOUS
        )
    }
}
