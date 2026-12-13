# TuckPro Business Manager

A professional Android Point of Sale (POS) and Business Management application for small tuckshop businesses.

## Overview

TuckPro Business Manager is a comprehensive, offline-first Android application designed to simplify daily business operations. It provides integrated management of sales, inventory, purchases, expenses, employees, and business performance, all running completely offline on a single Android device.

### Key Features

- **Multi-user Support**: Separate accounts for Business Owner and Employee (Cashier)
- **Point of Sale System**: Fast, intuitive transaction processing
- **Inventory Management**: Track stock levels with low-stock alerts
- **Stock Purchases**: Record purchases and automatically update inventory
- **Financial Reports**: Daily, weekly, and monthly sales reports
- **Employee Management**: Track employee sales and performance
- **Expense Tracking**: Categorized expense recording
- **Data Backup**: Local backup and restore functionality
- **100% Offline**: No internet connection required

## Target Users

- **Business Owner**: Full system access, management, and reporting
- **Employee (Cashier)**: POS access, sales recording, shift management

## Technology Stack

| Technology | Purpose |
|-----------|---------|
| **Kotlin** | Programming Language |
| **Jetpack Compose** | Modern UI Framework |
| **Room Database** | Local Data Persistence (SQLite) |
| **MVVM** | Architecture Pattern |
| **Hilt** | Dependency Injection |
| **Jetpack Navigation** | Screen Navigation |
| **DataStore** | Session & Preference Management |
| **Kotlin Coroutines & Flow** | Asynchronous Programming |
| **WorkManager** | Background Tasks |
| **PDF/CSV** | Report Generation |

## Project Structure

```
TuckPro Business Manager/
├── PROJECT_ARCHITECTURE.md      # Complete architecture documentation
├── PROJECT_PROGRESS.md          # Development progress tracking
├── README.md                    # This file
└── app/                         # Android application module (to be created)
```

## Getting Started

### Prerequisites
- Android Studio 2022.1 or later
- Kotlin 1.8.0 or later
- Gradle 7.4 or later
- Android SDK 33 (API level 33) or later
- Minimum target: Android 8.0 (API level 26)

### Setup Instructions

1. Open the project in Android Studio
2. Wait for Gradle sync to complete
3. Connect an Android device or start an emulator
4. Run the application

### Build & Run

```bash
# Build the application
./gradlew build

# Run on emulator/device
./gradlew installDebug

# Run tests
./gradlew test
```

## Development Phases

The project is developed in 11 sequential phases:

1. **Project Setup & Authentication** - Initial setup, login screen, PIN authentication
2. **Core Data Layer** - Repositories, use cases, error handling
3. **Dashboard & Navigation** - Main UI structure and navigation
4. **Product & Category Management** - Product CRUD operations
5. **Point of Sale System** - Transaction processing
6. **Inventory & Stock Management** - Stock tracking and alerts
7. **Purchases & Suppliers** - Purchase recording
8. **Sales & Reports** - Sales viewing and report generation
9. **Expenses & Additional Features** - Expense tracking
10. **Backup & Restore** - Data backup functionality
11. **Testing & Polish** - Final testing and optimization

## Documentation

### Key Documents

- **PROJECT_ARCHITECTURE.md**: Complete technical architecture, database schema, and implementation rules
- **PROJECT_PROGRESS.md**: Development progress, completed tasks, and upcoming work
- **README.md**: This file - project overview and setup instructions

### Code Documentation

All code will follow these documentation standards:

- **KDoc comments** for all public classes and functions
- **Inline comments** for complex logic
- **Type annotations** for all function parameters and returns

## Important Requirements

### Security
- ✅ PIN-based authentication (never plain text)
- ✅ Role-based access control
- ✅ Session management
- ✅ Input validation
- ✅ Audit trails on modifications

### Data Integrity
- ✅ Atomic transactions (Room database)
- ✅ Duplicate transaction prevention
- ✅ Historical record maintenance
- ✅ Foreign key constraints

### Offline Functionality
- ✅ 100% offline operation
- ✅ No internet connection required
- ✅ All data stored locally
- ✅ Local backup/restore only

### UI/UX
- ✅ Modern, professional design
- ✅ Responsive layouts (mobile and tablet)
- ✅ Clear navigation
- ✅ Intuitive workflows

## User Roles

### Owner
- Full system access
- Dashboard with complete metrics
- Product management
- Financial reports with profit margins
- Employee management
- Settings and backup/restore

### Employee (Cashier)
- POS access only
- Record sales transactions
- View available stock
- Personal sales history
- Shift management

## Core Modules

1. **Authentication** - User login and session management
2. **Dashboard** - Business overview and key metrics
3. **Point of Sale** - Transaction processing
4. **Products** - Product and category management
5. **Inventory** - Stock tracking and movements
6. **Purchases** - Stock purchase recording
7. **Low Stock Alerts** - Stock level monitoring
8. **Sales** - Sales history and reporting
9. **Suppliers** - Supplier management
10. **Expenses** - Expense tracking
11. **Reports** - Financial and stock reports
12. **Employee Performance** - Employee metrics
13. **Settings** - Application configuration
14. **Backup/Restore** - Data backup functionality

## Database Entities

The application uses Room Database with the following entities:

- `User` - Application users
- `Category` - Product categories
- `Product` - Product information
- `Supplier` - Supplier details
- `Sale` - Sales transactions
- `SaleItem` - Individual items in a sale
- `Purchase` - Stock purchases
- `PurchaseItem` - Items in a purchase
- `StockMovement` - History of all stock changes
- `Expense` - Business expenses
- `Shift` - Employee shift records
- `BusinessSettings` - Application settings

See PROJECT_ARCHITECTURE.md for complete schema details.

## Development Guidelines

### Code Standards
- Follow Kotlin naming conventions
- Use type-safe approaches
- Implement proper error handling
- Write clear, maintainable code
- Add appropriate logging

### Architecture
- Strict MVVM pattern adherence
- Dependency injection via Hilt
- Repository pattern for data access
- Use cases for business logic
- Flow for reactive data streams

### Testing
- Unit tests for business logic
- Integration tests for database operations
- UI tests for critical flows

### No Third-Party Services
- ❌ Firebase (or any cloud service)
- ❌ Supabase
- ❌ Cloud databases
- ❌ Online authentication
- ❌ External APIs
- ❌ Barcode scanning

## Support & Maintenance

### Troubleshooting

**Gradle Sync Issues**
- Clear gradle cache: `./gradlew clean`
- Invalidate Android Studio cache: File > Invalidate Caches

**Database Issues**
- Clear app data and reinstall
- Check database migration scripts

**UI Issues**
- Clear compose cache
- Recompile the application

## Contributing & Development Workflow

1. Update PROJECT_PROGRESS.md with current work
2. Create feature branches for major features
3. Keep commits focused and well-documented
4. Test locally before marking tasks complete
5. Update documentation after completing phases

## License

This project is proprietary software for TuckPro Business Manager.

## Contact & Support

For questions about project architecture or development, refer to PROJECT_ARCHITECTURE.md and PROJECT_PROGRESS.md.

---

**Last Updated**: 2024-12-13
**Current Phase**: Project Initialization
**Version**: 0.1.0 (In Development)
