package com.tuckpro.data.local.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * BusinessSettings Entity
 * Stores application-wide business configuration
 */
@Entity(tableName = "business_settings")
data class BusinessSettingsEntity(
    @PrimaryKey
    val id: Int = 1,  // Always use ID 1 for singleton pattern
    
    val businessName: String = "My Tuckshop",
    val businessPhone: String? = null,
    val businessEmail: String? = null,
    
    val currency: String = "USD",
    val taxRate: Double = 0.0,  // 0.0 to 1.0 (0% to 100%)
    
    // Receipt customization
    val receiptHeader: String? = null,
    val receiptFooter: String? = null,
    
    // Business hours
    val businessHoursStart: String? = null,  // HH:mm format
    val businessHoursEnd: String? = null,    // HH:mm format
    
    val lastUpdated: Long = System.currentTimeMillis()
)
