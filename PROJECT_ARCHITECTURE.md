# TuckPro Business Manager - Architecture Documentation

## Project Overview
TuckPro Business Manager is a professional Android Point of Sale (POS) and Business Management application designed for small tuckshop businesses. The application provides integrated management of sales, inventory, purchases, expenses, employees, and business performance, all operating completely offline on a single Android device.

## Technology Stack
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Local Database**: Room Database (SQLite)
- **Architecture**: MVVM (Model-View-ViewModel)
- **Dependency Injection**: Hilt
- **Navigation**: Navigation Compose
- **Session Management**: DataStore
- **Background Operations**: WorkManager
- **Asynchronous Programming**: Kotlin Coroutines and Flow
- **Reporting**: PDF and CSV generation
- **Backup/Restore**: Android Storage Access Framework

## Core Application Modules

### 1. Authentication and User Management
- User login with PIN authentication
- User registration (owner only)
- Employee account creation (owner only)
- Secure PIN hashing (SHA-256)
- Session management via DataStore
- User role-based access control

### 2. Dashboard
- Summary cards showing key metrics
- Today's sales summary
- Low-stock product alerts
- Recent transactions
- Quick action buttons

### 3. Point of Sale (POS)
- Product search by name
- Browse products by category
- Add products to cart
- Manage cart quantities
- Calculate totals and subtotals
- Payment method selection (Cash, EcoCash, Other)
- Transaction completion
- Receipt generation
- Transaction history viewing

### 4. Product Management
- Create products with name, description, category
- Set selling prices
- Set cost prices (owner only)
- Manage product categories
- Activate/deactivate products
- Set minimum stock levels for each product

### 5. Inventory Management
- View current stock levels
- Track stock movements
- Apply stock adjustments
- Monitor stock status (In Stock, Low Stock, Out of Stock)
- View stock history

### 6. Stock Purchases
- Record stock purchases from suppliers
- Select existing products
- Enter quantities and purchase prices
- Associate purchases with suppliers
- Automatic inventory increase
- Purchase history tracking

### 7. Low Stock Monitoring
- Configure minimum stock level per product
- Automatic status calculation
- Dashboard alerts for low-stock products
- Dedicated low-stock product screen
- Real-time status updates on sales/purchases

### 8. Sales Management
- View all sales transactions
- Filter sales by date, payment method
- View sales by employee
- Generate sales reports (PDF/CSV)
- Void or reverse transactions (owner only)

### 9. Supplier Management
- Create and maintain supplier information
- Track supplier contact details
- View supplier purchase history

### 10. Expense Management
- Record business expenses
- Categorize expenses
- Track expense history
- Filter expenses by date/category

### 11. Financial Reports
- Daily sales report
- Weekly sales report
- Monthly sales report
- Profit and loss reports
- Cash vs EcoCash breakdown
- Export to PDF/CSV

### 12. Stock Reports
- Stock movement history
- Purchase vs sales analysis
- Stock value reports
- Low-stock inventory reports

### 13. Employee Performance
- View employee sales totals
- Track employee shift records
- Monitor employee activity
- Filter by date range

### 14. Application Settings
- Configure business name and details
- Set default currency
- Configure tax rates
- Set receipt format preferences
- Manage backup schedule

### 15. Backup and Restore
- Create backup snapshots
- Export data to external storage
- Import/restore from backup
- Backup scheduling

## Database Schema

### User Entity
```
- id: Long (Primary Key)
- username: String (Unique)
- pinHash: String
- role: String (OWNER, EMPLOYEE)
- fullName: String
- isActive: Boolean
- createdAt: Long
- lastLogin: Long
```

### Category Entity
```
- id: Long (Primary Key)
- name: String (Unique)
- description: String
- createdAt: Long
```

### Product Entity
```
- id: Long (Primary Key)
- name: String
- description: String
- categoryId: Long (Foreign Key)
- sellingPrice: Double
- costPrice: Double (Owner only)
- minimumStock: Int
- currentStock: Int
- isActive: Boolean
- createdAt: Long
- updatedAt: Long
```

### Supplier Entity
```
- id: Long (Primary Key)
- name: String
- contactPerson: String
- phone: String
- email: String
- address: String
- createdAt: Long
```

### Sale Entity
```
- id: Long (Primary Key)
- userId: Long (Foreign Key)
- totalAmount: Double
- paymentMethod: String (CASH, ECOCASH, OTHER)
- createdAt: Long
- notes: String
- status: String (COMPLETED, REVERSED)
```

### SaleItem Entity
```
- id: Long (Primary Key)
- saleId: Long (Foreign Key)
- productId: Long (Foreign Key)
- quantity: Int
- unitPrice: Double
- subtotal: Double
```

### Purchase Entity
```
- id: Long (Primary Key)
- supplierId: Long (Foreign Key)
- userId: Long (Foreign Key - who recorded the purchase)
- totalAmount: Double
- createdAt: Long
- notes: String
```

### PurchaseItem Entity
```
- id: Long (Primary Key)
- purchaseId: Long (Foreign Key)
- productId: Long (Foreign Key)
- quantity: Int
- unitPrice: Double
- subtotal: Double
```

### StockMovement Entity
```
- id: Long (Primary Key)
- productId: Long (Foreign Key)
- movementType: String (PURCHASE, SALE, ADJUSTMENT)
- quantity: Int (positive for in, negative for out)
- reason: String
- userId: Long (Foreign Key - who made the movement)
- createdAt: Long
- reference: String (saleId, purchaseId, etc)
```

### Expense Entity
```
- id: Long (Primary Key)
- category: String
- amount: Double
- description: String
- userId: Long (Foreign Key)
- createdAt: Long
- notes: String
```

