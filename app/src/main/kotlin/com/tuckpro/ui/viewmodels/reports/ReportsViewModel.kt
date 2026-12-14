package com.tuckpro.ui.viewmodels.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuckpro.domain.usecase.reports.GetSalesReportUseCase
import com.tuckpro.domain.usecase.reports.GetSalesReportResult
import com.tuckpro.domain.usecase.reports.SalesReportData
import com.tuckpro.domain.usecase.reports.GetInventoryReportUseCase
import com.tuckpro.domain.usecase.reports.GetInventoryReportResult
import com.tuckpro.domain.usecase.reports.InventoryReportData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

/**
 * Reports State
 */
data class ReportsState(
    val salesReport: SalesReportData? = null,
    val inventoryReport: InventoryReportData? = null,
    val isLoadingSalesReport: Boolean = false,
    val isLoadingInventoryReport: Boolean = false,
    val error: String? = null,
    val selectedReportType: String = "sales"  // sales, inventory, expense, purchase
)

/**
 * Reports ViewModel
 */
@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val getSalesReportUseCase: GetSalesReportUseCase,
    private val getInventoryReportUseCase: GetInventoryReportUseCase
) : ViewModel() {
    
    private val _state = MutableStateFlow(ReportsState())
    val state = _state.asStateFlow()
    
    init {
        loadTodaysSalesReport()
    }
    
    /**
     * Load today's sales report
     */
    fun loadTodaysSalesReport() {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        val startOfDay = calendar.timeInMillis
        
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        val endOfDay = calendar.timeInMillis
        
        loadSalesReport(startOfDay, endOfDay, "today")
    }
    
    /**
     * Load this week's sales report
     */
    fun loadWeeksSalesReport() {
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
        
        loadSalesReport(startOfWeek, endOfWeek, "week")
    }
    
    /**
     * Load this month's sales report
     */
    fun loadMonthsSalesReport() {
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
        
        loadSalesReport(startOfMonth, endOfMonth, "month")
    }
    
    /**
     * Load custom date range sales report
     */
    fun loadCustomSalesReport(startDate: Long, endDate: Long) {
        loadSalesReport(startDate, endDate, "custom")
    }
    
    /**
     * Core sales report loading
     */
    private fun loadSalesReport(startDate: Long, endDate: Long, period: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoadingSalesReport = true, error = null)
            
            getSalesReportUseCase(startDate, endDate, period).collectLatest { result ->
                when (result) {
                    is GetSalesReportResult.Success -> {
                        _state.value = _state.value.copy(
                            salesReport = result.report,
                            isLoadingSalesReport = false,
                            selectedReportType = "sales"
                        )
                    }
                    is GetSalesReportResult.Error -> {
                        _state.value = _state.value.copy(
                            isLoadingSalesReport = false,
                            error = result.message
                        )
                    }
                }
            }
        }
    }
    
    /**
     * Load inventory report
     */
    fun loadInventoryReport() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoadingInventoryReport = true, error = null)
            
            getInventoryReportUseCase().collectLatest { result ->
                when (result) {
                    is GetInventoryReportResult.Success -> {
                        _state.value = _state.value.copy(
                            inventoryReport = result.report,
                            isLoadingInventoryReport = false,
                            selectedReportType = "inventory"
                        )
                    }
                    is GetInventoryReportResult.Error -> {
                        _state.value = _state.value.copy(
                            isLoadingInventoryReport = false,
                            error = result.message
                        )
                    }
                }
            }
        }
    }
    
    /**
     * Clear error
     */
    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}
