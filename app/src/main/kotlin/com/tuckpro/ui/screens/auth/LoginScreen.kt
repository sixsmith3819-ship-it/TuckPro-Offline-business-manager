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
import com.tuckpro.ui.viewmodels.auth.LoginUiState
import com.tuckpro.ui.viewmodels.auth.LoginViewModel

/**
 * Login Screen
 * Secure PIN-based authentication with numeric keypad
 */
@Composable
fun LoginScreen(
    onNavigateToHome: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val username by viewModel.username.collectAsState()
    val pin by viewModel.pin.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val showPinError by viewModel.showPinError.collectAsState()

    LaunchedEffect(uiState) {
        if (uiState is LoginUiState.Success) {
            onNavigateToHome()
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
                    text = "TuckPro",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Primary
                )

                Text(
                    text = "Business Manager",
                    fontSize = 14.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Username Field
                TuckProTextField(
                    value = username,
                    onValueChange = { viewModel.onUsernameChanged(it) },
                    label = "Username",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    singleLine = true
                )

                // PIN Display
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFF5F5F5)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "PIN",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "●".repeat(pin.length),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (showPinError) Color.Red else Primary,
                            modifier = Modifier.height(32.dp)
                        )
                    }
                }

                // Numeric Keypad
                NumericKeypad(
                    onDigitPressed = { viewModel.appendPin(it) },
                    onBackspacePressed = { viewModel.deletePin() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                )

                // Error Message
                if (uiState is LoginUiState.Error) {
                    Text(
                        text = (uiState as LoginUiState.Error).message,
                        color = Color.Red,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .padding(vertical = 8.dp)
                            .fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Login Button
                TuckProButton(
                    text = if (uiState is LoginUiState.Loading) "Logging in..." else "Login",
                    onClick = { viewModel.login() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    enabled = uiState !is LoginUiState.Loading
                )

                // Loading Indicator
                if (uiState is LoginUiState.Loading) {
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
