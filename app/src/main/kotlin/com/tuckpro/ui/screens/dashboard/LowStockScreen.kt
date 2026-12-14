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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tuckpro.data.local.database.entities.ProductEntity

/**
 * Low Stock Screen
 * Dedicated screen for managing low inventory
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LowStockScreen(
    lowStockProducts: List<ProductEntity>,
    outOfStockProducts: List<ProductEntity>,
    onBackClick: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inventory Alerts") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Out of Stock Section (Critical)
            if (outOfStockProducts.isNotEmpty()) {
                item {
                    Text(
                        "Out of Stock (${outOfStockProducts.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                
                items(outOfStockProducts) { product ->
                    CriticalStockAlert(product)
                }
            }
            
            // Low Stock Section (Warning)
            if (lowStockProducts.isNotEmpty()) {
                item {
                    Text(
                        "Low Stock (${lowStockProducts.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.warning
                    )
                }
                
                items(lowStockProducts) { product ->
                    LowStockAlert(product)
                }
            }
            
            // Empty state
            if (lowStockProducts.isEmpty() && outOfStockProducts.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.WarningAmber,
                                contentDescription = "Good stock",
                                modifier = Modifier.padding(bottom = 12.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text("All products well stocked", style = MaterialTheme.typography.headlineSmall)
                            Text("No inventory alerts", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Critical Stock Alert (Out of Stock)
 */
@Composable
fun CriticalStockAlert(product: ProductEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        product.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Text(
                        "OUT OF STOCK",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                
                Icon(
                    Icons.Default.WarningAmber,
                    contentDescription = "Critical",
                    tint = MaterialTheme.colorScheme.error
                )
            }
            
            // Stock Info
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Current: 0",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                Text(
                    "Minimum: ${product.minimumStock}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}

/**
 * Low Stock Alert
 */
@Composable
fun LowStockAlert(product: ProductEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.warningContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        product.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "LOW STOCK WARNING",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.warning
                    )
                }
                
                Icon(
                    Icons.Default.WarningAmber,
                    contentDescription = "Warning",
                    tint = MaterialTheme.colorScheme.warning
                )
            }
            
            // Stock Info
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Current: ${product.currentStock}",
                    style = MaterialTheme.typography.labelSmall
                )
                Text(
                    "Minimum: ${product.minimumStock}",
                    style = MaterialTheme.typography.labelSmall
                )
            }
            
            // Stock Status Bar
            StockStatusBar(product.currentStock, product.minimumStock)
        }
    }
}

/**
 * Stock Status Progress Bar
 */
@Composable
fun StockStatusBar(current: Int, minimum: Int) {
    val percentage = if (minimum > 0) (current.toFloat() / minimum) * 100 else 0f
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .background(
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)
            )
            .height(4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(percentage / 100f)
                .height(4.dp)
                .background(
                    color = when {
                        percentage <= 25 -> MaterialTheme.colorScheme.error
                        percentage <= 50 -> MaterialTheme.colorScheme.warning
                        else -> MaterialTheme.colorScheme.tertiary
                    },
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)
                )
        )
    }
}
