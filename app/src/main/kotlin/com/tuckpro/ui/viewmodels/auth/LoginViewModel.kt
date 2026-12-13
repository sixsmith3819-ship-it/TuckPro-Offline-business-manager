package com.tuckpro.ui.viewmodels.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuckpro.domain.usecase.auth.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Login ViewModel
 * Manages login screen state and logic
 */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()
    
    private val _username = MutableStateFlow("")
    val username: StateFlow<String> = _username.asStateFlow()
    
    private val _pin = MutableStateFlow("")
    val pin: StateFlow<String> = _pin.asStateFlow()
    
    private val _showPinError = MutableStateFlow(false)
    val showPinError: StateFlow<Boolean> = _showPinError.asStateFlow()
    
    fun onUsernameChanged(value: String) {
        _username.value = value
        _showPinError.value = false
    }
    
    fun onPinChanged(value: String) {
        // Only allow digits and limit to 4
        if (value.all { it.isDigit() } && value.length <= 4) {
            _pin.value = value
            _showPinError.value = false
        }
    }
    
    fun appendPin(digit: String) {
        if (_pin.value.length < 4) {
            _pin.value += digit
            _showPinError.value = false
        }
    }
    
    fun deletePin() {
        if (_pin.value.isNotEmpty()) {
            _pin.value = _pin.value.dropLast(1)
        }
    }
    
    fun clearPin() {
        _pin.value = ""
        _showPinError.value = false
    }
    
    fun login() {
        if (_username.value.isBlank()) {
            _uiState.value = LoginUiState.Error("Please enter username")
            return
        }
        
        if (_pin.value.isEmpty()) {
            _showPinError.value = true
            _uiState.value = LoginUiState.Error("Please enter PIN")
            return
        }
        
        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            
            loginUseCase(_username.value, _pin.value).collectLatest { result ->
                when (result) {
                    LoginUseCase.Result.Success -> {
                        _uiState.value = LoginUiState.Success
                    }
                    LoginUseCase.Result.InvalidPin -> {
                        _showPinError.value = true
                        _pin.value = ""
                        _uiState.value = LoginUiState.Error("Invalid PIN")
                    }
                    LoginUseCase.Result.UserNotFound -> {
                        _uiState.value = LoginUiState.Error("User not found")
                    }
                    LoginUseCase.Result.UserInactive -> {
                        _uiState.value = LoginUiState.Error("Account is inactive")
                    }
                    is LoginUseCase.Result.Error -> {
                        _uiState.value = LoginUiState.Error(result.message)
                    }
                }
            }
        }
    }
}

sealed class LoginUiState {
    object Idle : LoginUiState()
    object Loading : LoginUiState()
    object Success : LoginUiState()
    data class Error(val message: String) : LoginUiState()
}
