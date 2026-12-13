package com.tuckpro.ui.navigation

/**
 * Navigation route definitions for the application
 * All routes are defined as sealed classes for type safety
 */
sealed class Routes(val route: String) {

    // Authentication Routes
    object Splash : Routes("splash")
    object Login : Routes("login")

    // Main Navigation Routes
    object Dashboard : Routes("dashboard")
    object POS : Routes("pos")
    object Inventory : Routes("inventory")
    object Purchases : Routes("purchases")
    object Reports : Routes("reports")
    object Settings : Routes("settings")

    // Supplementary Routes
    object ProductDetails : Routes("product_details/{productId}") {
        fun createRoute(productId: Long) = "product_details/$productId"
    }

    object SalesHistory : Routes("sales_history")
    object EmployeeManagement : Routes("employee_management")
}

/**
 * Graph destinations for navigation
 */
object AuthGraph {
    const val route = "auth_graph"
}

object MainGraph {
    const val route = "main_graph"
}
