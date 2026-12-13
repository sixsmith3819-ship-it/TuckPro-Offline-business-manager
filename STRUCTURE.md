# TuckPro Business Manager - Project Structure

This document outlines the complete directory and file structure for the TuckPro Business Manager Android application.

## Directory Tree

```
TUCK PRO BUSINESS MANAGER/
├── PROJECT_ARCHITECTURE.md         # Complete technical architecture
├── PROJECT_PROGRESS.md             # Development progress tracking
├── DEVELOPMENT_PLAN.md             # Phase-by-phase development plan
├── STRUCTURE.md                    # This file - project structure
├── README.md                       # Project overview
├── .gitignore                      # Git ignore file
├── .gradle/                        # Gradle cache (generated)
├── gradle/
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
├── build.gradle.kts                # Project-level Gradle config
├── settings.gradle.kts             # Gradle settings
├── local.properties                # Local development properties
└── app/                            # Android application module
    ├── build.gradle.kts            # App-level Gradle config
    ├── proguard-rules.pro          # ProGuard rules
    ├── src/
    │   ├── main/
    │   │   ├── AndroidManifest.xml # App manifest
    │   │   ├── res/                # Resources
    │   │   │   ├── values/         # String, dimension, color resources
    │   │   │   ├── values-night/   # Night mode resources
    │   │   │   ├── drawable/       # Drawable resources
    │   │   │   └── mipmap-*/       # App icon and adaptive icons
    │   │   └── kotlin/com/tuckpro/
    │   │       ├── TuckProApp.kt   # Hilt Application class
    │   │       ├── MainActivity.kt # Main activity
    │   │       │
    │   │       ├── ui/             # UI Layer (Jetpack Compose)
    │   │       │   ├── screens/
    │   │       │   │   ├── auth/
    │   │       │   │   │   ├── LoginScreen.kt
    │   │       │   │   │   └── LoginViewModel.kt
    │   │       │   │   ├── dashboard/
    │   │       │   │   │   ├── DashboardScreen.kt
    │   │       │   │   │   └── DashboardViewModel.kt
    │   │       │   │   ├── product/
    │   │       │   │   │   ├── ProductListScreen.kt
    │   │       │   │   │   ├── ProductDetailScreen.kt
    │   │       │   │   │   ├── ProductEditScreen.kt
    │   │       │   │   │   └── ProductViewModel.kt
    │   │       │   │   ├── category/
    │   │       │   │   │   ├── CategoryListScreen.kt
    │   │       │   │   │   ├── CategoryEditScreen.kt
    │   │       │   │   │   └── CategoryViewModel.kt
    │   │       │   │   ├── pos/
    │   │       │   │   │   ├── PosScreen.kt
    │   │       │   │   │   ├── CartScreen.kt
    │   │       │   │   │   ├── PaymentScreen.kt
    │   │       │   │   │   ├── ReceiptScreen.kt
    │   │       │   │   │   └── PosViewModel.kt
    │   │       │   │   ├── inventory/
    │   │       │   │   │   ├── InventoryListScreen.kt
    │   │       │   │   │   ├── LowStockScreen.kt
    │   │       │   │   │   ├── StockAdjustmentScreen.kt
    │   │       │   │   │   ├── StockHistoryScreen.kt
    │   │       │   │   │   └── InventoryViewModel.kt
    │   │       │   │   ├── purchase/
    │   │       │   │   │   ├── PurchaseListScreen.kt
    │   │       │   │   │   ├── PurchaseNewScreen.kt
    │   │       │   │   │   ├── PurchaseDetailScreen.kt
    │   │       │   │   │   └── PurchaseViewModel.kt
    │   │       │   │   ├── supplier/
    │   │       │   │   │   ├── SupplierListScreen.kt
    │   │       │   │   │   ├── SupplierDetailScreen.kt
    │   │       │   │   │   ├── SupplierEditScreen.kt
    │   │       │   │   │   └── SupplierViewModel.kt
    │   │       │   │   ├── sales/
    │   │       │   │   │   ├── SalesHistoryScreen.kt
    │   │       │   │   │   ├── SalesDetailScreen.kt
    │   │       │   │   │   └── SalesViewModel.kt
    │   │       │   │   ├── expense/
    │   │       │   │   │   ├── ExpenseListScreen.kt
    │   │       │   │   │   ├── ExpenseEditScreen.kt
    │   │       │   │   │   └── ExpenseViewModel.kt
    │   │       │   │   ├── report/
    │   │       │   │   │   ├── SalesReportScreen.kt
    │   │       │   │   │   ├── FinancialReportScreen.kt
    │   │       │   │   │   ├── StockReportScreen.kt
    │   │       │   │   │   ├── EmployeePerformanceScreen.kt
    │   │       │   │   │   └── ReportViewModel.kt
    │   │       │   │   ├── employee/
    │   │       │   │   │   ├── EmployeeListScreen.kt
    │   │       │   │   │   ├── EmployeeEditScreen.kt
    │   │       │   │   │   └── EmployeeViewModel.kt
    │   │       │   │   ├── shift/
    │   │       │   │   │   ├── ShiftManagementScreen.kt
    │   │       │   │   │   └── ShiftViewModel.kt
    │   │       │   │   ├── settings/
    │   │       │   │   │   ├── SettingsScreen.kt
    │   │       │   │   │   ├── BackupRestoreScreen.kt
    │   │       │   │   │   └── SettingsViewModel.kt
    │   │       │   │   └── common/
    │   │       │   │       ├── LoadingScreen.kt
    │   │       │   │       ├── ErrorScreen.kt
    │   │       │   │       └── EmptyStateScreen.kt
    │   │       │   │
    │   │       │   ├── components/
    │   │       │   │   ├── common/
    │   │       │   │   │   ├── TuckProButton.kt
    │   │       │   │   │   ├── TuckProTextField.kt
    │   │       │   │   │   ├── TuckProCard.kt
    │   │       │   │   │   ├── TuckProDialog.kt
    │   │       │   │   │   ├── TuckProTopAppBar.kt
    │   │       │   │   │   └── LoadingIndicator.kt
    │   │       │   │   ├── product/
    │   │       │   │   │   ├── ProductCard.kt
    │   │       │   │   │   ├── ProductItem.kt
    │   │       │   │   │   └── ProductCategoryPicker.kt
    │   │       │   │   ├── cart/
    │   │       │   │   │   ├── CartItemCard.kt
    │   │       │   │   │   ├── CartSummary.kt
    │   │       │   │   │   └── QuantitySelector.kt
    │   │       │   │   ├── dashboard/
    │   │       │   │   │   ├── SummaryCard.kt
    │   │       │   │   │   ├── MetricsCard.kt
    │   │       │   │   │   └── QuickActionButton.kt
    │   │       │   │   └── forms/
    │   │       │   │       ├── ProductForm.kt
    │   │       │   │       ├── SupplierForm.kt
    │   │       │   │       ├── ExpenseForm.kt
    │   │       │   │       └── PurchaseForm.kt
    │   │       │   │
    │   │       │   ├── theme/
    │   │       │   │   ├── Theme.kt         # Main Compose theme
    │   │       │   │   ├── Color.kt         # Color palette
    │   │       │   │   ├── Typography.kt    # Text styles
    │   │       │   │   └── Shapes.kt        # Shape definitions
    │   │       │   │
    │   │       │   └── navigation/
    │   │       │       ├── NavigationGraph.kt
    │   │       │       ├── Route.kt
    │   │       │       └── Navigation.kt
    │   │       │
    │   │       ├── data/             # Data Layer
    │   │       │   ├── local/
    │   │       │   │   ├── database/
    │   │       │   │   │   ├── AppDatabase.kt
    │   │       │   │   │   ├── entities/
    │   │       │   │   │   │   ├── UserEntity.kt
    │   │       │   │   │   │   ├── CategoryEntity.kt
    │   │       │   │   │   │   ├── ProductEntity.kt
    │   │       │   │   │   │   ├── SaleEntity.kt
    │   │       │   │   │   │   ├── SaleItemEntity.kt
    │   │       │   │   │   │   ├── PurchaseEntity.kt
    │   │       │   │   │   │   ├── PurchaseItemEntity.kt
    │   │       │   │   │   │   ├── SupplierEntity.kt
    │   │       │   │   │   │   ├── StockMovementEntity.kt
    │   │       │   │   │   │   ├── ExpenseEntity.kt
    │   │       │   │   │   │   ├── ShiftEntity.kt
    │   │       │   │   │   │   └── BusinessSettingsEntity.kt
    │   │       │   │   │   └── daos/
    │   │       │   │   │       ├── UserDao.kt
    │   │       │   │   │       ├── CategoryDao.kt
    │   │       │   │   │       ├── ProductDao.kt
    │   │       │   │   │       ├── SaleDao.kt
    │   │       │   │   │       ├── SaleItemDao.kt
    │   │       │   │   │       ├── PurchaseDao.kt
    │   │       │   │   │       ├── PurchaseItemDao.kt
    │   │       │   │   │       ├── SupplierDao.kt
    │   │       │   │   │       ├── StockMovementDao.kt
    │   │       │   │   │       ├── ExpenseDao.kt
    │   │       │   │   │       ├── ShiftDao.kt
    │   │       │   │   │       └── BusinessSettingsDao.kt
    │   │       │   │   │
    │   │       │   │   └── datastore/
    │   │       │   │       └── SessionManager.kt
    │   │       │   │
    │   │       │   └── repository/
    │   │       │       ├── UserRepository.kt
    │   │       │       ├── CategoryRepository.kt
    │   │       │       ├── ProductRepository.kt
    │   │       │       ├── SaleRepository.kt
    │   │       │       ├── PurchaseRepository.kt
    │   │       │       ├── SupplierRepository.kt
    │   │       │       ├── InventoryRepository.kt
    │   │       │       ├── ExpenseRepository.kt
    │   │       │       ├── ShiftRepository.kt
    │   │       │       ├── ReportRepository.kt
    │   │       │       └── BackupRepository.kt
    │   │       │
    │   │       ├── domain/           # Domain Layer (Business Logic)
    │   │       │   ├── model/
    │   │       │   │   ├── User.kt
    │   │       │   │   ├── Category.kt
    │   │       │   │   ├── Product.kt
    │   │       │   │   ├── Sale.kt
    │   │       │   │   ├── SaleItem.kt
    │   │       │   │   ├── Purchase.kt
    │   │       │   │   ├── PurchaseItem.kt
    │   │       │   │   ├── Supplier.kt
    │   │       │   │   ├── StockMovement.kt
    │   │       │   │   ├── Expense.kt
    │   │       │   │   ├── Shift.kt
    │   │       │   │   └── BusinessSettings.kt
    │   │       │   │
    │   │       │   ├── repository/
    │   │       │   │   ├── UserRepository.kt (interface)
    │   │       │   │   ├── ProductRepository.kt (interface)
    │   │       │   │   ├── SaleRepository.kt (interface)
    │   │       │   │   ├── PurchaseRepository.kt (interface)
    │   │       │   │   ├── InventoryRepository.kt (interface)
    │   │       │   │   └── ... (other repository interfaces)
    │   │       │   │
    │   │       │   └── usecase/
    │   │       │       ├── auth/
    │   │       │       │   ├── LoginUseCase.kt
    │   │       │       │   ├── LogoutUseCase.kt
    │   │       │       │   ├── RegisterUserUseCase.kt
    │   │       │       │   └── GetCurrentUserUseCase.kt
    │   │       │       ├── product/
    │   │       │       │   ├── CreateProductUseCase.kt
    │   │       │       │   ├── UpdateProductUseCase.kt
    │   │       │       │   ├── DeleteProductUseCase.kt
    │   │       │       │   ├── GetProductsUseCase.kt
    │   │       │       │   └── SearchProductsUseCase.kt
    │   │       │       ├── sale/
    │   │       │       │   ├── CompleteSaleUseCase.kt
    │   │       │       │   ├── GetSalesHistoryUseCase.kt
    │   │       │       │   ├── VoidSaleUseCase.kt
    │   │       │       │   └── GenerateReceiptUseCase.kt
    │   │       │       ├── inventory/
    │   │       │       │   ├── GetLowStockProductsUseCase.kt
    │   │       │       │   ├── UpdateStockUseCase.kt
    │   │       │       │   ├── GetStockMovementsUseCase.kt
    │   │       │       │   └── GetStockStatusUseCase.kt
    │   │       │       ├── purchase/
    │   │       │       │   ├── CreatePurchaseUseCase.kt
    │   │       │       │   ├── GetPurchaseHistoryUseCase.kt
    │   │       │       │   └── GetPurchaseDetailsUseCase.kt
    │   │       │       ├── report/
    │   │       │       │   ├── GenerateSalesReportUseCase.kt
    │   │       │       │   ├── GenerateFinancialReportUseCase.kt
    │   │       │       │   ├── GenerateStockReportUseCase.kt
    │   │       │       │   └── ExportReportUseCase.kt
    │   │       │       └── ... (other use cases)
    │   │       │
    │   │       └── utils/            # Utility Classes
    │   │           ├── SecurityUtils.kt
    │   │           ├── DateTimeUtils.kt
    │   │           ├── CurrencyUtils.kt
    │   │           ├── ValidationUtils.kt
    │   │           ├── FileUtils.kt
    │   │           ├── PdfGenerator.kt
    │   │           ├── CsvGenerator.kt
    │   │           └── LoggingUtils.kt
    │   │
    │   ├── test/                   # Unit Tests
    │   │   └── kotlin/com/tuckpro/
    │   │       ├── domain/usecase/
    │   │       ├── data/repository/
    │   │       └── utils/
    │   │
    │   └── androidTest/            # Android Integration Tests
    │       └── kotlin/com/tuckpro/
    │           ├── ui/screens/
    │           └── data/local/database/
    │
    └── .gitignore

```

