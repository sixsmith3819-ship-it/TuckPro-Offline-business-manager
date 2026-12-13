package com.tuckpro.ui.viewmodels.financial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuckpro.domain.usecase.financial.CalculateFinancialsResult
import com.tuckpro.domain.usecase.financial.CalculateFinancialsUseCase
import com.tuckpro.domain.usecase.financial.FinancialSummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

/**
 * Financial Dashboard State
 */
data class FinancialDashboardState(
    val financialSummary: FinancialSummary? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedPeriod: String = "today",  // today, week, month, year, custom
    val startDate: Long = 0L,
    val endDate: Long = 0L
)

/**
 * Financial Dashboard ViewModel
 */
@HiltViewModel
class FinancialDashboardViewModel @Inject constructor(
    private val calculateFinancialsUseCase: CalculateFinancialsUseCase
) : ViewModel() {
    
    private val _state = MutableStateFlow(FinancialDashboardState())
    val state = _state.asStateFlow()
    
    init {
        // Load today's financials by default
        loadTodayFinancials()
    }
    
    /**
     * Load today's financial data
     */
    fun loadTodayFinancials() {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        val startOfDay = calendar.timeInMillis
        
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        val endOfDay = calendar.timeInMillis
        
        loadFinancials(startOfDay, endOfDay, "today")
    }
    
    /**
     * Load this week's financial data
     */
    fun loadWeekFinancials() {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        val startOfWeek = calendar.timeInMillis
        
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        val endOfWeek = calendar.timeInMillis
        
        loadFinancials(startOfWeek, endOfWeek, "week")
    }
    
    /**
     * Load this month's financial data
     */
    fun loadMonthFinancials() {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        val startOfMonth = calendar.timeInMillis
        
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        val endOfMonth = calendar.timeInMillis
        
        loadFinancials(startOfMonth, endOfMonth, "month")
    }
    
    /**
     * Load this year's financial data
     */
    fun loadYearFinancials() {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.MONTH, Calendar.JANUARY)
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        val startOfYear = calendar.timeInMillis
        
        calendar.set(Calendar.MONTH, Calendar.DECEMBER)
        calendar.set(Calendar.DAY_OF_MONTH, 31)
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        val endOfYear = calendar.timeInMillis
        
        loadFinancials(startOfYear, endOfYear, "year")
    }
    
    /**
     * Load custom date range financial data
     */
    fun loadCustomDateRangeFinancials(startDate: Long, endDate: Long) {
        loadFinancials(startDate, endDate, "custom")
    }
    
    /**
     * Core method to load financials
     */
    private fun loadFinancials(startDate: Long, endDate: Long, period: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null,
                selectedPeriod = period,
                startDate = startDate,
                endDate = endDate
            )
            
            calculateFinancialsUseCase(startDate, endDate).collectLatest { result ->
                when (result) {
                    is CalculateFinancialsResult.Success -> {
                        _state.value = _state.value.copy(
                            financialSummary = result.summary,
                            isLoading = false
                        )
                    }
                    is CalculateFinancialsResult.Error -> {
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
     * Clear error messages
     */
    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}
