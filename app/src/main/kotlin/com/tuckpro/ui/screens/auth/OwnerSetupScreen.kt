package com.tuckpro.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tuckpro.ui.components.NumericKeypad
import com.tuckpro.ui.components.TuckProButton
import com.tuckpro.ui.components.TuckProTextField
import com.tuckpro.ui.theme.Primary
import com.tuckpro.ui.theme.TextSecondary
import com.tuckpro.ui.viewmodels.auth.OwnerSetupUiState
import com.tuckpro.ui.viewmodels.auth.OwnerSetupViewModel

/**
 * Owner Setup Screen
 * First-time owner account creation
 */
@Composable
fun OwnerSetupScreen(
    onNavigateToLogin: () -> Unit,
    viewModel: OwnerSetupViewModel = hiltViewModel()
) {
    val ownerName by viewModel.ownerName.collectAsState()
    val pin by viewModel.pin.collectAsState()
    val pinConfirmation by viewModel.pinConfirmation.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val showPinError by viewModel.showPinError.collectAsState()

    LaunchedEffect(uiState) {
        if (uiState is OwnerSetupUiState.Success) {
            onNavigateToLogin()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Logo and Title
                Icon(
                    imageVector = Icons.Filled.ShoppingCart,
                    contentDescription = "TuckPro Logo",
                    modifier = Modifier.size(60.dp),
                    tint = Primary
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Create Owner Account",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Primary
                )

                Text(
                    text = "First-time setup",
                    fontSize = 14.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Name Field
                TuckProTextField(
                    value = ownerName,
                    onValueChange = { viewModel.onOwnerNameChanged(it) },
                    label = "Your Name",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    singleLine = true
                )

                // PIN Display
                Text(
                    text = "Create PIN",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    modifier = Modifier.fillMaxWidth()
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFF5F5F5)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "●".repeat(pin.length),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (showPinError && pin.isNotEmpty()) Color.Red else Primary,
                            modifier = Modifier.height(28.dp)
                        )
                    }
                }

                // PIN Keypad
                NumericKeypad(
                    onDigitPressed = { viewModel.appendPin(it) },
                    onBackspacePressed = { viewModel.deletePin() },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Confirm PIN Display
                Text(
                    text = "Confirm PIN",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    modifier = Modifier.fillMaxWidth()
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFF5F5F5)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "●".repeat(pinConfirmation.length),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (showPinError && pinConfirmation.isNotEmpty()) Color.Red else Primary,
                            modifier = Modifier.height(28.dp)
                        )
                    }
                }

                // Confirmation Keypad
                NumericKeypad(
                    onDigitPressed = { viewModel.appendPinConfirmation(it) },
                    onBackspacePressed = { viewModel.deletePinConfirmation() },
                    modifier = Modifier.fillMaxWidth()
                )

                // Error Message
                if (uiState is OwnerSetupUiState.Error) {
                    Text(
                        text = (uiState as OwnerSetupUiState.Error).message,
                        color = Color.Red,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .padding(vertical = 16.dp)
                            .fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Create Account Button
                TuckProButton(
                    text = if (uiState is OwnerSetupUiState.Loading) "Creating..." else "Create Account",
                    onClick = { viewModel.createOwner() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    enabled = uiState !is OwnerSetupUiState.Loading
                )

                // Loading Indicator
                if (uiState is OwnerSetupUiState.Loading) {
                    Spacer(modifier = Modifier.height(16.dp))
                    CircularProgressIndicator(
                        modifier = Modifier.size(32.dp),
                        color = Primary
                    )
                }
            }
        }
    }
}
