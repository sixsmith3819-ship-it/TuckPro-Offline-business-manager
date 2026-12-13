# TuckPro Business Manager - Quick Start Guide

## Welcome!

This is TuckPro Business Manager, a professional Android POS and Business Management application for small tuckshop businesses.

## Quick Navigation

### For Understanding the Project
1. **Start Here**: Read `README.md` for a 5-minute project overview
2. **Architecture**: Read `PROJECT_ARCHITECTURE.md` for technical details and database schema
3. **Development Plan**: Read `DEVELOPMENT_PLAN.md` for phase-by-phase breakdown
4. **Project Structure**: Read `STRUCTURE.md` for directory layout and file organization

### For Current Progress
- Check `PROJECT_PROGRESS.md` regularly to see what's been completed and what's next

### For Development
- Reference `STRUCTURE.md` when creating new files
- Follow the naming conventions in `STRUCTURE.md`
- Remember to update `PROJECT_PROGRESS.md` after completing tasks

## Key Facts

- ✅ **100% Offline**: No internet connection required
- ✅ **Two Users**: Owner and Employee (Cashier)
- ✅ **Professional POS**: Fast transaction processing
- ✅ **Full Inventory**: Stock tracking with low-stock alerts
- ✅ **Reporting**: Financial and stock reports
- ✅ **Mobile & Tablet**: Responsive layouts
- ✅ **Data Security**: PIN-based authentication, role-based access

## Technology Stack (at a glance)

```
Language:        Kotlin
UI:              Jetpack Compose
Database:        Room (SQLite)
Architecture:    MVVM
Dependency Inj:  Hilt
Navigation:      Navigation Compose
Session:         DataStore
Async:           Coroutines & Flow
Reports:         PDF & CSV
Backup:          Storage Access Framework
```

## Core Modules

1. **Authentication** - PIN login, session management
2. **Dashboard** - Business overview, key metrics
3. **Point of Sale** - Transaction processing
4. **Products** - Product and category management
5. **Inventory** - Stock tracking and alerts
6. **Purchases** - Stock purchase recording
7. **Sales & Reports** - Sales history and reporting
8. **Supplier** - Supplier management
9. **Expenses** - Expense tracking
10. **Employees** - Employee management (Owner only)
11. **Settings** - Configuration
12. **Backup/Restore** - Data backup

## Development Phases

```
Phase 1:  Project Setup & Authentication
Phase 2:  Core Data Layer
Phase 3:  Dashboard & Navigation
Phase 4:  Product & Category Management
Phase 5:  Point of Sale System
Phase 6:  Inventory & Stock Management
Phase 7:  Purchases & Suppliers
Phase 8:  Sales & Reports
Phase 9:  Expenses & Additional Features
Phase 10: Backup & Restore
Phase 11: Testing & Polish
```

## Important Requirements

### Must NOT Do
- ❌ No Firebase or cloud services
- ❌ No Supabase
- ❌ No barcode scanning
- ❌ No internet dependency
- ❌ No external APIs
- ❌ Plain text PINs

### Must Do
- ✅ Kotlin language
- ✅ Jetpack Compose UI
- ✅ Room database
- ✅ MVVM architecture
- ✅ Hilt dependency injection
- ✅ Atomic database transactions
- ✅ Role-based access control
- ✅ Proper error handling

## Database Entities

```
Core:              User, Category, Product
Transactions:      Sale, SaleItem, Purchase, PurchaseItem
Inventory:         StockMovement
Management:        Supplier, Expense, Shift
Configuration:     BusinessSettings
```

## User Roles

### Owner (Full Access)
- All features
- Financial reports with profit
- Product management
- Employee management
- Settings and backup

### Employee (Restricted Access)
- POS only
- Sales recording
- Product search
- Personal sales history
- Shift management

## Naming Conventions

| Item | Convention | Example |
|------|-----------|---------|
| Screen | FeatureNameScreen | `LoginScreen.kt` |
| ViewModel | FeatureNameViewModel | `ProductViewModel.kt` |
| Entity | FeatureEntity | `UserEntity.kt` |
| DAO | FeatureDao | `ProductDao.kt` |
| Repository | FeatureRepository | `ProductRepository.kt` |
| UseCase | ActionNameUseCase | `LoginUseCase.kt` |
| Component | DescriptiveComponent | `ProductCard.kt` |

## Code Style Guidelines

- Use Kotlin style guide
- Implement comprehensive error handling
- Write KDoc comments for public APIs
- Follow MVVM pattern strictly
- Use Hilt for all dependency injection
- Use Coroutines for async operations
- Validate all user inputs
- Test critical functionality

## Common Commands

