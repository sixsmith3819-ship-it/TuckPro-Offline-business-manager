package com.tuckpro.utils

/**
 * Currency Utility Functions
 * Handles conversion between cents and dollars to avoid floating point errors
 */

/**
 * Convert dollars to cents
 * @param dollars The amount in dollars
 * @return The amount in cents (Long)
 */
fun dollarsToCents(dollars: Double): Long {
    return (dollars * 100).toLong()
}

/**
 * Convert cents to dollars
 * @param cents The amount in cents
 * @return The amount in dollars (Double)
 */
fun centsToDollars(cents: Long): Double {
    return cents / 100.0
}

/**
 * Format cents as currency string
 * @param cents The amount in cents
 * @param currencySymbol The currency symbol (default: $)
 * @return Formatted currency string
 */
fun formatCurrency(cents: Long, currencySymbol: String = "$"): String {
    val dollars = centsToDollars(cents)
    return String.format("%s%.2f", currencySymbol, dollars)
}

/**
 * Parse currency string to cents
 * @param currencyString The currency string (e.g., "$123.45" or "123.45")
 * @return The amount in cents (Long)
 */
fun parseCurrency(currencyString: String): Long {
    val cleaned = currencyString.replace(Regex("[^\\d.]"), "")
    return try {
        val value = cleaned.toDoubleOrNull() ?: 0.0
        dollarsToCents(value)
    } catch (e: Exception) {
        0L
    }
}

/**
 * Calculate percentage of a value
 * @param baseValue The base value in cents
 * @param percentage The percentage (0.0 to 100.0)
 * @return The calculated value in cents (Long)
 */
fun calculatePercentage(baseValue: Long, percentage: Double): Long {
    return (baseValue * (percentage / 100.0)).toLong()
}

/**
 * Calculate profit from cost and selling price
 * @param sellingPrice The selling price in cents
 * @param costPrice The cost price in cents
 * @return The profit in cents (Long)
 */
fun calculateProfit(sellingPrice: Long, costPrice: Long): Long {
    return sellingPrice - costPrice
}

/**
 * Calculate profit margin percentage
 * @param sellingPrice The selling price in cents
 * @param costPrice The cost price in cents
 * @return The profit margin as percentage (0.0 to 100.0)
 */
fun calculateProfitMargin(sellingPrice: Long, costPrice: Long): Double {
    if (costPrice == 0L) return 0.0
    return ((sellingPrice - costPrice).toDouble() / costPrice.toDouble()) * 100.0
}

/**
 * Calculate markup from cost and desired margin
 * @param costPrice The cost price in cents
 * @param marginPercentage The desired margin as percentage
 * @return The selling price in cents (Long)
 */
fun calculateMarkup(costPrice: Long, marginPercentage: Double): Long {
    return (costPrice * (1.0 + (marginPercentage / 100.0))).toLong()
}
