package com.tuckpro.data.local.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Category Entity
 * Represents product categories
 */
@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val name: String,
    val description: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
