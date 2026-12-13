package com.tuckpro.utils

import com.tuckpro.data.local.database.entities.UserEntity

/**
 * Permission Utility Functions
 * Handles role-based access control
 */

/**
 * Check if user is owner
 */
fun isOwner(userRole: String?): Boolean {
    return userRole == UserEntity.ROLE_OWNER
}

/**
 * Check if user is employee
 */
fun isEmployee(userRole: String?): Boolean {
    return userRole == UserEntity.ROLE_EMPLOYEE
}

/**
 * Check if user can access financial reports
 * Only owner can access
 */
fun canAccessFinancialReports(userRole: String?): Boolean {
    return isOwner(userRole)
}

/**
 * Check if user can manage employees
 * Only owner can manage
 */
fun canManageEmployees(userRole: String?): Boolean {
    return isOwner(userRole)
}

/**
 * Check if user can manage products
 * Only owner can manage
 */
fun canManageProducts(userRole: String?): Boolean {
    return isOwner(userRole)
}

/**
 * Check if user can manage inventory
 * Only owner can adjust inventory
 */
fun canManageInventory(userRole: String?): Boolean {
    return isOwner(userRole)
}

/**
 * Check if user can record purchases
 * Only owner can record purchases
 */
fun canRecordPurchases(userRole: String?): Boolean {
    return isOwner(userRole)
}

/**
 * Check if user can record expenses
 * Only owner can record expenses
 */
fun canRecordExpenses(userRole: String?): Boolean {
    return isOwner(userRole)
}

/**
 * Check if user can access POS
 * Both owner and employee can use POS
 */
fun canAccessPOS(userRole: String?): Boolean {
    return userRole in listOf(UserEntity.ROLE_OWNER, UserEntity.ROLE_EMPLOYEE)
}

/**
 * Check if user can view own sales
 * Both can view own sales
 */
fun canViewOwnSales(userRole: String?): Boolean {
    return userRole in listOf(UserEntity.ROLE_OWNER, UserEntity.ROLE_EMPLOYEE)
}

/**
 * Check if user can view all sales
 * Only owner can view all sales
 */
fun canViewAllSales(userRole: String?): Boolean {
    return isOwner(userRole)
}

/**
 * Check if user can void transactions
 * Only owner can void transactions
 */
fun canVoidTransactions(userRole: String?): Boolean {
    return isOwner(userRole)
}

/**
 * Check if user can backup/restore data
 * Only owner can backup/restore
 */
fun canBackupRestore(userRole: String?): Boolean {
    return isOwner(userRole)
}

/**
 * Check if user can manage settings
 * Only owner can manage settings
 */
fun canManageSettings(userRole: String?): Boolean {
    return isOwner(userRole)
}

/**
 * Check if user can view cost prices
 * Only owner can view cost prices
 */
fun canViewCostPrices(userRole: String?): Boolean {
    return isOwner(userRole)
}

/**
 * Check if user can view employee performance
 * Only owner can view employee performance
 */
fun canViewEmployeePerformance(userRole: String?): Boolean {
    return isOwner(userRole)
}
