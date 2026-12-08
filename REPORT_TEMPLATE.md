# Mobile Application Development Project Report

## Campus Canteen Food Ordering Application

**Semester:** 20261  
**Subject:** Mobile Application Development  
**Study Program:** Informatics / Information Systems  
**Class:** MIT - 2 2025  
**Deadline:** 22 December 2026, 23:59

**Team Members**

| Name | Student ID |
|------|------------|
| Muhammad Azka Hafizh | [redacted] |
| Maulana Dzikri | [redacted] |
| Shofiyah | [redacted] |

**GitHub Repository:** https://github.com/zkafizh/MobileAppDev-CanteenApp

---

## 1. Application Overview

**App name:** Campus Canteen Food Ordering

Campus Canteen is a native Android application that demonstrates a complete food-ordering workflow for a campus canteen. Students and staff can create an account, browse a seeded menu, filter food categories, inspect item details, maintain a shopping cart, place an order, and review order history.

The project addresses the practical problem of slow counter ordering by letting a user prepare an order on a phone before reaching the canteen. It is an academic prototype: the application stores all data locally in SQLite and does not connect to a real vendor, kitchen, payment system, or online service.

**Main screens:**

1. Splash Screen
2. Login
3. Register
4. Canteen Menu
5. Food Detail
6. Shopping Cart
7. Order History
8. Profile

---

## 2. Features and Application Workflow

### Features

- Splash screen and optional remembered login.
- Registration with all six mandatory form components.
- Email/password validation and password visibility toggle.
- Salted PBKDF2 password hashing with a non-destructive database migration.
- Seeded food menu with category filter chips.
- Food detail with quantity selector and live subtotal.
- Persistent SQLite cart, one cart per user.
- Cart quantity limits, duplicate prevention, removal, and live totals.
- Transactional checkout that clears only the current user's cart after a successful order.
- Order history with items, totals, spice preparation note, and local status.
- Profile with account role and spice preference.
- Edge-to-edge support for Android 15+ and a compact layout tested at 360 x 640 dp.

### Workflow

1. The app starts at the splash screen.
2. A new user registers with name, username, email, password, role, terms agreement, and spice level.
3. Login validates the password against a PBKDF2 hash.
4. The menu shows seeded foods in a two-column grid.
5. Category chips filter the grid.
6. Food Detail shows the item, price, description, quantity controls, and subtotal.
7. Add to Cart writes the item to the user's `cart_items` rows in SQLite.
8. The cart loads from SQLite, so it survives app restarts.
9. Checkout saves the order and order items in one transaction, then clears the user's cart.
10. Order History shows the order and its preparation note.
11. **Mark as received** changes the local status from Pending to Completed.
12. Profile displays the saved role and spice preference; Logout clears the remembered session.

---

## 3. Mandatory Requirement Implementation

| No. | Requirement | Implementation | Screenshot |
|-----|-------------|------------------|------------|
| 1 | Intent and Activity | Eight activities; Intent extras pass `USER_EMAIL`, `USER_NAME`, `USER_ROLE`, and `EXTRA_FOOD_ID`. | Login, Menu, Food Detail |
| 2 | Form with six components | `RegisterActivity` and `activity_register.xml` contain: (a) text inputs, (b) password input, (c) role Spinner, (d) terms Checkbox, (e) Register Button, (f) spice SeekBar. | `03-register.png` |
| 3 | SQLite database | `DatabaseHelper` creates users, foods, orders, order_items, and cart_items; version 3 includes non-destructive migration. | Report Section 4 |
| 4 | Functional workflow | Registration, login, menu browsing, cart, checkout, order history, profile, and logout are all wired end to end. | All screenshots |
| 5 | UI design | Material cards, chips, toolbars, floating action button, consistent green/orange palette, and system bar insets. | All screenshots |

The Terms and Conditions checkbox is mandatory. A separate **Read Terms and Conditions** link opens a functional local dialog without replacing the checkbox validation.

---

## 4. SQLite Database Schema and Relationships

### Version and Migration

The database schema version is **3**. The previous version used plaintext passwords, had no cart table, and had no order notes. The upgrade:

