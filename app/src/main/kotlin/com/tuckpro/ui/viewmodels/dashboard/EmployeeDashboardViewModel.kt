package com.tuckpro.ui.viewmodels.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuckpro.domain.usecase.dashboard.GetEmployeeDashboardUseCase
import com.tuckpro.domain.usecase.dashboard.GetEmployeeDashboardResult
import com.tuckpro.domain.usecase.dashboard.EmployeeDashboardData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Employee Dashboard State
 */
data class EmployeeDashboardState(
    val dashboard: EmployeeDashboardData? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

/**
 * Employee Dashboard ViewModel
 */
@HiltViewModel
class EmployeeDashboardViewModel @Inject constructor(
    private val getEmployeeDashboardUseCase: GetEmployeeDashboardUseCase
) : ViewModel() {
    
    private val _state = MutableStateFlow(EmployeeDashboardState())
    val state = _state.asStateFlow()
    
    init {
        loadDashboard()
    }
    
    /**
     * Load employee dashboard data
     */
    fun loadDashboard() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            getEmployeeDashboardUseCase().collectLatest { result ->
                when (result) {
                    is GetEmployeeDashboardResult.Success -> {
                        _state.value = _state.value.copy(
                            dashboard = result.dashboard,
                            isLoading = false
                        )
                    }
                    is GetEmployeeDashboardResult.Error -> {
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
            }
        }
    }
    
    /**
     * Refresh dashboard (pull to refresh)
     */
    fun refresh() {
        loadDashboard()
    }
    
    /**
     * Clear error
     */
    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}
