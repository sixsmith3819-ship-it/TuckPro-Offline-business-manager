package com.tuckpro.ui.screens.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Report Filter State
 */
data class ReportFilterState(
    val startDate: Long? = null,
    val endDate: Long? = null,
    val selectedProducts: List<String> = emptyList(),
    val selectedCategories: List<String> = emptyList(),
    val selectedEmployees: List<String> = emptyList(),
    val selectedPaymentMethods: List<String> = emptyList()
)

/**
 * Report Filter Panel Component
 * Provides filtering UI for reports with date, product, category, employee, and payment method filters
 */
@Composable
fun ReportFilterPanel(
    filters: ReportFilterState,
    onFilterChange: (ReportFilterState) -> Unit,
    availableProducts: List<String> = emptyList(),
    availableCategories: List<String> = emptyList(),
    availableEmployees: List<String> = emptyList(),
    availablePaymentMethods: List<String> = listOf("Cash", "Card", "Mobile Money", "Bank Transfer"),
    modifier: Modifier = Modifier
) {
    val expandedState = remember { mutableStateOf(false) }
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Filter Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.FilterList,
                    contentDescription = "Filters",
                    modifier = Modifier.padding(0.dp)
                )
                Text(
                    "Filters",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            
            // Clear Filters Button
            if (hasActiveFilters(filters)) {
                Button(
                    onClick = {
                        onFilterChange(ReportFilterState())
                    },
                    colors = ButtonDefaults.textButtonColors(),
                    contentPadding = PaddingValues(4.dp)
                ) {
                    Icon(
                        Icons.Default.Clear,
                        contentDescription = "Clear filters",
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    Text("Clear", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        
        // Date Range Filter
        if (filters.startDate != null || filters.endDate != null) {
            DateRangeFilterDisplay(
                startDate = filters.startDate,
                endDate = filters.endDate,
                onRemove = {
                    onFilterChange(filters.copy(startDate = null, endDate = null))
                }
            )
        }
        
        // Active Filter Chips
        if (hasActiveFilters(filters)) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                // Product filters
                items(filters.selectedProducts.size) { index ->
                    FilterChip(
                        label = filters.selectedProducts[index],
                        onRemove = {
                            onFilterChange(
                                filters.copy(
                                    selectedProducts = filters.selectedProducts.toMutableList().apply {
                                        removeAt(index)
                                    }
                                )
                            )
                        }
                    )
                }
                
                // Category filters
                items(filters.selectedCategories.size) { index ->
                    FilterChip(
                        label = filters.selectedCategories[index],
                        onRemove = {
                            onFilterChange(
                                filters.copy(
                                    selectedCategories = filters.selectedCategories.toMutableList().apply {
                                        removeAt(index)
                                    }
                                )
                            )
                        }
                    )
                }
                
                // Employee filters
                items(filters.selectedEmployees.size) { index ->
                    FilterChip(
                        label = filters.selectedEmployees[index],
                        onRemove = {
                            onFilterChange(
                                filters.copy(
                                    selectedEmployees = filters.selectedEmployees.toMutableList().apply {
                                        removeAt(index)
                                    }
                                )
                            )
                        }
                    )
                }
                
                // Payment method filters
                items(filters.selectedPaymentMethods.size) { index ->
                    FilterChip(
                        label = filters.selectedPaymentMethods[index],
                        onRemove = {
                            onFilterChange(
                                filters.copy(
                                    selectedPaymentMethods = filters.selectedPaymentMethods.toMutableList().apply {
                                        removeAt(index)
                                    }
                                )
                            )
                        }
                    )
                }
            }
        }
    }
}

/**
 * Filter Chip Component
 */
@Composable
fun FilterChip(
    label: String,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.padding(0.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = onRemove,
                colors = ButtonDefaults.textButtonColors(),
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.padding(0.dp)
            ) {
                Icon(
                    Icons.Default.Clear,
                    contentDescription = "Remove filter",
                    modifier = Modifier.padding(0.dp)
                )
            }
        }
    }
}

/**
 * Date Range Filter Display
 */
@Composable
fun DateRangeFilterDisplay(
    startDate: Long?,
    endDate: Long?,
    onRemove: () -> Unit
) {
    val dateFormat = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.1f)
        )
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
                    "Date Range",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
                
                if (startDate != null && endDate != null) {
                    Text(
                        "${dateFormat.format(startDate)} - ${dateFormat.format(endDate)}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
            
            Button(
                onClick = onRemove,
                colors = ButtonDefaults.textButtonColors(),
                contentPadding = PaddingValues(4.dp)
            ) {
                Icon(
                    Icons.Default.Clear,
                    contentDescription = "Clear date range"
                )
            }
        }
    }
}

/**
 * Check if any filters are active
 */
private fun hasActiveFilters(filters: ReportFilterState): Boolean {
    return filters.startDate != null ||
            filters.endDate != null ||
            filters.selectedProducts.isNotEmpty() ||
            filters.selectedCategories.isNotEmpty() ||
            filters.selectedEmployees.isNotEmpty() ||
            filters.selectedPaymentMethods.isNotEmpty()
}
