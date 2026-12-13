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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tuckpro.ui.viewmodels.purchase.PurchaseHistoryViewModel
import com.tuckpro.ui.viewmodels.purchase.PurchaseDetail
import com.tuckpro.utils.CurrencyUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Purchase History Screen
 * Displays purchase history and allows reversals
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PurchaseHistoryScreen(
    viewModel: PurchaseHistoryViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    var showReverseDialog by remember { mutableStateOf(false) }
    var selectedPurchaseForReversal by remember { mutableStateOf<PurchaseDetail?>(null) }
    
    // Handle success message
    if (state.successMessage != null) {
        // Show success toast - for now just display in state
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Purchase History") },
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
                .padding(16.dp)
        ) {
            // Error message
            if (state.error != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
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
            
            // Success message
            if (state.successMessage != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Text(
                        text = state.successMessage!!,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            
            // Loading
            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            
            // Empty state
            if (state.purchases.isEmpty() && !state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No purchases yet", style = MaterialTheme.typography.headlineSmall)
                        Text("Purchase history will appear here", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            
            // Purchase List
            if (state.purchases.isNotEmpty()) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(state.purchases) { purchaseDetail ->
                        PurchaseHistoryCard(
                            purchase = purchaseDetail,
                            onReverse = {
                                selectedPurchaseForReversal = purchaseDetail
                                showReverseDialog = true
                            }
                        )
                    }
                }
            }
        }
    }
    
    // Reverse Confirmation Dialog
    if (showReverseDialog && selectedPurchaseForReversal != null) {
        AlertDialog(
            onDismissRequest = { showReverseDialog = false },
            title = { Text("Reverse Purchase?") },
            text = {
                Column {
                    Text("Are you sure you want to reverse this purchase?")
                    Text(
                        "Purchase #${selectedPurchaseForReversal!!.purchase.id}",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Text(
                        "Total: ${CurrencyUtils.formatCurrency(selectedPurchaseForReversal!!.purchase.totalAmount)}",
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        "This action will reduce inventory",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.reversePurchase(selectedPurchaseForReversal!!.purchase.id)
                        showReverseDialog = false
                        selectedPurchaseForReversal = null
                    }
                ) {
                    Text("Reverse")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { 
                        showReverseDialog = false
                        selectedPurchaseForReversal = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

/**
 * Purchase History Card
 */
@Composable
fun PurchaseHistoryCard(
    purchase: PurchaseDetail,
    onReverse: () -> Unit = {}
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var expandedDetails by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expandedDetails = !expandedDetails },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Purchase #${purchase.purchase.id}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = purchase.supplierName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatDate(purchase.purchase.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                    Text(
                        text = CurrencyUtils.formatCurrency(purchase.purchase.totalAmount),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${purchase.items.size} items",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                    }
                    
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { 
                                Row {
                                    Icon(Icons.Default.Delete, contentDescription = "Reverse", tint = MaterialTheme.colorScheme.error)
                                    Text("Reverse Purchase", color = MaterialTheme.colorScheme.error)
                                }
                            },
                            onClick = {
                                menuExpanded = false
                                onReverse()
                            }
                        )
                    }
                }
            }
            
            // Expanded Details
            if (expandedDetails) {
                Divider()
                
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Items:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    
                    purchase.items.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "• ${item.quantity}x Item",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Text(
                                text = CurrencyUtils.formatCurrency(item.subtotal),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    
                    if (purchase.purchase.notes != null) {
                        Text(
                            text = "Notes: ${purchase.purchase.notes}",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Format timestamp to readable date
 */
fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM d, yyyy HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
