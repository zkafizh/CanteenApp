# Campus Canteen Food Ordering App

A fully working native Android application (Java + SQLite) for ordering food from a campus canteen. Built as a semester project for Mobile Application Development.

## Features

- **Splash screen** on launch with automatic sign-in when "Remember me" is set
- **Login & Register** — register screen implements a form with all 6 required components:
  - Text Input (Full Name, Username, Email)
  - Password input with show/hide toggle and inline validation
  - Spinner (User Role: Student / Staff / Lecturer)
  - Checkbox (Agree to Terms & Conditions)
  - Button (Register)
  - SeekBar (Preferred Spice Level 1–10, defaults to 5)
- **Food menu** with category filter chips, prices, and category-tinted cards (RecyclerView grid)
- **Food detail** with quantity selector, live subtotal, and Add to Cart
- **Shopping cart** with per-item quantity controls, remove action, live total, empty state, and order confirmation
- **Cart badge** on the floating action button showing the number of items
- **Order placement** saved to SQLite in a single transaction
- **Order history** per user, showing ordered items, date, status, and total
- **Profile** screen with initials avatar, user info, spice preference, and confirmed logout
- **Persistent session** — "Remember me" uses SharedPreferences; logout clears the saved session and cart
- **Android 15/16 edge-to-edge support** — system bar insets are applied on every screen

## Requirements Coverage

| Requirement | Implementation |
|-------------|----------------|
| Intent and Activity | 8 Activities; Intents used to switch screens and pass extras (user email, food id) |
| Form with 6 components | `RegisterActivity` + `activity_register.xml` — TextInput, Password, Spinner, Checkbox, Button, SeekBar |
| Database | SQLite via `DatabaseHelper` (users, foods, orders, order_items tables) |
| Workflow & aesthetics | Material Design theme, Toolbar, CardView, FAB, splash screen, consistent colors |

## Tech Stack

- Language: Java
- Database: SQLite (Android `SQLiteOpenHelper`)
- UI: AndroidX AppCompat, Material Components, RecyclerView, CardView
- Build: Android Gradle Plugin 9.0.1, Gradle 9.1.0, JDK 17+ (tested on JDK 25)
- Min SDK: 24 | Target/Compile SDK: 36

## How to Run

1. Open the **`CanteenApp`** folder in **Android Studio** (`File → Open`).
   - Open the folder that contains `settings.gradle.kts` — **not** its parent.
2. Wait for Gradle sync to finish. If prompted to install SDK Platform 36 / Build-Tools 36, accept.
3. Connect an Android device or start an emulator (API 24+).
4. Click **Run** (Shift+F10).

### First-time login
The app seeds the food menu automatically on first install. Register a new account via the Register screen, then log in.

## Troubleshooting

### App shows only "Hello World" / a blank default screen
This means an **old/default app is still installed**, or the wrong folder was opened.
1. In Android Studio: **Build → Clean Project**, then **Build → Rebuild Project**.
2. **Uninstall the app** from the device/emulator (Settings → Apps → Campus Canteen → Uninstall), then Run again.
3. Confirm the launcher screen is `SplashScreenActivity` (it is set in `AndroidManifest.xml`).
4. Make sure you opened the folder containing `settings.gradle.kts`.

### Gradle sync fails / JDK version error
Use Android Studio's bundled JDK (JDK 25 for recent versions). Set it in
**Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK**.
Gradle 9.1.0 + AGP 9.0.1 require JDK 17 or newer.

## GitHub Repository

**https://github.com/zkafizh/MobileAppDev-CanteenApp** (private)

Add your team members (2–3 persons) as collaborators, then include the
repository link in your report.

## Report Submission

See `REPORT_TEMPLATE.md` for the short report structure (screenshots, code explanation, GitHub link).

**Deadline:** 22 Dec 2026, 23:59

## Project Structure

```
app/src/main/java/com/example/canteenapp/
├── BaseActivity.java        # Edge-to-edge window insets and system bar styling
├── DatabaseHelper.java      # SQLite database (users, foods, orders, order_items)
├── Food.java                # Model
├── Order.java               # Model
├── OrderItem.java           # Model used by order history
├── User.java                # Model
├── CartSession.java         # In-memory shopping cart, bound to the signed-in user
├── SessionManager.java      # SharedPreferences "Remember me" session
├── Money.java               # Rupiah formatting helper
├── FoodVisuals.java         # Category colors and emoji
├── SplashScreenActivity.java
├── LoginActivity.java
├── RegisterActivity.java    # Form with all 6 required components
├── MainActivity.java        # Food menu home with category filters and cart badge
├── FoodAdapter.java
├── FoodDetailActivity.java
├── CartActivity.java
├── OrderHistoryActivity.java
└── ProfileActivity.java
```
