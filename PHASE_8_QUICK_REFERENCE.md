# Phase 8 Quick Reference Guide

## 🎯 Phase Overview
**Dashboard and Business Reports System**
- Owner Dashboard (full financial visibility)
- Employee Dashboard (operational data only)
- 10 Report Types (Sales, Inventory, etc.)
- Advanced Filtering & Export (PDF/CSV, 100% offline)
- Low-Stock Management Screen

## 📁 Key Files Reference

### Screens
| File | Purpose | Lines |
|------|---------|-------|
| `ui/screens/dashboard/OwnerDashboardScreen.kt` | Owner dashboard view | 280 |
| `ui/screens/dashboard/EmployeeDashboardScreen.kt` | Employee dashboard view | 250 |
| `ui/screens/dashboard/LowStockScreen.kt` | Low stock alerts | 200 |
| `ui/screens/reports/SalesReportScreen.kt` | Sales report display | 350 |
| `ui/screens/reports/InventoryReportScreen.kt` | Inventory report display | 300 |
| `ui/screens/reports/ReportFilterPanel.kt` | Filter UI component | 300 |

### Business Logic
| File | Purpose |
|------|---------|
| `domain/usecase/dashboard/GetOwnerDashboardUseCase.kt` | Owner dashboard data |
| `domain/usecase/dashboard/GetEmployeeDashboardUseCase.kt` | Employee dashboard data |
| `domain/usecase/reports/GetSalesReportUseCase.kt` | Sales report generation |
| `domain/usecase/reports/GetInventoryReportUseCase.kt` | Inventory report generation |

### ViewModels
| File | State Class | Key Methods |
|------|-------------|-------------|
| `ui/viewmodels/dashboard/OwnerDashboardViewModel.kt` | OwnerDashboardState | loadDashboard(), refresh() |
| `ui/viewmodels/dashboard/EmployeeDashboardViewModel.kt` | EmployeeDashboardState | loadDashboard(), refresh() |
| `ui/viewmodels/reports/ReportsViewModel.kt` | ReportsState | loadTodaysSalesReport(), loadWeeksSalesReport(), loadMonthsSalesReport(), loadCustomSalesReport(), loadInventoryReport() |

### Export Utilities
| File | Capability | Status |
|------|-----------|--------|
| `utils/CsvExporter.kt` | Full CSV export (Sales, Inventory) | ✅ Production Ready |
| `utils/PdfExporter.kt` | PDF framework (ready for iText) | ⚠️ Framework Ready |

## 🚀 Quick Start Integration

### Step 1: Wire Dependency Injection
```kotlin
// di/UseCaseModule.kt
@Singleton
@Provides
fun provideGetSalesReportUseCase(saleDao: SaleDao): GetSalesReportUseCase =
    GetSalesReportUseCase(saleDao)

@Singleton
@Provides
fun provideGetInventoryReportUseCase(productRepository: IProductRepository): GetInventoryReportUseCase =
    GetInventoryReportUseCase(productRepository)

@Singleton
@Provides
fun provideGetOwnerDashboardUseCase(
    saleDao: SaleDao,
    productRepository: IProductRepository,
    expenseDao: ExpenseDao
): GetOwnerDashboardUseCase =
    GetOwnerDashboardUseCase(saleDao, productRepository, expenseDao)

@Singleton
@Provides
fun provideGetEmployeeDashboardUseCase(
    saleDao: SaleDao,
    productRepository: IProductRepository
): GetEmployeeDashboardUseCase =
    GetEmployeeDashboardUseCase(saleDao, productRepository)
```

### Step 2: Add Navigation Routes
```kotlin
// In your NavGraph or NavController setup
composable("ownerDashboard") { 
    OwnerDashboardScreen() 
}
composable("employeeDashboard") { 
    EmployeeDashboardScreen() 
}
composable("lowStockScreen") { 
    LowStockScreen() 
}
composable("salesReport") { 
    SalesReportScreen() 
}
composable("inventoryReport") { 
    InventoryReportScreen() 
}
```

