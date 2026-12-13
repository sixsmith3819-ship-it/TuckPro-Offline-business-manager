package com.tuckpro.ui.screens.financial

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tuckpro.domain.usecase.financial.FinancialSummary
import com.tuckpro.ui.viewmodels.financial.FinancialDashboardViewModel
import com.tuckpro.utils.CurrencyUtils

/**
 * Financial Dashboard Screen
 * Displays comprehensive financial metrics
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinancialDashboardScreen(
    viewModel: FinancialDashboardViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Financial Dashboard") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Period selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                PeriodButton("Today", state.selectedPeriod == "today") {
                    viewModel.loadTodayFinancials()
                }
                PeriodButton("Week", state.selectedPeriod == "week") {
                    viewModel.loadWeekFinancials()
                }
                PeriodButton("Month", state.selectedPeriod == "month") {
                    viewModel.loadMonthFinancials()
                }
                PeriodButton("Year", state.selectedPeriod == "year") {
                    viewModel.loadYearFinancials()
                }
            }
            
            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (state.error != null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "Error loading financial data",
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                state.error ?: "Unknown error",
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
            } else if (state.financialSummary != null) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        FinancialDashboardContent(state.financialSummary!!)
                    }
                }
            }
        }
    }
}

/**
 * Financial Dashboard Content
 */
@Composable
fun FinancialDashboardContent(summary: FinancialSummary) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Revenue Section
        SectionCard("Revenue", backgroundColor = MaterialTheme.colorScheme.primaryContainer) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricRow(
                    "Total Sales",
                    CurrencyUtils.formatCurrency(summary.totalSalesRevenue),
                    color = MaterialTheme.colorScheme.primary
                )
                MetricRow(
                    "Number of Sales",
                    summary.saleCount.toString(),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        
        // Cost Section
        SectionCard("Costs", backgroundColor = MaterialTheme.colorScheme.secondaryContainer) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricRow(
                    "Cost of Goods Sold (COGS)",
                    CurrencyUtils.formatCurrency(summary.costOfGoodsSold),
                    color = MaterialTheme.colorScheme.secondary
                )
                MetricRow(
                    "Total Purchases",
                    CurrencyUtils.formatCurrency(summary.totalPurchases),
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
        
        // Profit Section
        SectionCard("Gross Profit", backgroundColor = MaterialTheme.colorScheme.tertiaryContainer) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricRow(
                    "Gross Profit",
                    CurrencyUtils.formatCurrency(summary.grossProfit),
                    color = if (summary.grossProfit >= 0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                    largeText = true
                )
                val profitMargin = if (summary.totalSalesRevenue > 0) {
                    ((summary.grossProfit.toFloat() / summary.totalSalesRevenue) * 100).toInt()
                } else {
                    0
                }
                MetricRow(
                    "Profit Margin",
                    "$profitMargin%",
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }
        
        // Operating Expenses Section
        SectionCard("Operating Expenses", backgroundColor = MaterialTheme.colorScheme.errorContainer) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricRow(
                    "Total Expenses",
                    CurrencyUtils.formatCurrency(summary.totalOperatingExpenses),
                    color = MaterialTheme.colorScheme.error
                )
                MetricRow(
                    "Number of Expenses",
                    summary.expenseCount.toString(),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
        
        // Net Profit Section
        SectionCard("Net Profit", backgroundColor = MaterialTheme.colorScheme.outlineVariant) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricRow(
                    "Net Profit",
                    CurrencyUtils.formatCurrency(summary.netProfit),
                    color = if (summary.netProfit >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    largeText = true
                )
                Text(
                    "Gross Profit (${CurrencyUtils.formatCurrency(summary.grossProfit)}) - Operating Expenses (${CurrencyUtils.formatCurrency(summary.totalOperatingExpenses)})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
        
        // Key Notes
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Key Notes", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Text(
                    "• Revenue: Total from completed sales only\n" +
                    "• COGS: Cost price of items sold (not total purchase amount)\n" +
                    "• Gross Profit: Revenue - COGS\n" +
                    "• Net Profit: Gross Profit - Operating Expenses",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

/**
 * Section Card Component
 */
@Composable
fun SectionCard(
    title: String,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            content()
        }
    }
}

/**
 * Metric Row Component
 */
@Composable
fun MetricRow(
    label: String,
    value: String,
    color: Color = MaterialTheme.colorScheme.onSurface,
    largeText: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            style = if (largeText) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodySmall,
            color = color
        )
        Text(
            value,
            style = if (largeText) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

/**
 * Period Button Component
 */
@Composable
fun PeriodButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .height(36.dp)
            .weight(1f),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
        )
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}
