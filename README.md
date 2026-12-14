# Campus Canteen

A native Android food-ordering application for a campus canteen. The app is written in Java and uses a local SQLite database. It was developed as a Mobile Application Development course project for Semester 20261.

**Team:** Muhammad Azka Hafizh ([redacted]), Maulana Dzikri ([redacted]), Shofiyah ([redacted])  
**Class:** MIT - 2 2025  
**Repository:** https://github.com/zkafizh/CanteenApp

## Problem Addressed

Campus canteen queues are slow when customers order at the counter. This project demonstrates a simple Android workflow for browsing a menu, checking item details, building a cart, placing an order, and reviewing order history. The application is a local academic prototype: it does not connect to a real canteen or vendor system.

## Features

- Splash screen with optional automatic sign-in after using **Remember me**.
- Registration form with all six required components: text input, password input, spinner, checkbox, button, and SeekBar.
- Login with email/password validation and a password visibility toggle.
- PBKDF2 password hashing (salted, per-user) with a non-destructive migration for older plaintext passwords.
- Food menu with category filters, prices, and a two-column card grid.
- Food detail screen with quantity controls and a live subtotal.
- Persistent, per-user shopping cart stored in SQLite.
- Quantity validation (1-99), duplicate protection, item removal, and live totals.
- Checkout confirmation and transactional order placement.
- Order history with ordered items, local status, spice preparation note, and **Mark as received** action.
- Profile screen with full name, email, role, and spice preference.
- Edge-to-edge layout handling for Android 15+ and a compact layout verified on a 360 x 640 dp screen.

## Technology Stack

| Component | Version / Choice |
|-----------|------------------|
| Language | Java 17 source/target compatibility |
| UI | AndroidX AppCompat, Material Components, RecyclerView |
| Database | SQLite via `SQLiteOpenHelper` |
| Build | Android Gradle Plugin 9.5.3, Gradle 9.6.0 |
| JDK | JDK 25 for Android Studio 2026.2.2; Java source/target 17 |
| Android SDK | compileSdk/targetSdk 37, Build-Tools 37.0.0, minSdk 24 |

No online service, external database, or web framework is used.

## Requirements

- Android Studio 2026.2.2 (verified installed version) with JDK 25.
- Android SDK Platform 37 and Build-Tools 37.0.0.
- Gradle 9.6.0 through the included Gradle Wrapper.
- An Android device or emulator running Android 7.0 (API 24) or newer.

## Application Workflow

1. The app opens on a splash screen, then opens Login unless a remembered session exists.
2. A new user registers with name, username, email, password, role, terms agreement, and spice preference.
3. The user signs in and lands on the canteen menu.
4. Category chips filter the menu; selecting a card opens Food Detail.
5. The user chooses a quantity and adds the item to a persistent cart.
6. The cart can be edited or cleared item by item; total and item count update immediately.
7. Checkout writes the order and order items in one transaction and clears only that user's cart.
8. Order History shows local order details. **Mark as received** changes a Pending order to Completed in the local database.
9. Profile shows account and spice-preference data; Logout clears the remembered session but keeps the user's cart for the next login.

## Mandatory Course Requirements

| Requirement | Implementation |
|-------------|----------------|
| Intent and Activity | Eight activities: Splash, Login, Register, Main, Food Detail, Cart, Order History, Profile. User email and food IDs are passed with Intent extras. |
| Form with six components | `RegisterActivity` / `activity_register.xml`: text inputs, password input, role Spinner, terms Checkbox, Register Button, and spice SeekBar. |
| SQLite database | `DatabaseHelper` stores users, foods, orders, order items, and cart items. |
| Functional workflow | Register → Login → Menu → Detail → Cart → Checkout → Order History → Profile. |
| UI design | Material components, consistent green/orange palette, cards, chips, toolbars, and edge-to-edge system bar handling. |

## Database Overview

The database version is **3**. The upgrade from the previous version is versioned and non-destructive:

- Adds `users.password_hash`.
- Adds `orders.notes`.
- Creates `cart_items`.
- Migrates legacy plaintext passwords to PBKDF2 hashes.
- Preserves existing users, orders, and order items.

