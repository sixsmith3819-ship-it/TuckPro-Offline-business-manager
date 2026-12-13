package com.tuckpro.data.local.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * User Entity
 * Represents application users (Owner and Employees)
 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val username: String,
    val pinHash: String,  // SHA-256 hashed PIN
    val role: String,     // OWNER or EMPLOYEE
    val fullName: String,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val lastLogin: Long? = null
) {
    companion object {
        const val ROLE_OWNER = "OWNER"
        const val ROLE_EMPLOYEE = "EMPLOYEE"
    }
}
