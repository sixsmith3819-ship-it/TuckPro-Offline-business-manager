package com.tuckpro.ui.screens.purchases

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
import com.tuckpro.ui.components.TuckProTextField

/**
 * Purchases Screen
 * Records and manages stock purchases from suppliers
 */
@Composable
fun PurchasesScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Text(
            text = "Stock Purchases",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Search
        TuckProTextField(
            value = "",
            onValueChange = {},
            label = "Search purchases...",
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            singleLine = true
        )

        // Add Purchase Button
        TuckProButton(
            text = "New Purchase",
            onClick = { },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        )

        // Purchase List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(5) { index ->
                TuckProListItemCard(
                    title = "Purchase #${1000 + index}",
                    subtitle = "Supplier XYZ - ${10 + index * 2} items",
                    value = "$${(500 + index * 100)}.00"
                )
            }
        }
    }
}
