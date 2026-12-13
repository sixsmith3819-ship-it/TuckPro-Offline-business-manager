package com.tuckpro.data.local.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Shift Entity
 * Records employee work shifts
 */
@Entity(
    tableName = "shifts",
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
        Index("startTime"),
        Index("status")
    ]
)
data class ShiftEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val userId: Long,
    
    val startTime: Long,
    val endTime: Long? = null,
    
    // Amounts in cents
    val openingBalance: Long = 0,   // Starting cash balance in cents
    val closingBalance: Long? = null, // Ending cash balance in cents
    val totalSales: Long = 0,       // Total sales during shift in cents
    
    val status: String = STATUS_OPEN  // OPEN or CLOSED
) {
    companion object {
        const val STATUS_OPEN = "OPEN"
        const val STATUS_CLOSED = "CLOSED"
    }
}