### Shift Entity
```
- id: Long (Primary Key)
- userId: Long (Foreign Key)
- startTime: Long
- endTime: Long
- openingBalance: Double
- closingBalance: Double
- totalSales: Double
- status: String (OPEN, CLOSED)
```

### BusinessSettings Entity
```
- id: Long (Primary Key)
- businessName: String
- businessPhone: String
- businessEmail: String
- currency: String
- taxRate: Double
- receiptHeader: String
- receiptFooter: String
- lastUpdated: Long
```

## User Roles and Permissions

### Owner
**Full Access**
- Dashboard access
- Product management (create, edit, delete, view cost prices)
- Category management
- Stock purchase recording
- Inventory adjustments
- Supplier management
- Expense recording
- Employee account management
- Sales view with cost/profit data
- Financial reports (with profit margins)
- Stock reports
- Employee performance tracking
- Transaction void/reverse
- Data export
- Backup and restore
- Settings configuration

### Employee (Cashier)
**Restricted Access**
- POS access (sales only)
- Product search and browse
- View available stock (selling prices only)
- View low-stock alerts
- Personal sales history
- Shift management (open/close shift)

**Restrictions**
- Cannot view cost prices
- Cannot view profit data
- Cannot record purchases
- Cannot adjust inventory
- Cannot manage users
- Cannot delete products
- Cannot access backup/restore
- Cannot access business settings
- Cannot void transactions

## Security Implementations

### PIN Hashing
- Use SHA-256 algorithm
- Implement salt-based hashing
- Store hashed PINs only (never plain text)

### Session Management
- DataStore for session persistence
- Auto-logout on app restart
- Session timeout configuration

### Access Control
- Role-based permission checking
- Permission enforcement at UI and data layer
- Prevent direct navigation to restricted screens

### Data Integrity
- Room transactions for atomic operations
- Duplicate transaction prevention
- Audit trails on all modifications
- Proper foreign key constraints

### Input Validation
- Validate all user inputs
- Prevent negative quantities
- Prevent overselling (stock validation)
- Validate monetary amounts

## Project Structure (to be created)

```
TuckPro/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── kotlin/com/tuckpro/
│   │   │   │   ├── ui/
│   │   │   │   │   ├── screens/
│   │   │   │   │   ├── components/
│   │   │   │   │   ├── theme/
│   │   │   │   │   └── navigation/
│   │   │   │   ├── data/
│   │   │   │   │   ├── local/
│   │   │   │   │   │   ├── database/
│   │   │   │   │   │   │   ├── entities/
│   │   │   │   │   │   │   ├── daos/
│   │   │   │   │   │   │   └── AppDatabase.kt
│   │   │   │   │   │   └── datastore/
│   │   │   │   │   └── repository/
│   │   │   │   ├── domain/
│   │   │   │   │   ├── model/
│   │   │   │   │   ├── repository/
│   │   │   │   │   └── usecase/
│   │   │   │   ├── viewmodel/
│   │   │   │   ├── utils/
│   │   │   │   ├── TuckProApp.kt
│   │   │   │   └── MainActivity.kt
│   │   │   └── AndroidManifest.xml
│   │   └── test/
│   └── build.gradle.kts
├── build.gradle.kts
└── settings.gradle.kts
```

## Development Phases

### Phase 1: Project Setup & Authentication
- Project initialization with Gradle
- Dependencies configuration
- Database setup and entities
- User authentication and login screen
- Session management

### Phase 2: Core Data Layer
- Repository implementations
- Use cases for business logic
- DataStore setup for session management
- Error handling framework

### Phase 3: Dashboard & Navigation
- Main navigation structure
- Dashboard UI and layout
- Summary cards and metrics
- Bottom navigation (mobile) / Rail navigation (tablet)

### Phase 4: Product & Category Management
- Product CRUD operations
- Category management
- Product list and detail screens

### Phase 5: Point of Sale System
- POS screen design
- Shopping cart logic
- Product search and filtering
- Transaction completion and receipt generation

### Phase 6: Inventory & Stock Management
- Inventory tracking
- Stock movement history
- Low stock monitoring
- Stock adjustment screens

### Phase 7: Purchases & Suppliers
- Supplier management
- Stock purchase recording
- Purchase history

### Phase 8: Sales & Reports
- Sales history viewing
- Report generation (PDF/CSV)
- Financial reports
- Employee performance reports

### Phase 9: Expenses & Additional Features
- Expense management
- Shift management
- Application settings

### Phase 10: Backup & Restore
- Backup implementation
- Restore functionality
- Data export

### Phase 11: Testing & Polish
- Comprehensive testing
- Bug fixes
- Performance optimization
- UI/UX refinements

## Implementation Rules

1. **Never** introduce Firebase, Supabase, or cloud dependencies
2. **Never** implement barcode scanning
3. **Never** store PINs as plain text
4. **Always** use Room transactions for atomic operations
5. **Always** validate user permissions before exposing UI/data
6. **Always** maintain historical records (soft delete where appropriate)
7. **Always** use Kotlin Coroutines for async operations
8. **Always** follow MVVM pattern
9. **Always** use Hilt for dependency injection
10. **Prioritize** offline functionality
11. **Prioritize** data integrity
12. **Prioritize** security

## Offline Functionality Checklist
- ✅ Authentication (local PIN verification)
- ✅ All database operations (Room/SQLite)
- ✅ All report generation (local PDF/CSV)
- ✅ All business logic and calculations
- ✅ Backup and restore (local storage)
- ✅ No internet dependency anywhere

---
Last Updated: 2024-12-13
