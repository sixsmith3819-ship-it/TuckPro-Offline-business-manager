package com.tuckpro.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.tuckpro.ui.screens.auth.LoginScreen
import com.tuckpro.ui.screens.dashboard.DashboardScreen
import com.tuckpro.ui.screens.inventory.InventoryScreen
import com.tuckpro.ui.screens.pos.PosScreen
import com.tuckpro.ui.screens.purchases.PurchasesScreen
import com.tuckpro.ui.screens.reports.ReportsScreen
import com.tuckpro.ui.screens.settings.SettingsScreen
import com.tuckpro.ui.screens.splash.SplashScreen

/**
 * Main navigation graph for TuckPro application
 * Handles both authentication and main app navigation
 */
@Composable
fun NavigationGraph(
    navController: NavHostController = rememberNavController(),
    isTablet: Boolean = false
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Determine which routes should show bottom navigation
    val showBottomNav = currentRoute in listOf(
        Routes.Dashboard.route,
        Routes.POS.route,
        Routes.Inventory.route,
        Routes.Purchases.route,
        Routes.Reports.route,
        Routes.Settings.route
    )

    if (isTablet) {
        // Tablet layout with side navigation rail
        TabletNavigationLayout(
            navController = navController,
            currentRoute = currentRoute,
            showNavigation = showBottomNav
        )
    } else {
        // Mobile layout with bottom navigation
        MobileNavigationLayout(
            navController = navController,
            currentRoute = currentRoute,
            showNavigation = showBottomNav
        )
    }

    // Navigation host
    NavHost(
        navController = navController,
        startDestination = Routes.Splash.route,
        modifier = Modifier
    ) {
        // Auth Graph
        composable(Routes.Splash.route) {
            SplashScreen(onNavigateToLogin = {
                navController.navigate(Routes.Login.route) {
                    popUpTo(Routes.Splash.route) { inclusive = true }
                }
            })
        }

        composable(Routes.Login.route) {
            LoginScreen(onNavigateToHome = {
                navController.navigate(Routes.Dashboard.route) {
                    popUpTo(Routes.Login.route) { inclusive = true }
                }
            })
        }

        // Main App Graph
        composable(Routes.Dashboard.route) {
            DashboardScreen()
        }

        composable(Routes.POS.route) {
            PosScreen()
        }

        composable(Routes.Inventory.route) {
            InventoryScreen()
        }

        composable(Routes.Purchases.route) {
            PurchasesScreen()
        }

        composable(Routes.Reports.route) {
            ReportsScreen()
        }

        composable(Routes.Settings.route) {
            SettingsScreen()
        }
    }
}

/**
 * Mobile layout with bottom navigation bar
 */
@Composable
private fun MobileNavigationLayout(
    navController: NavHostController,
    currentRoute: String?,
    showNavigation: Boolean
) {
    if (showNavigation) {
        Scaffold(
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    val navItems = listOf(
                        NavItem(Routes.Dashboard.route, "Dashboard", Icons.Filled.Home),
                        NavItem(Routes.POS.route, "POS", Icons.Filled.ShoppingCart),
                        NavItem(Routes.Inventory.route, "Inventory", Icons.Filled.Inventory2),
                        NavItem(Routes.Purchases.route, "Purchases", Icons.Filled.Receipt),
                        NavItem(Routes.Settings.route, "Settings", Icons.Filled.Settings)
                    )

                    navItems.forEach { item ->
                        val selected = currentRoute?.contains(item.route) ?: false
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding))\n        }
    }
}

/**
 * Tablet layout with side navigation rail
 */
@Composable
private fun TabletNavigationLayout(
    navController: NavHostController,
    currentRoute: String?,
    showNavigation: Boolean
) {
    if (showNavigation) {
        Box {
            NavigationRail(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
            ) {
                val navItems = listOf(
                    NavItem(Routes.Dashboard.route, "Dashboard", Icons.Filled.Home),
                    NavItem(Routes.POS.route, "POS", Icons.Filled.ShoppingCart),
                    NavItem(Routes.Inventory.route, "Inventory", Icons.Filled.Inventory2),
                    NavItem(Routes.Purchases.route, "Purchases", Icons.Filled.Receipt),
                    NavItem(Routes.Settings.route, "Settings", Icons.Filled.Settings)
                )

                navItems.forEach { item ->
                    val selected = currentRoute?.contains(item.route) ?: false
                    NavigationRailItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}

/**
 * Navigation item data class
 */
data class NavItem(
    val route: String,
    val label: String,
    val icon: androidx.compose.material.icons.outlined.Home = Icons.Filled.Dashboard
)
