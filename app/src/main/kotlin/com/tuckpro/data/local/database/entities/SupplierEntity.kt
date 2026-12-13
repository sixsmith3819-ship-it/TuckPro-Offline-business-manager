package com.tuckpro.data.local.database.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Supplier Entity
 * Represents suppliers for purchasing stock
 */
@Entity(
    tableName = "suppliers",
    indices = [
        Index("name")
    ]
)
data class SupplierEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val name: String,
    val phoneNumber: String? = null,
    val address: String? = null,
    val notes: String? = null,
    
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
