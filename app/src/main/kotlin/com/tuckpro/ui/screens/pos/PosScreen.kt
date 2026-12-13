package com.tuckpro.ui.screens.pos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tuckpro.ui.components.TuckProButton
import com.tuckpro.ui.components.TuckProCard
import com.tuckpro.ui.components.TuckProListItemCard
import com.tuckpro.ui.theme.TextSecondary

/**
 * Point of Sale (POS) Screen
 * Allows cashiers to process sales transactions
 */
@Composable
fun PosScreen() {
    var cartItems by remember { mutableStateOf(listOf<CartItem>()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Text(
            text = "Point of Sale",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Search Field
            com.tuckpro.ui.components.TuckProTextField(
                value = "",
                onValueChange = {},
                label = "Search products...",
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                singleLine = true
            )

            // Add to Cart Button
            Button(
                onClick = { },
                modifier = Modifier
                    .width(50.dp)
                    .height(50.dp)
            ) {
                Icon(imageVector = Icons.Filled.Add, contentDescription = "Add")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Cart Items
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                if (cartItems.isEmpty()) {
                    Text(
                        text = "Cart is empty",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                } else {
                    Text(
                        text = "Cart Items",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
            }\n\n            items(cartItems.size) { index ->
                val item = cartItems[index]
                TuckProListItemCard(
                    title = item.name,
                    subtitle = "Unit: $${item.price}",
                    value = "$${item.quantity * item.price}",
                    trailingContent = {
                        IconButton(
                            onClick = {
                                cartItems = cartItems.filterIndexed { idx, _ -> idx != index }
                            },
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete")
                        }
                    }
                )
            }\n        }\n\n        Spacer(modifier = Modifier.height(16.dp))\n\n        // Order Summary\n        TuckProCard {\n            Column(\n                modifier = Modifier\n                    .fillMaxWidth()\n                    .padding(16.dp)\n            ) {\n                Row(\n                    modifier = Modifier.fillMaxWidth(),\n                    horizontalArrangement = Arrangement.SpaceBetween\n                ) {\n                    Text(\n                        text = \"Subtotal:\",\n                        style = MaterialTheme.typography.bodyMedium\n                    )\n                    Text(\n                        text = \"$0.00\",\n                        style = MaterialTheme.typography.bodyMedium\n                    )\n                }\n\n                Row(\n                    modifier = Modifier\n                        .fillMaxWidth()\n                        .padding(top = 8.dp),\n                    horizontalArrangement = Arrangement.SpaceBetween\n                ) {\n                    Text(\n                        text = \"Total:\",\n                        style = MaterialTheme.typography.titleMedium\n                    )\n                    Text(\n                        text = \"$0.00\",\n                        style = MaterialTheme.typography.titleMedium\n                    )\n                }\n            }\n        }\n\n        Spacer(modifier = Modifier.height(16.dp))\n\n        // Checkout Button\n        TuckProButton(\n            text = \"Complete Sale\",\n            onClick = { },\n            modifier = Modifier\n                .fillMaxWidth()\n                .height(48.dp),\n            enabled = cartItems.isNotEmpty()\n        )\n    }\n}\n\ndata class CartItem(\n    val name: String,\n    val price: Double,\n    val quantity: Int\n)\n