1. Adds `users.password_hash`.
2. Adds `orders.notes`.
3. Creates `cart_items` with a unique user/food pair and foreign keys.
4. Hashes every legacy password and clears the plaintext column.
5. Keeps all existing users, orders, order items, and foods.
6. Adds indexes for order lookup.

No destructive table drops are used during upgrade.

### Tables

| Table | Columns | Notes |
|-------|---------|-------|
| `users` | `id` INTEGER PK, `full_name` TEXT, `username` TEXT, `email` TEXT UNIQUE, `password` TEXT, `password_hash` TEXT, `role` TEXT, `spice_level` INTEGER | `password` is a legacy nullable column; new registrations write only `password_hash`. |
| `foods` | `id` INTEGER PK, `name` TEXT, `description` TEXT, `price` REAL, `category` TEXT | Seeded with eight food items on first creation. |
| `orders` | `id` INTEGER PK, `user_id` INTEGER, `total` REAL, `status` TEXT, `date` TEXT, `notes` TEXT | `notes` stores the spice preparation note for new orders. |
| `order_items` | `id` INTEGER PK, `order_id` INTEGER, `food_id` INTEGER, `quantity` INTEGER, `price` REAL | One row per ordered food line. |
| `cart_items` | `id` INTEGER PK, `user_id` INTEGER, `food_id` INTEGER, `quantity` INTEGER | UNIQUE (`user_id`, `food_id`); CHECK quantity 1-99; foreign keys to users and foods with ON DELETE CASCADE. |

### Relationships

- One user has many orders (`orders.user_id`).
- One order has many order items (`order_items.order_id`).
- One food can appear in many order items (`order_items.food_id`).
- One user has many cart rows (`cart_items.user_id`); each food appears at most once per user.
- One food can appear in many users' carts (`cart_items.food_id`).
- `cart_items` declares foreign keys. The older orders/order_items relationships are logical and enforced by the application; they remain compatible with the existing database.

Foreign-key enforcement is enabled in `DatabaseHelper.onConfigure()`.

---

## 5. Source Code Explanation

### `PasswordUtils.java`

Implements PBKDF2 password hashing with a per-user random salt. The encoded value includes the algorithm tag, iteration count, salt, and derived key, so it can be verified later even if parameters change. Verification uses `MessageDigest.isEqual`, and the code never logs a password.

### `DatabaseHelper.java`

Owns the SQLite schema and versioned migrations. It provides:

- Registration and password verification.
- Full-name, role, email, and spice-preference lookups.
- Food listing and detail lookup.
- Persistent cart operations (`addToCart`, `updateCartQuantity`, `removeCartItem`, `getCartItems`).
- Transactional checkout (`placeOrderFromCart`) that inserts the order and lines and clears the user's cart only on success.
- Order history, order items, and local status updates.

All user input is passed through bound parameters.

### `SessionManager.java`

Stores the last email and the optional remembered email in SharedPreferences. Logout removes the remembered session but keeps the user's cart in SQLite.

### Activities

- `SplashScreenActivity` routes to Login or Main when a remembered account still exists.
- `LoginActivity` validates email/password and passes the user identity through Intent extras.
- `RegisterActivity` contains the six mandatory components, duplicate-email validation, terms dialog, and role/spice capture.
- `MainActivity` loads the menu, applies category filters, updates the cart badge from SQLite, and opens detail, cart, orders, and profile screens.
- `FoodDetailActivity` shows meal details, enforces quantity limits, and adds the item to the persistent cart.
- `CartActivity` loads the user's cart from SQLite, edits quantities, removes items, and performs checkout.
- `OrderHistoryActivity` shows order cards, item subtotals, the spice note, a local-status notice, and the **Mark as received** action.
- `ProfileActivity` displays the stored full name, email, role, and spice level.
- `BaseActivity` applies edge-to-edge window insets and keeps content clear of system bars and the keyboard.

---

## 6. Application Screenshots

All screenshots below were captured from the application running on an Android 37 emulator.

### 6.1 Splash Screen

![Splash screen](docs/screenshots/01-splash.png)

### 6.2 Login Screen

![Login screen](docs/screenshots/02-login.png)

### 6.3 Register Screen (six mandatory components)

![Register screen](docs/screenshots/03-register.png)

The **Read Terms and Conditions** link opens a local dialog:

![Terms and Conditions dialog](docs/screenshots/09-terms.png)

