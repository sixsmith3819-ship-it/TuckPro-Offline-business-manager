package com.tuckpro.ui.screens.dashboard

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tuckpro.domain.usecase.dashboard.OwnerDashboardData
import com.tuckpro.ui.viewmodels.dashboard.OwnerDashboardViewModel
import com.tuckpro.utils.CurrencyUtils

/**
 * Owner Dashboard Screen
 * Comprehensive business overview for owner
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerDashboardScreen(
    viewModel: OwnerDashboardViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Owner Dashboard") }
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
            OwnerDashboardContent(state.dashboard!!)
        }
    }
}

/**
 * Owner Dashboard Content
 */
@Composable
fun OwnerDashboardContent(dashboard: OwnerDashboardData) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Today's Sales Summary
        item {
            SummaryCard("Today's Sales", dashboard.todaysSalesRevenue, dashboard.todaysSalesCount, Icons.Default.ShoppingCart)
        }
        
        // Monthly Sales Summary
        item {
            SummaryCard("Monthly Sales", dashboard.monthlySalesRevenue, dashboard.monthlySalesCount, Icons.Default.TrendingUp)
        }
        
        // Financial Summary Section
        item {
            Text("Financial Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricCard("Gross Profit", CurrencyUtils.formatCurrency(dashboard.grossProfit), Modifier.weight(1f))
                MetricCard("Net Profit", CurrencyUtils.formatCurrency(dashboard.netProfit), Modifier.weight(1f))
            }
        }
        
        item {
            MetricCard("Total Expenses", CurrencyUtils.formatCurrency(dashboard.totalExpenses), Modifier.fillMaxWidth())
        }
        
        // Inventory Section
        item {
            Text("Inventory", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricCard("Total Products", dashboard.totalProducts.toString(), Modifier.weight(1f))
                MetricCard("Low Stock", dashboard.lowStockProducts.size.toString(), Modifier.weight(1f))
            }
        }
        
        // Alert Section
        if (dashboard.outOfStockProducts.isNotEmpty()) {
            item {
                AlertCard("Out of Stock Alert", "${dashboard.outOfStockProducts.size} products", MaterialTheme.colorScheme.error)
            }
        }
        
        if (dashboard.lowStockProducts.isNotEmpty()) {
            item {
                AlertCard("Low Stock Alert", "${dashboard.lowStockProducts.size} products", MaterialTheme.colorScheme.warning)
            }
        }
        
        // Recent Transactions
        if (dashboard.recentSales.isNotEmpty()) {
            item {
                Text("Recent Transactions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            
            items(dashboard.recentSales.take(5)) { sale ->
                TransactionCard(sale.totalAmount, sale.createdAt)
            }
        }
    }
}

/**
 * Summary Card Component
 */
@Composable
fun SummaryCard(
    title: String,
    amount: Long,
    count: Int,
    icon: ImageVector
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(title, style = MaterialTheme.typography.labelSmall)
                Text(
                    CurrencyUtils.formatCurrency(amount),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text("$count transactions", style = MaterialTheme.typography.labelSmall)
            }
            
            Icon(icon, contentDescription = title, modifier = Modifier.padding(start = 16.dp))
        }
    }
}

/**
 * Metric Card Component
 */
@Composable
fun MetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

/**
 * Alert Card Component
 */
@Composable
fun AlertCard(
    title: String,
    message: String,
    backgroundColor: androidx.compose.ui.graphics.Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = backgroundColor.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Warning, contentDescription = title, tint = backgroundColor)
            Column {
                Text(title, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Text(message, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

/**
 * Transaction Card Component
 */
@Composable
fun TransactionCard(amount: Long, timestamp: Long) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Transaction", style = MaterialTheme.typography.bodySmall)
            Text(
                CurrencyUtils.formatCurrency(amount),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun androidx.compose.ui.graphics.Color.copy(alpha: Float = this.alpha) =
    androidx.compose.ui.graphics.Color(red = this.red, green = this.green, blue = this.blue, alpha = alpha)
