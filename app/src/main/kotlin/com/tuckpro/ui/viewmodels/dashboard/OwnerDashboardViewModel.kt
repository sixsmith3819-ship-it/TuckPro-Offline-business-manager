package com.tuckpro.ui.viewmodels.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuckpro.domain.usecase.dashboard.GetOwnerDashboardUseCase
import com.tuckpro.domain.usecase.dashboard.GetOwnerDashboardResult
import com.tuckpro.domain.usecase.dashboard.OwnerDashboardData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Owner Dashboard State
 */
data class OwnerDashboardState(
    val dashboard: OwnerDashboardData? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

/**
 * Owner Dashboard ViewModel
 */
@HiltViewModel
class OwnerDashboardViewModel @Inject constructor(
    private val getOwnerDashboardUseCase: GetOwnerDashboardUseCase
) : ViewModel() {
    
    private val _state = MutableStateFlow(OwnerDashboardState())
    val state = _state.asStateFlow()
    
    init {
        loadDashboard()
    }
    
    /**
     * Load owner dashboard data
     */
    fun loadDashboard() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            getOwnerDashboardUseCase().collectLatest { result ->
                when (result) {
                    is GetOwnerDashboardResult.Success -> {
                        _state.value = _state.value.copy(
                            dashboard = result.dashboard,
                            isLoading = false
                        )
                    }
                    is GetOwnerDashboardResult.Error -> {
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
