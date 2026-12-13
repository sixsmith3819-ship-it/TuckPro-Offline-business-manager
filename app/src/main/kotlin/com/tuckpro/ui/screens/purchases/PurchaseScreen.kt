package com.tuckpro.ui.screens.purchases

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tuckpro.data.local.database.entities.ProductEntity
import com.tuckpro.data.local.database.entities.SupplierEntity
import com.tuckpro.domain.usecase.purchase.PurchaseItem
import com.tuckpro.ui.viewmodels.purchase.PurchaseViewModel
import com.tuckpro.utils.CurrencyUtils

/**
 * Purchase Recording Screen
 * Main screen for recording stock purchases
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PurchaseScreen(
    viewModel: PurchaseViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onPurchaseCompleted: (Long) -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    
    // Handle success
    if (state.successMessage != null && state.successMessage?.contains("successfully") == true) {
        val purchaseId = state.successMessage!!.substringAfterLast("(ID: ").substringBefore(")").toLongOrNull()
        if (purchaseId != null) {
            onPurchaseCompleted(purchaseId)
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Record Purchase") },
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
            // Tabs
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Select Items") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Review & Save") }
                )
            }
            
            when (selectedTab) {
                0 -> PurchaseSelectionTab(viewModel, state)
                1 -> PurchaseReviewTab(viewModel, state)
            }
        }
    }
}

/**
 * Tab 1: Select Items for Purchase
 */
@Composable
fun PurchaseSelectionTab(
    viewModel: PurchaseViewModel,
    state: com.tuckpro.ui.viewmodels.purchase.PurchaseState
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedSupplierDropdown by remember { mutableStateOf(false) }
    
    var selectedProduct: ProductEntity? by remember { mutableStateOf(null) }
    var quantityStr by remember { mutableStateOf("") }
    var unitCostStr by remember { mutableStateOf("") }
    var showAddProductDialog by remember { mutableStateOf(false) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Error message
            item {
                if (state.error != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Text(
                            text = state.error!!,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
            
            // Supplier Selection
            item {
                Text("Step 1: Select Supplier", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { selectedSupplierDropdown = !selectedSupplierDropdown },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(state.selectedSupplier?.name ?: "Choose Supplier")
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                    }
                    
                    DropdownMenu(
                        expanded = selectedSupplierDropdown,
                        onDismissRequest = { selectedSupplierDropdown = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        state.suppliers.forEach { supplier ->
                            DropdownMenuItem(
                                text = { Text(supplier.name) },
                                onClick = {
                                    viewModel.selectSupplier(supplier)
                                    selectedSupplierDropdown = false
                                }
                            )
                        }
                    }
                }
            }
            
            if (state.selectedSupplier != null) {
                item {
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                }
                
                // Product Search
                item {
                    Text("Step 2: Search & Add Products", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { 
                            searchQuery = it
                            viewModel.searchProducts(it)
                        },
                        label = { Text("Search products...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        singleLine = true
                    )
                }
                
                // Products List
                items(state.products) { product ->
                    ProductAddCard(
                        product = product,
                        onSelect = { selectedProduct = product }
                    )
                }
                
                // Add Product Quick Create Option
                item {
                    OutlinedButton(
                        onClick = { showAddProductDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.padding(end = 8.dp))
                        Text("Add New Product")
                    }
                }
                
                // Quantity and Unit Cost Input
                if (selectedProduct != null) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    "Adding: ${selectedProduct!!.name}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = quantityStr,
                                        onValueChange = { quantityStr = it },
                                        label = { Text("Qty") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f)
                                    )
                                    
                                    OutlinedTextField(
                                        value = unitCostStr,
                                        onValueChange = { unitCostStr = it },
                                        label = { Text("Unit Cost") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                
                                Button(
                                    onClick = {
                                        val qty = quantityStr.toIntOrNull()
                                        val cost = unitCostStr.toLongOrNull()
                                        if (qty != null && cost != null && qty > 0 && cost > 0) {
                                            viewModel.addPurchaseItem(selectedProduct!!, qty, cost)
                                            quantityStr = ""
                                            unitCostStr = ""
                                            selectedProduct = null
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Add to Purchase")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Tab 2: Review & Save Purchase
 */
@Composable
fun PurchaseReviewTab(
    viewModel: PurchaseViewModel,
    state: com.tuckpro.ui.viewmodels.purchase.PurchaseState
) {
    var notes by remember { mutableStateOf("") }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Supplier Summary
            item {
                if (state.selectedSupplier != null) {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Supplier:", style = MaterialTheme.typography.labelSmall)
                            Text(state.selectedSupplier!!.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Text("No supplier selected", color = MaterialTheme.colorScheme.error)
                }
            }
            
            // Items List
            if (state.purchaseItems.isNotEmpty()) {
                item {
                    Text("Items:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                
                items(state.purchaseItems) { item ->
                    PurchaseItemRow(
                        item = item,
                        onRemove = { viewModel.removePurchaseItem(item.product.id) }
                    )
                }
                
                item {
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            CurrencyUtils.formatCurrency(state.totalAmount),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            } else {
                item {
                    Text("No items added", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            
            // Notes
            item {
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Purchase Notes") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    maxLines = 3
                )
            }
        }
        
        // Action Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = { viewModel.clearPurchase() },
                modifier = Modifier.weight(1f)
            ) {
                Text("Clear")
            }
            
            Button(
                onClick = { viewModel.completePurchase(notes.ifBlank { null }) },
                enabled = state.selectedSupplier != null && state.purchaseItems.isNotEmpty() && !state.isProcessing,
                modifier = Modifier.weight(1f)
            ) {
                if (state.isProcessing) {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(end = 8.dp),
                        strokeWidth = 2.dp
                    )
                }
                Text("Save Purchase")
            }
        }
    }
}

/**
 * Product Card for Selection
 */
@Composable
fun ProductAddCard(
    product: ProductEntity,
    onSelect: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(product.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text("Stock: ${product.currentStock}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

/**
 * Purchase Item Row
 */
@Composable
fun PurchaseItemRow(
    item: PurchaseItem,
    onRemove: () -> Unit = {}
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.product.name, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Text(
                    "Qty: ${item.quantity} x ${CurrencyUtils.formatCurrency(item.unitCost)}",
                    style = MaterialTheme.typography.labelSmall
                )
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    CurrencyUtils.formatCurrency(item.subtotal),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            IconButton(onClick = onRemove, modifier = Modifier.height(32.dp)) {
                Icon(Icons.Default.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
