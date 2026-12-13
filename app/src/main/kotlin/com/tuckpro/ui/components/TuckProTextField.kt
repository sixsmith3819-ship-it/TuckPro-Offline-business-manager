package com.tuckpro.ui.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.tuckpro.ui.theme.Primary

/**
 * TuckPro Text Field Component
 * Reusable text input field with professional styling
 */
@Composable
fun TuckProTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    isError: Boolean = false,
    errorMessage: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isPassword: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(text = label) },
        modifier = modifier,
        placeholder = if (!placeholder.isNullOrEmpty()) {{ Text(text = placeholder) }} else null,
        isError = isError,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = imeAction
        ),
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        enabled = enabled,
        readOnly = readOnly,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
            focusedBorderColor = Primary,
            unfocusedBorderColor = androidx.compose.material3.MaterialTheme.colorScheme.outline,
            focusedLabelColor = Primary,
            unfocusedLabelColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
        ),
        supportingText = if (isError && !errorMessage.isNullOrEmpty()) {
            { Text(text = errorMessage) }
        } else null
    )
}

/**
 * TuckPro PIN Field Component
 * Specialized field for PIN input with masking
 */
@Composable
fun TuckProPinField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String = "PIN",
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorMessage: String? = null,
    enabled: Boolean = true,
    maxLength: Int = 4
) {
    TuckProTextField(
        value = value.take(maxLength),
        onValueChange = { newValue ->
            if (newValue.all { it.isDigit() }) {
                onValueChange(newValue.take(maxLength))
            }
        },
        label = label,
        modifier = modifier,
        isError = isError,
        errorMessage = errorMessage,
        keyboardType = KeyboardType.Number,
        imeAction = ImeAction.Done,
        singleLine = true,
        enabled = enabled,
        isPassword = true
    )
}

/**
 * TuckPro Currency Field Component
 * Specialized field for currency input
 */
@Composable
fun TuckProAmountField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String = "Amount",
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorMessage: String? = null,
    enabled: Boolean = true,
    prefix: String = "$"
) {
    TuckProTextField(
        value = value,
        onValueChange = { newValue ->
            // Allow only digits and decimal point
            if (newValue.isEmpty() || newValue.all { it.isDigit() || it == '.' }) {
                // Limit to 2 decimal places
                val parts = newValue.split(".")
                if (parts.size <= 2) {
                    if (parts.size == 2 && parts[1].length <= 2) {
                        onValueChange(newValue)
                    } else if (parts.size == 1) {
                        onValueChange(newValue)
                    }
                }
            }
        },
        label = label,
        modifier = modifier,
        isError = isError,
        errorMessage = errorMessage,
        keyboardType = KeyboardType.Decimal,
        imeAction = ImeAction.Next,
        singleLine = true,
        enabled = enabled
    )
}

/**
 * TuckPro Quantity Field Component
 * Specialized field for quantity input
 */
@Composable
fun TuckProQuantityField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String = "Quantity",
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorMessage: String? = null,
    enabled: Boolean = true
) {
    TuckProTextField(
        value = value,
        onValueChange = { newValue ->
            if (newValue.isEmpty() || newValue.all { it.isDigit() }) {
                onValueChange(newValue)
            }
        },
        label = label,
        modifier = modifier,
        isError = isError,
        errorMessage = errorMessage,
        keyboardType = KeyboardType.Number,
        imeAction = ImeAction.Next,
        singleLine = true,
        enabled = enabled
    )
}