## Key Files Description

### Configuration Files
- **build.gradle.kts (project)**: Project-level Gradle configuration, dependencies version management
- **build.gradle.kts (app)**: App-level Gradle configuration, app-specific settings
- **settings.gradle.kts**: Gradle settings and module configuration
- **AndroidManifest.xml**: App manifest with permissions and components
- **local.properties**: Local development configuration
- **.gitignore**: Git ignore rules

### Application Layers

#### UI Layer (Jetpack Compose)
- Screens for each feature
- ViewModels for state management
- Reusable components
- Theme and styling
- Navigation configuration

#### Data Layer
- Room database entities
- DAOs (Data Access Objects)
- Repositories implementing business logic
- Local DataStore for session management

#### Domain Layer
- Domain models (clean models for UI/business logic)
- Repository interfaces
- Use cases containing business logic

#### Utils
- Security utilities (PIN hashing)
- Date/time utilities
- Currency formatting
- Validation utilities
- PDF and CSV generation
- File operations

## Naming Conventions

### Files
- **Screen files**: `FeatureNameScreen.kt`
- **ViewModel files**: `FeatureNameViewModel.kt`
- **Entity files**: `EntityNameEntity.kt`
- **DAO files**: `EntityNameDao.kt`
- **Repository files**: `EntityNameRepository.kt`
- **UseCase files**: `ActionNameUseCase.kt`

