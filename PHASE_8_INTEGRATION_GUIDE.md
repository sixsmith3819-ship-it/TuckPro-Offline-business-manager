# Phase 8 Integration Guide

## Overview
This guide provides step-by-step instructions to integrate Phase 8 (Dashboard and Business Reports) into the TuckPro Business Manager application.

**Estimated Integration Time**: 2-3 hours  
**Difficulty Level**: Intermediate  
**Prerequisites**: Familiarity with Jetpack Compose, Hilt DI, and navigation graphs

---

## Step 1: Verify All Files Are Present

### Check Screen Files
```
app/src/main/kotlin/com/tuckpro/ui/screens/
├── dashboard/
│   ├── OwnerDashboardScreen.kt ✓
│   ├── EmployeeDashboardScreen.kt ✓
│   └── LowStockScreen.kt ✓
└── reports/
    ├── SalesReportScreen.kt ✓
    ├── InventoryReportScreen.kt ✓
    └── ReportFilterPanel.kt ✓
```

### Check Utility Files
```
app/src/main/kotlin/com/tuckpro/utils/
├── PdfExporter.kt ✓
├── CsvExporter.kt ✓
└── CurrencyUtils.kt (existing)
```

### Check Use Cases (from prior context)
```
app/src/main/kotlin/com/tuckpro/domain/usecase/
├── dashboard/
│   ├── GetOwnerDashboardUseCase.kt
│   └── GetEmployeeDashboardUseCase.kt
└── reports/
    ├── GetSalesReportUseCase.kt
    └── GetInventoryReportUseCase.kt
```

### Check ViewModels (from prior context)
```
app/src/main/kotlin/com/tuckpro/ui/viewmodels/
├── dashboard/
│   ├── OwnerDashboardViewModel.kt
│   └── EmployeeDashboardViewModel.kt
└── reports/
    └── ReportsViewModel.kt
```

---

## Step 2: Configure Dependency Injection

### Update di/UseCaseModule.kt

Add the following providers to your UseCaseModule:

```kotlin
package com.tuckpro.di

import com.tuckpro.domain.usecase.dashboard.GetOwnerDashboardUseCase
import com.tuckpro.domain.usecase.dashboard.GetEmployeeDashboardUseCase
import com.tuckpro.domain.usecase.reports.GetSalesReportUseCase
import com.tuckpro.domain.usecase.reports.GetInventoryReportUseCase
import com.tuckpro.data.local.database.daos.SaleDao
import com.tuckpro.data.local.database.daos.ProductDao
import com.tuckpro.data.local.database.daos.ExpenseDao
import com.tuckpro.domain.repository.IProductRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DashboardUseCaseModule {
    
    // Dashboard Use Cases
    @Singleton
    @Provides
    fun provideGetOwnerDashboardUseCase(
        saleDao: SaleDao,
        productRepository: IProductRepository,
        expenseDao: ExpenseDao
    ): GetOwnerDashboardUseCase = GetOwnerDashboardUseCase(
        saleDao = saleDao,
        productRepository = productRepository,
        expenseDao = expenseDao
    )
    
    @Singleton
    @Provides
    fun provideGetEmployeeDashboardUseCase(
        saleDao: SaleDao,
        productRepository: IProductRepository
    ): GetEmployeeDashboardUseCase = GetEmployeeDashboardUseCase(
        saleDao = saleDao,
        productRepository = productRepository
    )
}

@Module
@InstallIn(SingletonComponent::class)
object ReportsUseCaseModule {
    
    // Report Use Cases
    @Singleton
    @Provides
    fun provideGetSalesReportUseCase(
        saleDao: SaleDao
    ): GetSalesReportUseCase = GetSalesReportUseCase(
        saleDao = saleDao
    )
    
    @Singleton
    @Provides
    fun provideGetInventoryReportUseCase(
        productRepository: IProductRepository
    ): GetInventoryReportUseCase = GetInventoryReportUseCase(
        productRepository = productRepository
    )
}
```

---

## Step 3: Setup Navigation Routes

### Update Navigation Graph

Add these composable routes to your navigation graph:

```kotlin
// In your NavGraph or NavController setup
import androidx.navigation.compose.composable
import com.tuckpro.ui.screens.dashboard.OwnerDashboardScreen
import com.tuckpro.ui.screens.dashboard.EmployeeDashboardScreen
import com.tuckpro.ui.screens.dashboard.LowStockScreen
import com.tuckpro.ui.screens.reports.SalesReportScreen
import com.tuckpro.ui.screens.reports.InventoryReportScreen

// Add these routes to your NavHost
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

### Update Navigation Menu

Add these navigation options to your main menu or navigation drawer:

```kotlin
// Owner Menu (shown when user role is OWNER)
NavigationItem(
    label = "Dashboard",
    icon = Icons.Default.Dashboard,
    onClick = { navController.navigate("ownerDashboard") }
)

