package com.tuckpro.ui.screens.purchases

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.tuckpro.data.local.database.entities.SupplierEntity
import com.tuckpro.ui.viewmodels.supplier.SupplierManagementViewModel

/**
 * Add Supplier Screen
 * Form for creating or editing a supplier
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSupplierScreen(
    viewModel: SupplierManagementViewModel = hiltViewModel(),
    supplier: SupplierEntity? = null,
    onBackClick: () -> Unit = {},
    onSupplierSaved: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    
    var name by remember { mutableStateOf(supplier?.name ?: "") }
    var phoneNumber by remember { mutableStateOf(supplier?.phoneNumber ?: "") }
    var address by remember { mutableStateOf(supplier?.address ?: "") }
    var notes by remember { mutableStateOf(supplier?.notes ?: "") }
    
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    // Handle success
    if (state.successMessage != null && state.successMessage?.contains("successfully") == true) {
        onSupplierSaved()
    }
    
    // Handle errors
    if (state.error != null) {
        errorMessage = state.error
    }
    
    val isEdit = supplier != null
    val screenTitle = if (isEdit) "Edit Supplier" else "Add Supplier"
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(screenTitle) },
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
                .padding(paddingValues)
                .padding(16.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            item {
                // Error message
                if (errorMessage != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Text(
                            text = errorMessage!!,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                
                // Supplier Name (required)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Supplier Name *") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    singleLine = true,
                    supportingText = { Text("Required") }
                )
                
                // Phone Number
                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = { Text("Phone Number") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    singleLine = true,
                    supportingText = { Text("Optional") }
                )
                
                // Address
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Address") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    maxLines = 3,
                    supportingText = { Text("Optional") }
                )
                
                // Notes
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    maxLines = 3,
                    supportingText = { Text("Optional") }
                )
                
                // Buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { 
                            errorMessage = null
                            onBackClick()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel")
                    }
                    
                    Button(
                        onClick = {
                            if (name.isBlank()) {
                                errorMessage = "Supplier name is required"
                                return@Button
                            }
                            
                            if (isEdit && supplier != null) {
                                viewModel.updateSupplier(
                                    supplierId = supplier.id,
                                    name = name,
                                    phoneNumber = phoneNumber.ifBlank { null },
                                    address = address.ifBlank { null },
                                    notes = notes.ifBlank { null }
                                )
                            } else {
                                viewModel.createSupplier(
                                    name = name,
                                    phoneNumber = phoneNumber.ifBlank { null },
                                    address = address.ifBlank { null },
                                    notes = notes.ifBlank { null }
                                )
                            }
                        },
                        enabled = !state.isProcessing,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (state.isProcessing) {
                            CircularProgressIndicator(
                                modifier = Modifier.padding(end = 8.dp),
                                strokeWidth = 2.dp
                            )
                        }
                        Text(if (isEdit) "Update" else "Save")
                    }
                }
                
                // Info text
                Text(
                    text = "* = Required field",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
