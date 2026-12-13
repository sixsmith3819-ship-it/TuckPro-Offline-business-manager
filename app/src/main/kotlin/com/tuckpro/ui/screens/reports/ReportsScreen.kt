package com.tuckpro.ui.screens.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tuckpro.ui.components.TuckProButton
import com.tuckpro.ui.components.TuckProListItemCard

/**
 * Reports Screen
 * Generates and displays business reports
 */
@Composable
fun ReportsScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Text(
            text = "Reports",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            item {
                Text(
                    text = "Sales Reports",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            item {
                TuckProButton(
                    text = "Daily Sales Report",
                    onClick = { },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                TuckProButton(
                    text = "Weekly Sales Report",
                    onClick = { },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                TuckProButton(
                    text = "Monthly Sales Report",
                    onClick = { },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Text(
                    text = "Financial Reports",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }

            item {
                TuckProButton(
                    text = "Profit & Loss",
                    onClick = { },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                TuckProButton(
                    text = "Revenue by Payment Method",
                    onClick = { },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Text(
                    text = "Inventory Reports",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }

            item {
                TuckProButton(
                    text = "Stock Movement",
                    onClick = { },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                TuckProButton(
                    text = "Low Stock Alert",
                    onClick = { },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