NavigationItem(
    label = "Reports",
    icon = Icons.Default.Assessment,
    onClick = { navController.navigate("salesReport") }
)

// Employee Menu (shown when user role is EMPLOYEE)
NavigationItem(
    label = "My Dashboard",
    icon = Icons.Default.Dashboard,
    onClick = { navController.navigate("employeeDashboard") }
)

NavigationItem(
    label = "Low Stock",
    icon = Icons.Default.Warning,
    onClick = { navController.navigate("lowStockScreen") }
)
```

---

## Step 4: Verify Imports

Ensure all necessary imports are present. Add these to your navigation file:

```kotlin
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Warning
import com.tuckpro.ui.screens.dashboard.OwnerDashboardScreen
import com.tuckpro.ui.screens.dashboard.EmployeeDashboardScreen
import com.tuckpro.ui.screens.dashboard.LowStockScreen
import com.tuckpro.ui.screens.reports.SalesReportScreen
import com.tuckpro.ui.screens.reports.InventoryReportScreen
```

---

## Step 5: Test Navigation

### Manual Navigation Test
1. Build and run the app
2. Navigate to Owner Dashboard (if owner)
3. Verify dashboard loads with data
4. Click through to reports
5. Test filters
6. Test export buttons

### Test Cases

#### Owner Dashboard
```
✓ Screen loads without error
✓ Shows today's sales
✓ Shows monthly sales
✓ Shows financial summary
✓ Shows inventory overview
✓ Shows low-stock alerts
✓ Shows recent transactions
✓ All numbers formatted correctly
```

#### Employee Dashboard
```
✓ Screen loads without error
✓ Shows today's sales ONLY
✓ Shows transaction count
✓ Shows available products
✓ Shows low-stock alerts
✗ DOES NOT show profit/cost/expenses
✗ DOES NOT show financial data
✓ All numbers formatted correctly
```

#### Sales Report
```
✓ Screen loads with today's data
✓ Payment method breakdown visible
✓ Daily sales breakdown visible
✓ Top products visible
✓ Export buttons present
✓ Filter panel functional
```

#### Inventory Report
```
✓ Screen loads with inventory data
✓ Stock status summary visible
✓ Out-of-stock list visible
✓ Low-stock list visible
✓ In-stock list visible
✓ Export buttons present
```

---

## Step 6: Test Export Functionality

### CSV Export Testing

```kotlin
// In a test or through UI interaction
val csvPath = CsvExporter.exportSalesReportToCsv(
    context = context,
    report = viewModel.state.value.salesReport!!
)

// Should return: /data/data/com.tuckpro/cache/reports/csv/sales_report_DD-MM-YYYY.csv
// Verify file exists and contains correct data
```

### PDF Export Testing

```kotlin
// Framework ready - test once iText is integrated
val pdfPath = PdfExporter.exportSalesReportToPdf(
    context = context,
    report = viewModel.state.value.salesReport!!
)

// Should return: /data/data/com.tuckpro/cache/reports/pdf/sales_report_DD-MM-YYYY.pdf
// Verify file is created and readable
```

---

## Step 7: Activate PDF Export (Optional - Phase 9+)

If you want to activate PDF export beyond the placeholder:

### 1. Uncomment iText Implementation in PdfExporter.kt

```kotlin
// Current (placeholder):
pdfFile.writeText(pdfContent)

// Future (with iText):
// val document = Document()
// val writer = PdfWriter(pdfFile)
// PdfDocument(writer).use { pdfDoc ->
//     document.setDocument(pdfDoc)
//     // Add content with formatting
// }
```

### 2. Add Advanced PDF Methods

```kotlin
// In PdfExporter.kt - add these methods for future use
private fun createPdfWithCharts(report: SalesReportData): Document {
    // Implement PDF generation with charts, tables, formatting
    TODO()
}
```

### 3. Test PDF Generation

```kotlin
// Once implemented, test with:
val pdfPath = PdfExporter.exportSalesReportToPdf(context, report)
// Verify PDF can be opened and displays correctly
```

---

## Step 8: Performance Verification

### Test with Large Datasets

```kotlin
// Test dashboard with high data volume
viewModel.loadDashboard() // Should complete < 2 seconds

// Test reports with large date ranges
viewModel.loadCustomSalesReport(
    startDate = dayOne,
    endDate = dayThirtyDaysLater
) // Should complete < 3 seconds