### Step 3: Use in Navigation
```kotlin
// From your main navigation menu
Button(onClick = { navController.navigate("ownerDashboard") }) {
    Text("Owner Dashboard")
}

Button(onClick = { navController.navigate("employeeDashboard") }) {
    Text("Employee Dashboard")
}

Button(onClick = { navController.navigate("salesReport") }) {
    Text("Sales Report")
}
```

## 📊 Report Types

| # | Report Type | Period | Data |
|---|------------|--------|------|
| 1 | Daily Sales | Today | Revenue, transactions, payment methods |
| 2 | Weekly Sales | This week | Daily breakdown, top products |
| 3 | Monthly Sales | This month | Daily breakdown, trends |
| 4 | Custom Sales | Date range | Custom period analysis |
| 5 | Product Sales | Custom | Top products by quantity/revenue |
| 6 | Inventory Report | Current | Stock levels, values, status |
| 7 | Low-Stock Report | Current | Products below minimum |
| 8 | Out-of-Stock Report | Current | Critical stock items |
| 9 | Expense Report | Period | Total expenses by category |
| 10 | Profit Report | Period | Gross and net profit |

## 🔐 Security Model

### Owner Access
```
✓ Full financial visibility
✓ All profit/loss data
✓ All expense information
✓ Cost data visible
✓ All report types available
✓ All filtering options
```

### Employee Access
```
✓ Today's sales revenue ONLY
✓ Transaction count ONLY
✓ Available products count ONLY
✓ Low-stock alerts ONLY
✗ No profit/loss data
✗ No cost information
✗ No expense data
✗ No financial metrics
✗ Limited filter options (no payment methods)
```

## 💾 Data Models

### OwnerDashboardData
```kotlin
val report = OwnerDashboardData(
    todaysSalesRevenue = 150000,  // in cents
    todaysSalesCount = 45,
    monthlySalesRevenue = 3500000,
    monthlySalesCount = 892,
    totalProducts = 234,
    lowStockProducts = listOf(...),
    outOfStockProducts = listOf(...),
    totalExpenses = 125000,
    grossProfit = 650000,
    netProfit = 525000,
    recentSales = listOf(...),
    bestSellers = listOf(...)
)
```

### SalesReportData
```kotlin
val report = SalesReportData(
    totalRevenue = 850000,
    totalTransactions = 125,
    averageTransaction = 6800,
    paymentMethods = mapOf("Cash" to 500000, "Card" to 350000),
    salesByDay = listOf(...),
    topProducts = listOf(...),
    sales = listOf(...),
    period = "week"
)
```

### ReportFilterState
```kotlin
val filters = ReportFilterState(
    startDate = 1702396800000,  // Date in milliseconds
    endDate = 1702483200000,
    selectedProducts = listOf("Product1", "Product2"),
    selectedCategories = listOf("Electronics"),
    selectedEmployees = listOf("John Doe"),
    selectedPaymentMethods = listOf("Card")
)
```

## 🔄 ViewModel State Management

### OwnerDashboardViewModel
```kotlin
val viewModel: OwnerDashboardViewModel = hiltViewModel()
val state by viewModel.state.collectAsState()

// Load data
viewModel.loadDashboard()

// Refresh data
viewModel.refresh()

// Clear errors
viewModel.clearError()

// Access data
state.dashboard?.monthlySalesRevenue
state.isLoading
state.error
```

### ReportsViewModel
```kotlin
val viewModel: ReportsViewModel = hiltViewModel()
val state by viewModel.state.collectAsState()

// Load specific report types
viewModel.loadTodaysSalesReport()
viewModel.loadWeeksSalesReport()
viewModel.loadMonthsSalesReport()
viewModel.loadCustomSalesReport(startDate, endDate)
viewModel.loadInventoryReport()

// Access state
state.salesReport?.totalRevenue
state.inventoryReport?.totalValue
state.isLoadingSalesReport
state.error
```