```bash
# Build the application
./gradlew build

# Run tests
./gradlew test

# Run Android instrumented tests
./gradlew connectedAndroidTest

# Clean build
./gradlew clean

# Install debug APK
./gradlew installDebug

# Run lint checks
./gradlew lint
```

## File Locations

| What | Where |
|------|-------|
| Screens | `app/src/main/kotlin/com/tuckpro/ui/screens/` |
| ViewModels | `app/src/main/kotlin/com/tuckpro/viewmodel/` |
| Database | `app/src/main/kotlin/com/tuckpro/data/local/database/` |
| Repository | `app/src/main/kotlin/com/tuckpro/data/repository/` |
| Domain Models | `app/src/main/kotlin/com/tuckpro/domain/model/` |
| Use Cases | `app/src/main/kotlin/com/tuckpro/domain/usecase/` |
| Components | `app/src/main/kotlin/com/tuckpro/ui/components/` |
| Theme | `app/src/main/kotlin/com/tuckpro/ui/theme/` |
| Utils | `app/src/main/kotlin/com/tuckpro/utils/` |

## Database Schema (Quick Reference)

### User
```
id (PK), username, pinHash, role, fullName, isActive, createdAt, lastLogin
```

### Product
```
id (PK), name, categoryId (FK), sellingPrice, costPrice, minimumStock, 
currentStock, isActive, createdAt, updatedAt
```

### Sale
```
id (PK), userId (FK), totalAmount, paymentMethod, createdAt, notes, status
```

### Purchase
```
id (PK), supplierId (FK), userId (FK), totalAmount, createdAt, notes
```

### Supplier
```
id (PK), name, contactPerson, phone, email, address, createdAt
```

### StockMovement
```
id (PK), productId (FK), movementType, quantity, reason, userId (FK), 
createdAt, reference
```

## Checklist for New Features

Before implementing a new feature:
- [ ] Is it in the requirements?
- [ ] Does it fit the current phase?
- [ ] Update PROJECT_PROGRESS.md
- [ ] Create feature branch
- [ ] Follow naming conventions
- [ ] Write tests
- [ ] Handle errors properly
- [ ] Update documentation

After completing a feature:
- [ ] All tests pass
- [ ] No compilation errors
- [ ] Update PROJECT_PROGRESS.md
- [ ] Update relevant documentation
- [ ] Code review (if applicable)

## Important Decisions Already Made

1. **100% Offline**: No cloud, no APIs, all local
2. **No Barcode Scanning**: Manual product entry only
3. **PIN-Based Auth**: Not username/password
4. **SQLite/Room**: For local data storage
5. **MVVM**: For architectural consistency
6. **Kotlin Only**: No Java mixing
7. **Compose**: No XML layouts
8. **Hilt**: For all dependency injection

## Common Gotchas

- ❌ Don't add Firebase or any cloud service
- ❌ Don't store PINs as plain text
- ❌ Don't forget to use transactions for multi-table operations
- ❌ Don't forget to check user permissions before showing UI
- ❌ Don't use hardcoded strings (use string resources)
- ❌ Don't forget to handle Coroutines properly

## Documentation Files

| File | Purpose |
|------|---------|
| README.md | Project overview and setup |
| PROJECT_ARCHITECTURE.md | Complete technical architecture |
| PROJECT_PROGRESS.md | Development progress tracking |
| DEVELOPMENT_PLAN.md | Phase-by-phase plan |
| STRUCTURE.md | Directory and file structure |
| QUICK_START.md | This file - quick reference |

## Quick Links to Key Sections

- **Architecture Overview**: See `PROJECT_ARCHITECTURE.md` section: "Database Schema"
- **Development Plan**: See `DEVELOPMENT_PLAN.md` section: "Phase 1-11"
- **Project Structure**: See `STRUCTURE.md` section: "Directory Tree"
- **User Roles**: See `PROJECT_ARCHITECTURE.md` section: "User Roles and Permissions"
- **Implementation Rules**: See `PROJECT_ARCHITECTURE.md` section: "Implementation Rules"

## Need Help?

1. **Understanding the Architecture?** → Read `PROJECT_ARCHITECTURE.md`
2. **Stuck on a Feature?** → Check the phase in `DEVELOPMENT_PLAN.md`
3. **Need File Structure?** → Reference `STRUCTURE.md`
4. **What to Work on Next?** → Check `PROJECT_PROGRESS.md`
5. **How to Name Things?** → See "Naming Conventions" in `STRUCTURE.md`

## Ready to Code?

The project is ready for Phase 1 implementation. When you're ready to start:

1. Create the Android project structure
2. Configure build.gradle.kts with all dependencies
3. Set up Room database
4. Create database entities
5. Implement PIN hashing
6. Create login screen
7. Implement session management

Good luck! 🚀

---

**Last Updated**: 2024-12-13
**Version**: 1.0
