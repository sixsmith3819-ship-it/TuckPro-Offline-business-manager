package com.tuckpro.ui.screens.expenses

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tuckpro.data.local.database.entities.ExpenseEntity
import com.tuckpro.ui.viewmodels.expenses.ExpenseManagementViewModel

/**
 * Add Expense Screen
 * Form for recording new or editing expenses
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    viewModel: ExpenseManagementViewModel = hiltViewModel(),
    expense: ExpenseEntity? = null,
    onBackClick: () -> Unit = {},
    onExpenseSaved: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    
    var description by remember { mutableStateOf(expense?.description ?: "") }
    var selectedCategory by remember { mutableStateOf(expense?.category ?: "") }
    var amountStr by remember { mutableStateOf(if (expense != null) expense.amount.toString() else "") }
    var notes by remember { mutableStateOf(expense?.notes ?: "") }
    var categoryDropdownExpanded by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    val categories = ExpenseEntity.getCategories()
    val isEdit = expense != null
    
    // Handle success
    if (state.successMessage != null && state.successMessage?.contains("successfully") == true) {
        onExpenseSaved()
    }
    
    // Handle errors
    if (state.error != null) {
        errorMessage = state.error
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Edit Expense" else "Add Expense") },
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
                // Error display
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
                
                // Description (required)
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description *") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    maxLines = 2,
                    supportingText = { Text("Required - describe the expense") }
                )
                
                // Category (required)
                Column(modifier = Modifier.padding(bottom = 12.dp)) {
                    OutlinedButton(
                        onClick = { categoryDropdownExpanded = !categoryDropdownExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(selectedCategory.ifEmpty { "Select Category *" })
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                    }
                    
                    DropdownMenu(
                        expanded = categoryDropdownExpanded,
                        onDismissRequest = { categoryDropdownExpanded = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category) },
                                onClick = {
                                    selectedCategory = category
                                    categoryDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
                
                // Amount (required)
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Amount (cents) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    supportingText = { Text("Required - enter amount in cents") }
                )
                
                // Notes (optional)
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    maxLines = 3,
                    supportingText = { Text("Optional - additional details") }
                )
                
                // Buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                            errorMessage = null
                            val amount = amountStr.toLongOrNull()
                            
                            when {
                                description.isBlank() -> errorMessage = "Description is required"
                                selectedCategory.isBlank() -> errorMessage = "Category is required"
                                amount == null || amount <= 0 -> errorMessage = "Valid amount is required"
                                else -> {
                                    if (isEdit && expense != null) {
                                        viewModel.updateExpense(
                                            expense.id,
                                            description,
                                            selectedCategory,
                                            amount,
                                            notes.ifBlank { null }
                                        )
                                    } else {
                                        viewModel.createExpense(
                                            description,
                                            selectedCategory,
                                            amount,
                                            notes.ifBlank { null }
                                        )
                                    }
                                }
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
