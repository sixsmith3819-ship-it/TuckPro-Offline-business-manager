package com.tuckpro.ui.screens.reports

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
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.tuckpro.data.local.database.entities.ProductEntity
import com.tuckpro.domain.usecase.reports.InventoryReportData
import com.tuckpro.ui.viewmodels.reports.ReportsViewModel
import com.tuckpro.utils.CurrencyUtils
import com.tuckpro.utils.StockStatusUtils

/**
 * Inventory Report Screen
 * Displays detailed inventory report with stock levels and product status
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryReportScreen(
    viewModel: ReportsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inventory Report") }
            )
        }
    ) { paddingValues ->
        if (state.isLoadingInventoryReport) {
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
        } else if (state.inventoryReport != null) {
            InventoryReportContent(
                report = state.inventoryReport!!,
                onExportPdf = { /* Handle PDF export */ },
                onExportCsv = { /* Handle CSV export */ },
                modifier = Modifier.padding(paddingValues)
            )
        }
    }
}

/**
 * Inventory Report Content
 */
@Composable
fun InventoryReportContent(
    report: InventoryReportData,
    onExportPdf: () -> Unit,
    onExportCsv: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Report Header
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Inventory Report",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        
        // Key Metrics
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricCard(
                    label = "Total Products",
                    value = report.totalProducts.toString(),
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    label = "Total Value",
                    value = CurrencyUtils.formatCurrency(report.totalValue),
                    modifier = Modifier.weight(1f)
                )
            }
        }
        
        // Stock Status Summary
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricCard(
                    label = "In Stock",
                    value = report.inStockProducts.size.toString(),
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    label = "Low Stock",
                    value = report.lowStockProducts.size.toString(),
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    label = "Out of Stock",
                    value = report.outOfStockProducts.size.toString(),
                    modifier = Modifier.weight(1f)
                )
            }
        }
        
        // Out of Stock Alert
        if (report.outOfStockProducts.isNotEmpty()) {
            item {
                Text(
                    "Out of Stock Products (${report.outOfStockProducts.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
            }
            
            items(report.outOfStockProducts.take(10)) { product ->
                ProductStockCard(
                    product = product,
                    statusColor = MaterialTheme.colorScheme.error,
                    statusLabel = "Out of Stock"
                )
            }
        }
        
        // Low Stock Alert
        if (report.lowStockProducts.isNotEmpty()) {
            item {
                Text(
                    "Low Stock Products (${report.lowStockProducts.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.warning
                )
            }
            
            items(report.lowStockProducts.take(10)) { product ->
                ProductStockCard(
                    product = product,
                    statusColor = MaterialTheme.colorScheme.warning,
                    statusLabel = "Low Stock"
                )
            }
        }
        
        // In Stock Products
        if (report.inStockProducts.isNotEmpty()) {
            item {
                Text(
                    "In Stock Products (${report.inStockProducts.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            items(report.inStockProducts.take(10)) { product ->
                ProductStockCard(
                    product = product,
                    statusColor = MaterialTheme.colorScheme.primary,
                    statusLabel = "In Stock"
                )
            }
        }
        
        // Export Buttons
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onExportPdf,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        Icons.Default.Download,
                        contentDescription = "Export PDF",
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text("Export as PDF")
                }
                
                Button(
                    onClick = onExportCsv,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Icon(
                        Icons.Default.FileDownload,
                        contentDescription = "Export CSV",
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text("Export as CSV")
                }
            }
        }
    }
}

/**
 * Product Stock Card Component
 */
@Composable
fun ProductStockCard(
    product: ProductEntity,
    statusColor: androidx.compose.ui.graphics.Color,
    statusLabel: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.material3.CardDefaults.outlinedCardBorder()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    product.name,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Current: ${product.currentStock}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        "Min: ${product.minimumStock}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                
                Text(
                    "Value: ${CurrencyUtils.formatCurrency(product.currentStock.toLong() * product.costPrice)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            
            Card(
                modifier = Modifier.padding(start = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = statusColor.copy(alpha = 0.1f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = statusLabel,
                        tint = statusColor,
                        modifier = Modifier.padding(0.dp)
                    )
                    Text(
                        statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }
            }
        }
    }
}