// Test CSV export with 1000+ transactions
CsvExporter.exportSalesReportToCsv(context, report)
// File should be < 5MB, generation < 1 second
```

---

## Step 9: Accessibility Audit

### Content Descriptions
Verify all icons have proper contentDescription:
```kotlin
Icon(
    Icons.Default.Download,
    contentDescription = "Export PDF",  // ✓ Present
    modifier = Modifier.padding(end = 8.dp)
)
```

### Text Contrast
Verify all text colors meet Material3 standards:
```kotlin
// ✓ Good: Primary text on surface
Text(
    value,
    style = MaterialTheme.typography.titleMedium,
    color = MaterialTheme.colorScheme.onSurface
)

// ✓ Good: Secondary text with reduced alpha
Text(
    subtitle,
    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
)
```

---

## Step 10: Compile and Test

### Build the Project
```bash
cd "c:\Users\terre\Desktop\TUCK PRO BUSINESS MANAGER"
./gradlew clean build
```

### Run on Emulator
1. Start Android emulator or connect device
2. Install APK: `./gradlew installDebug`
3. Launch app
4. Navigate to dashboards and reports
5. Test all functionality

### Run Tests
```bash
./gradlew test                 # Unit tests
./gradlew connectedAndroidTest # UI tests
```

---

## Troubleshooting

### Issue: Dashboard shows no data
**Solution**: Verify GetOwnerDashboardUseCase is provided in Hilt module. Check date calculations are correct.

### Issue: Employee can see financial data
**Solution**: Verify EmployeeDashboardUseCase filters financial fields. Use correct use case in screen.

### Issue: CSV export file not found
**Solution**: Check app cache directory permissions. Verify file is created before sharing.

### Issue: Filters not working
**Solution**: Verify ReportFilterState is connected to ViewModel. Check use case applies filters.

### Issue: Navigation route not found
**Solution**: Verify composable routes are added to NavHost. Check route names match navigation calls.

### Issue: Hilt injection fails
**Solution**: Verify @Provides methods are in UseCaseModule. Check @Singleton annotations.

---

## Post-Integration Checklist

- [ ] All 5 screens navigate correctly
- [ ] Dashboard loads and displays data
- [ ] Employee dashboard hides financial data
- [ ] Reports load with correct data
- [ ] Filters work correctly
- [ ] CSV export generates valid files
- [ ] PDF framework is in place
- [ ] No compilation errors
- [ ] No runtime crashes
- [ ] Permission checks work correctly
- [ ] Accessibility features present
- [ ] Performance is acceptable

---

## Next Steps

### Phase 9 (Final Polish & Deployment)
1. Create additional charting visualizations
2. Implement advanced PDF formatting with iText
3. Add email export functionality
4. Performance optimization for large datasets
5. Comprehensive test suite
6. Accessibility compliance verification
7. Production deployment

### Suggested Enhancements
- Real-time data updates with periodic refresh
- Scheduled report generation
- Cloud backup integration
- Advanced filtering with saved filters
- Year-over-year comparisons
- Predictive inventory analytics

---

## Support Resources

### Documentation Files
- `PHASE_8_SUMMARY.md` - Comprehensive feature overview
- `PHASE_8_COMPLETION.txt` - Detailed completion report
- `PHASE_8_QUICK_REFERENCE.md` - Quick lookup guide
- `PROJECT_PROGRESS.md` - Overall project status

### Code Examples
All Composable functions include:
- KDoc comments explaining purpose
- Parameter descriptions
- Usage examples in comments
- Error handling patterns

### External Resources
- [Jetpack Compose Documentation](https://developer.android.com/compose)
- [Hilt Dependency Injection](https://developer.android.com/training/dependency-injection/hilt-android)
- [Room Database](https://developer.android.com/training/data-storage/room)
- [Material Design 3](https://m3.material.io/)

---

## Integration Sign-Off

| Item | Status | Date | Notes |
|------|--------|------|-------|
| All files copied | ☐ | - | - |
| DI configured | ☐ | - | - |
| Navigation setup | ☐ | - | - |
| Screens tested | ☐ | - | - |
| Reports tested | ☐ | - | - |
| Exports tested | ☐ | - | - |
| Performance OK | ☐ | - | - |
| Accessibility checked | ☐ | - | - |
| Compilation successful | ☐ | - | - |
| Deployment ready | ☐ | - | - |

---

**Integration Guide Complete** ✅

*Estimated completion time: 2-3 hours*  
*Difficulty: Intermediate*  
*Status: Ready for integration*

---
