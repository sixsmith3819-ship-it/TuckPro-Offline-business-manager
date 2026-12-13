package com.tuckpro.ui.viewmodels.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuckpro.domain.usecase.auth.CreateOwnerUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Owner Setup ViewModel
 * Manages initial owner account creation
 */
@HiltViewModel
class OwnerSetupViewModel @Inject constructor(
    private val createOwnerUseCase: CreateOwnerUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<OwnerSetupUiState>(OwnerSetupUiState.Idle)
    val uiState: StateFlow<OwnerSetupUiState> = _uiState.asStateFlow()
    
    private val _ownerName = MutableStateFlow("")
    val ownerName: StateFlow<String> = _ownerName.asStateFlow()
    
    private val _pin = MutableStateFlow("")
    val pin: StateFlow<String> = _pin.asStateFlow()
    
    private val _pinConfirmation = MutableStateFlow("")
    val pinConfirmation: StateFlow<String> = _pinConfirmation.asStateFlow()
    
    private val _showPinError = MutableStateFlow(false)
    val showPinError: StateFlow<Boolean> = _showPinError.asStateFlow()
    
    fun onOwnerNameChanged(value: String) {
        _ownerName.value = value
    }
    
    fun onPinChanged(value: String) {
        if (value.all { it.isDigit() } && value.length <= 4) {
            _pin.value = value
        }
    }
    
    fun onPinConfirmationChanged(value: String) {
        if (value.all { it.isDigit() } && value.length <= 4) {
            _pinConfirmation.value = value
        }
    }
    
    fun appendPin(digit: String) {
        if (_pin.value.length < 4) {
            _pin.value += digit
        }
    }
    
    fun appendPinConfirmation(digit: String) {
        if (_pinConfirmation.value.length < 4) {
            _pinConfirmation.value += digit
        }
    }
    
    fun deletePin() {
        if (_pin.value.isNotEmpty()) {
            _pin.value = _pin.value.dropLast(1)
        }
    }
    
    fun deletePinConfirmation() {
        if (_pinConfirmation.value.isNotEmpty()) {
            _pinConfirmation.value = _pinConfirmation.value.dropLast(1)
        }
    }
    
    fun createOwner() {
        // Validation
        if (_ownerName.value.isBlank()) {
            _uiState.value = OwnerSetupUiState.Error("Please enter your name")
            return
        }
        
        if (_pin.value.isEmpty()) {
            _showPinError.value = true
            _uiState.value = OwnerSetupUiState.Error("Please enter a PIN")
            return
        }
        
        if (_pinConfirmation.value.isEmpty()) {
            _showPinError.value = true
            _uiState.value = OwnerSetupUiState.Error("Please confirm your PIN")
            return
        }
        
        viewModelScope.launch {
            _uiState.value = OwnerSetupUiState.Loading
            
            createOwnerUseCase(_ownerName.value, _pin.value, _pinConfirmation.value).collectLatest { result ->
                when (result) {
                    CreateOwnerUseCase.Result.Success -> {
                        _uiState.value = OwnerSetupUiState.Success
                    }
                    CreateOwnerUseCase.Result.OwnerExists -> {
                        _uiState.value = OwnerSetupUiState.Error("Owner account already exists")
                    }
                    CreateOwnerUseCase.Result.InvalidUsername -> {
                        _uiState.value = OwnerSetupUiState.Error("Invalid name. Must be 3-50 characters")
                    }
                    CreateOwnerUseCase.Result.InvalidPin -> {
                        _showPinError.value = true
                        _uiState.value = OwnerSetupUiState.Error("PIN must be 4 digits")
                    }
                    CreateOwnerUseCase.Result.PinMismatch -> {
                        _showPinError.value = true
                        _uiState.value = OwnerSetupUiState.Error("PINs do not match")
                    }
                    is CreateOwnerUseCase.Result.Error -> {
                        _uiState.value = OwnerSetupUiState.Error(result.message)
                    }
                }
            }
        }
    }
}

sealed class OwnerSetupUiState {
    object Idle : OwnerSetupUiState()
    object Loading : OwnerSetupUiState()
    object Success : OwnerSetupUiState()
    data class Error(val message: String) : OwnerSetupUiState()
}