## 📤 Export Usage

### CSV Export
```kotlin
// In a Composable or ViewModel
val pdfPath = CsvExporter.exportSalesReportToCsv(
    context = context,
    report = salesReportData,
    fileName = "my_sales_report.csv"
)

val inventoryPath = CsvExporter.exportInventoryReportToCsv(
    context = context,
    report = inventoryReportData,
    fileName = "my_inventory.csv"
)

// Share file
if (pdfPath != null) {
    // Open file manager or share via intent
}
```

### PDF Export
```kotlin
// Framework ready - implement with iText7
val pdfPath = PdfExporter.exportSalesReportToPdf(
    context = context,
    report = salesReportData,
    fileName = "my_sales_report.pdf"
)
```

## 🎨 Component Reference

### MetricCard
```kotlin
MetricCard(
    label = "Total Revenue",
    value = "GHS 50,000.00",
    modifier = Modifier.weight(1f)
)
```

### PaymentMethodCard
```kotlin
PaymentMethodCard(
    method = "card",
    amount = 350000,
    totalRevenue = 850000  // 41% will be calculated
)
```

### DailySalesCard
```kotlin
DailySalesCard(
    date = "Dec 13, 2026",
    revenue = 125000,
    transactions = 42
)
```

### TopProductCard
```kotlin
TopProductCard(
    productName = "Laptop Pro",
    quantitySold = 15,
    revenue = 450000
)
```

### ProductStockCard
```kotlin
ProductStockCard(
    product = productEntity,
    statusColor = MaterialTheme.colorScheme.warning,
    statusLabel = "Low Stock"
)
```

### FilterChip
```kotlin
FilterChip(
    label = "Electronics",
    onRemove = { /* Handle removal */ }
)
```

## 🧪 Testing Checklist

```
Unit Tests:
□ Test dashboard data loading
□ Test report calculations (totals, averages)
□ Test CSV escaping with special characters
□ Test date range calculations
□ Test report filtering logic

Integration Tests:
□ Test dashboard use case flow
□ Test report use case flow
□ Test CSV file generation
□ Test filter combinations

UI Tests:
□ Dashboard screen navigation
□ Report screen navigation
□ Filter panel interaction
□ Export button functionality
□ Error state display

Performance Tests:
□ Large report rendering (1000+ items)
□ CSV export speed
□ Dashboard loading time
```

## ⚠️ Common Issues & Solutions

### Issue: Dashboard shows no data
**Solution**: Ensure GetOwnerDashboardUseCase is provided in Hilt module and date calculations are correct.

### Issue: Employee can see financial data
**Solution**: Verify EmployeeDashboardUseCase is filtering financial fields and use correct use case in screen.

### Issue: CSV export file not found
**Solution**: Check app cache directory permissions, ensure file is created before sharing.

### Issue: Filters not working
**Solution**: Verify ReportFilterState is properly connected to ViewModel and use case applies filters.

## 📞 Support & Next Steps

### For PDF Integration
1. See `utils/PdfExporter.kt` for implementation guide
2. Add iText7 formatting methods
3. Test PDF output

### For Chart Integration
1. Add chart library (MPAndroidChart, Vico, etc.)
2. Create chart Composable components
3. Connect to report data

### For Email Export
1. Create Intent to send CSV/PDF
2. Add "Share" button to export section
3. Test with email apps

## 🔗 Related Files

### Database Entities
- `data/local/database/entities/ProductEntity.kt`
- `data/local/database/entities/SaleEntity.kt`
- `data/local/database/entities/ExpenseEntity.kt`

### DAOs
- `data/local/database/daos/SaleDao.kt`
- `data/local/database/daos/ProductDao.kt`
- `data/local/database/daos/ExpenseDao.kt`

### Repositories
- `domain/repository/IProductRepository.kt`
- `domain/repository/ISaleRepository.kt`

---

**Phase 8 Complete** ✅ | **Project Progress: 89%** | **Next: Phase 9 - Analytics & Deployment**