### Classes
- **Screens**: `FeatureNameScreen` (Composable functions)
- **ViewModels**: `FeatureNameViewModel`
- **Entities**: `FeatureEntity`
- **DAOs**: `FeatureDao`
- **Repositories**: `FeatureRepository` (interface) / `FeatureRepositoryImpl` (implementation)
- **UseCases**: `ActionNameUseCase`

### Packages
- UI-related: `ui.screens`, `ui.components`, `ui.theme`, `ui.navigation`
- Data-related: `data.local.database`, `data.local.datastore`, `data.repository`
- Domain-related: `domain.model`, `domain.repository`, `domain.usecase`
- Utilities: `utils`

## Navigation Structure

The application uses Jetpack Navigation Compose with the following structure:

```
Root Navigation
├── Auth Graph (before login)
│   └── Login Screen
├── Main Graph (after login)
│   ├── Dashboard Screen
│   ├── POS Screen
│   ├── Product Management
│   ├── Inventory Management
│   ├── Sales & Reports
│   ├── Supplier Management
│   ├── Expense Management
│   ├── Employee Management
│   └── Settings
```

## Resources Structure

```
res/
├── values/
│   ├── colors.xml
│   ├── strings.xml
│   ├── dimens.xml
│   └── styles.xml
├── values-night/
│   ├── colors.xml
│   └── styles.xml
├── drawable/
│   └── ic_*.xml (vector drawables)
└── mipmap-*/
    └── ic_launcher.png
```

## Database Relationships

```
User (1) ---- (*) Sale
User (1) ---- (*) StockMovement
User (1) ---- (*) Purchase
User (1) ---- (*) Expense
User (1) ---- (*) Shift

Category (1) ---- (*) Product
Product (1) ---- (*) Sale
Product (1) ---- (*) StockMovement
Product (1) ---- (*) PurchaseItem

Sale (1) ---- (*) SaleItem
SaleItem (*) ---- (1) Product

Supplier (1) ---- (*) Purchase
Purchase (1) ---- (*) PurchaseItem
PurchaseItem (*) ---- (1) Product
```

---

**Last Updated**: 2024-12-13
**Version**: 1.0