### 6.4 Canteen Menu

![Canteen menu](docs/screenshots/04-menu.png)

### 6.5 Food Detail

![Food detail](docs/screenshots/05-detail.png)

### 6.6 Shopping Cart

![Shopping cart](docs/screenshots/06-cart.png)

### 6.7 Order History

![Order history](docs/screenshots/07-orders.png)

The notice at the top states that the order status is a local demo and that no real canteen system is connected.

### 6.8 Profile

![Profile](docs/screenshots/08-profile.png)

---

## 7. Testing Results

### Automated Tests

| Test suite | Tests | Result |
|------------|-------|--------|
| `PasswordUtilsTest` (JVM unit test) | 3 | Passed: hash/verify, wrong-password rejection, unique salts, malformed hash rejection |
| `DatabaseHelperTest` (instrumentation) | 4 | Passed: registration and hashed login, persistent and isolated carts, checkout and order status, version 2 to 3 migration |
| `./gradlew clean :app:assembleDebug` | Build | Successful |
| `./gradlew :app:lintDebug` | Android Lint | 0 errors, 7 advisory warnings |
| `./gradlew :app:testDebugUnitTest` | Unit tests | 3/3 passed |
| `./gradlew :app:connectedDebugAndroidTest` | Instrumentation | 4/4 passed on API 37 emulator |

The remaining lint warnings are advisory: the intentionally retained custom splash screen (course requirement), a suggested Gradle wrapper update, two nested-weight layout notices, and three small-list `notifyDataSetChanged` notices.

### Database Migration Verification

A real version-2 database containing 3 users, 2 orders, and 3 order items was migrated by launching the new application:

| Check | Result |
|-------|--------|
| Database version | 3 |
| Users preserved | 3 |
| Orders preserved | 2 |
| Order items preserved | 3 |
| Plaintext passwords remaining | 0 |
| PBKDF2 hashes | 3 |
| `cart_items` table created | Yes |
| `orders.notes` column created | Yes |
| Existing account login | Successful with the original password |

### Manual Testing

| Test | Result |
|------|--------|
| Registration with all six components | Passed |
| Empty, short, and invalid email/password validation | Passed |
| Duplicate email shows inline error | Passed |
| Terms dialog opens and closes | Passed |
| Login with wrong password shows error | Passed |
| Login with correct password | Passed |
| Remember Me survives app restart | Passed |
| Role and SeekBar values persist and appear in Profile | Passed (Staff + 8/10 demo account) |
| Category filtering | Passed (Drink filter showed only drinks) |
| Add, quantity edit, and remove cart items | Passed |
| Cart survives app restart and is isolated per account | Passed |
| Subtotal and total calculations | Passed (Rp 35,000 cart total) |
| Checkout, SQLite persistence, and order history | Passed |
| Mark as received changes local status to Completed | Passed |
| Account isolation after logout/login | Passed |
| Small-screen layout at 360 x 640 dp | Login and registration checked; fields remained reachable and scrolled |
| Edge-to-edge system bars and keyboard insets | Verified in screenshots and manual login testing |

No test was marked passed unless it was executed.

---

## 8. GitHub Repository

**Repository:** https://github.com/zkafizh/MobileAppDev-CanteenApp

The repository contains the source code, Gradle files, Android resources, tests, screenshots, README, and this report. Build outputs and local machine files are excluded by `.gitignore`.

---

## 9. Conclusion and Limitations

The application satisfies the project requirements: it uses eight Activities and Intents, includes a registration form with all six mandatory components, stores data in SQLite, implements the complete ordering workflow, and maintains a consistent Material Design interface.

The final implementation also strengthens the original project with salted PBKDF2 password storage, non-destructive database migration, persistent per-user carts, transactional checkout, simpler order status simulation, and clear local-only documentation.

**Limitations:**

- This is a local academic prototype. It does not send orders to a real canteen, vendor, kitchen, payment provider, or online service.
- Order status is simulated locally (Pending/Completed). It is not real-time kitchen tracking.
- Data is stored on the device only; uninstalling the app or clearing app data removes accounts and orders.
- There is no server synchronization, multi-device support, account recovery, or production-grade authentication service.
- Legacy databases keep the nullable `password` column for upgrade compatibility; it is cleared after successful password migration.
