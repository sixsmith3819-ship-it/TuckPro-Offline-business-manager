package com.tuckpro.ui.screens.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tuckpro.domain.usecase.dashboard.EmployeeDashboardData
import com.tuckpro.ui.viewmodels.dashboard.EmployeeDashboardViewModel
import com.tuckpro.utils.CurrencyUtils

/**
 * Employee Dashboard Screen
 * Restricted view - no profit/cost information
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeeDashboardScreen(
    viewModel: EmployeeDashboardViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard") }
            )
        }
    ) { paddingValues ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (state.error != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        state.error ?: "Unknown error",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else if (state.dashboard != null) {
            EmployeeDashboardContent(state.dashboard!!)
        }
    }
}

/**
 * Employee Dashboard Content
 * Limited view - sales and stock only
 */
@Composable
fun EmployeeDashboardContent(dashboard: EmployeeDashboardData) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Today's Sales Summary (visible to employee)
        item {
            SummaryCard("Today's Sales", dashboard.todaysSalesRevenue, dashboard.todaysSalesCount, Icons.Default.ShoppingCart)
        }
        
        // Available Products Section
        item {
            Text("Available Products", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        
        item {
            MetricCard("In Stock", dashboard.availableProducts.size.toString(), Modifier.fillMaxWidth())
        }
        
        // Low Stock Alerts (operational alert, not financial)
        if (dashboard.lowStockProducts.isNotEmpty()) {
            item {
                AlertCard("Low Stock Products", "${dashboard.lowStockProducts.size} items need attention", MaterialTheme.colorScheme.warning)
            }
            
            items(dashboard.lowStockProducts.take(5)) { product ->
                ProductStockCard(product.name, product.currentStock, product.minimumStock)
            }
        }
        
        // Recent Sales (transaction count, not sensitive details)
        if (dashboard.recentSales.isNotEmpty()) {
            item {
                Text("Today's Transactions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            
            item {
                MetricCard("Total Transactions", dashboard.todaysSalesCount.toString(), Modifier.fillMaxWidth())
            }
        }
    }
}

/**
 * Product Stock Card
 */
@Composable
fun ProductStockCard(
    productName: String,
    currentStock: Int,
    minimumStock: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(productName, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Text(
                    "Current: $currentStock / Min: $minimumStock",
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}