| Table | Purpose | Key Columns |
|-------|---------|-------------|
| `users` | Accounts | `id`, `full_name`, `username`, `email` (unique), `password` (legacy nullable), `password_hash`, `role`, `spice_level` |
| `foods` | Seeded menu | `id`, `name`, `description`, `price`, `category` |
| `orders` | Placed orders | `id`, `user_id`, `total`, `status`, `date`, `notes` |
| `order_items` | Order lines | `id`, `order_id`, `food_id`, `quantity`, `price` |
| `cart_items` | Persistent carts | `id`, `user_id`, `food_id`, `quantity`, unique (`user_id`, `food_id`) |

`cart_items` uses declared foreign keys and a quantity CHECK constraint. Foreign keys are enabled with `PRAGMA foreign_keys=ON`. The legacy `orders.user_id`, `order_items.order_id`, and `order_items.food_id` relationships are logical and maintained by application code.

### Password Security

- New passwords are stored as PBKDF2-HMAC-SHA256 hashes with 120,000 iterations, a random 16-byte salt, and a 256-bit derived key.
- The implementation falls back to PBKDF2-HMAC-SHA1 only on Android versions where SHA-256 PBKDF2 is unavailable.
- Existing plaintext passwords are hashed during the database upgrade and the legacy column is cleared. Accounts are not deleted.
- No password value is written to logs.

## Installation and Running

1. Open the `CanteenApp` folder in Android Studio. Open the folder containing `settings.gradle.kts`.
2. Allow Gradle sync to download Gradle 9.6.0 and resolve the AndroidX dependencies.
3. Use a device or emulator running Android 7.0 (API 24) or newer. The application was verified on an Android API 37 emulator.
4. Run the `app` configuration.
5. On first launch, register a demo account and sign in. The food menu is seeded automatically.

### Build and Test Commands

```bash
./gradlew clean :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
./gradlew :app:connectedDebugAndroidTest
```

### Verified toolchain

The final source builds from a clean Gradle extraction with Android Studio 2026.2.2 (AI-262.10968.63.2622.16840690), Android SDK Platform 37, Build-Tools 37.0.0, Android Gradle Plugin 9.5.3, Gradle 9.6.0, and JDK 25.

## Current Limitations

- The application is a local prototype. **No order is transmitted to a real canteen, vendor, or payment system.**
- Order status is a local simulation: Pending and Completed are changed manually through the app. There is no real kitchen workflow or real-time tracking.
- Data is stored on the device only. Uninstalling the app or clearing app data removes accounts and orders.
- The project uses a single local database; there is no server synchronization, multi-device support, or account recovery.
- Passwords are hashed with PBKDF2; this is appropriate for the course scope but the app is not presented as production-grade authentication.
- Legacy database accounts are migrated when the database is upgraded. The legacy `password` column remains in the schema for compatibility but is cleared after successful migration.

## Project Structure

```
app/src/main/java/com/example/canteenapp/
├── BaseActivity.java          # Edge-to-edge insets and system bar handling
├── DatabaseHelper.java        # SQLite schema, migrations, carts, orders, password checks
├── PasswordUtils.java         # PBKDF2 hashing and verification
├── SessionManager.java        # Remember Me / last-email preferences
├── CartItem.java              # Cart model
├── Food.java                  # Menu model
├── Order.java                 # Order model
├── OrderItem.java             # Order-line model
├── Money.java                 # Rupiah formatting
├── FoodVisuals.java           # Category colors and emoji
├── SplashScreenActivity.java
├── LoginActivity.java
├── RegisterActivity.java
├── MainActivity.java
├── FoodAdapter.java
├── FoodDetailActivity.java
├── CartActivity.java
├── OrderHistoryActivity.java
└── ProfileActivity.java
```

## Screenshots and Report

- Screenshots: `docs/screenshots/`
- Report source: `PROJECT_REPORT.md`
- Editable report: `docs/CanteenApp_Project_Report.docx`
- Public project report: [`docs/CanteenApp_Public_Report.pdf`](docs/CanteenApp_Public_Report.pdf)

## Academic Integrity

This repository is coursework for the Mobile Application Development project. Do not submit it as your own work.

## Repository

https://github.com/zkafizh/CanteenApp
