package com.tuckpro.ui.screens.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.tuckpro.ui.components.TuckProSummaryCard
import com.tuckpro.ui.theme.Success
import com.tuckpro.ui.theme.Warning

/**
 * Dashboard Screen
 * Displays key business metrics and overview
 */
@Composable
fun DashboardScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Text(
            text = "Dashboard",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Scrollable Content
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            // Key Metrics Row 1
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TuckProSummaryCard(
                        title = "Today's Sales",
                        value = "$1,250.50",
                        subtitle = "12 transactions",
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.ShoppingCart,
                                contentDescription = "Sales",
                                tint = Success,
                                modifier = Modifier.fillMaxSize()
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )

                    TuckProSummaryCard(
                        title = "Profit",
                        value = "$450.75",
                        subtitle = "35% margin",
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.TrendingUp,
                                contentDescription = "Profit",
                                tint = Success,
                                modifier = Modifier.fillMaxSize()
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Key Metrics Row 2
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TuckProSummaryCard(
                        title = "In Stock",
                        value = "156",
                        subtitle = "products",
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Inventory2,
                                contentDescription = "In Stock",
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.fillMaxSize()
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )

                    TuckProSummaryCard(
                        title = "Low Stock",
                        value = "8",
                        subtitle = "products",
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = "Low Stock",
                                tint = Warning,
                                modifier = Modifier.fillMaxSize()
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Recent Transactions Section
            item {
                Text(
                    text = "Recent Transactions",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                )
            }

            items(3) { index ->
                com.tuckpro.ui.components.TuckProListItemCard(
                    title = "Transaction #${1000 + index}",
                    subtitle = "${10 + index * 2} items",
                    value = "$${(100 + index * 50)}.00",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}\n