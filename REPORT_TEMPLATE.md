# Mobile App Development Project Report
## Campus Canteen Food Ordering Application

**Semester:** 20261  
**Subject:** Mobile Application Development  
**Study Program:** Informatics / Information Systems  
**Deadline:** 22 Dec 2026, 23:59  
**Team Members (2–3):**  
1. ______________________ (NIM: __________)  
2. ______________________ (NIM: __________)  
3. ______________________ (NIM: __________)  

**GitHub Repository:** https://github.com/YOURUSERNAME/REPO_NAME  

---

## 1. Application Overview

**App Name:** Campus Canteen Food Ordering  
**Real-world concept:** A digital canteen ordering system that lets students and staff browse the canteen menu, add items to a cart, place orders, and view order history — all from an Android phone.

**Main screens:**
1. Splash Screen
2. Login
3. Register (form)
4. Main Menu (food listing)
5. Food Detail
6. Cart
7. Order History
8. Profile

---

## 2. Requirement Fulfillment

| No. | Requirement | How It Is Implemented | Screenshot |
|-----|-------------|----------------------|------------|
| 1 | Intent and Activity | 8 Activities created. `Intent` used to navigate between screens (e.g., Login → Main, Main → Food Detail, Main → Cart). Data such as user email and food ID passed via intent extras. | ![screenshot] |
| 2 | Form with 6 components | `RegisterActivity` / `activity_register.xml` contains: <br>a. Text Input (Full Name, Username, Email)<br>b. Password input<br>c. Spinner (User Role)<br>d. Checkbox (Agree to Terms)<br>e. Button (Register)<br>f. SeekBar (Spice Level 1–10) | ![screenshot] |
| 3 | Database (SQLite) | `DatabaseHelper` extends `SQLiteOpenHelper`. Tables: `users`, `foods` (pre-seeded), `orders`, `order_items`. Supports registration, login, food browsing, order placement, and order history. | ![screenshot] |
| 4 | Workflow & aesthetics | Splash screen, Material Design theme, Toolbar, CardView grid, FloatingActionButton, consistent color palette, toast feedback. | ![screenshot] |

---

## 3. Database Design (SQLite)

**Table: users**
- id (INTEGER PK AUTOINCREMENT)
- username (TEXT)
- email (TEXT UNIQUE)
- password (TEXT)
- role (TEXT)
- spice_level (INTEGER)

**Table: foods**
- id (INTEGER PK AUTOINCREMENT)
- name (TEXT)
- description (TEXT)
- price (REAL)
- category (TEXT)

**Table: orders**
- id (INTEGER PK AUTOINCREMENT)
- user_id (INTEGER)
- total (REAL)
- status (TEXT)
- date (TEXT)

**Table: order_items**
- id (INTEGER PK AUTOINCREMENT)
- order_id (INTEGER)
- food_id (INTEGER)
- quantity (INTEGER)
- price (REAL)

---

## 4. Source Code Explanation

### DatabaseHelper.java
Handles all SQLite operations: creating tables on first run, seeding the food menu, user registration/login, inserting orders and order items, and retrieving orders by user.

### RegisterActivity.java
Implements the mandatory form. Validates that all fields are filled and the terms checkbox is checked before saving the user to SQLite.

### MainActivity.java
Displays the food menu in a 2-column RecyclerView grid. Uses Intents to open Food Detail (passing food ID), Cart, Order History, and Profile.

### CartActivity.java
Shows items added to the cart, computes the total, and on checkout writes the order and order items to SQLite, then clears the cart.

### FoodAdapter.java
Binds food data to each card item in the menu grid; handles click events to open Food Detail via Intent.

### Other Activities
- `LoginActivity` — authenticates against SQLite, passes user data via Intent to Main.
- `FoodDetailActivity` — shows food details, quantity selector, Add to Cart.
- `OrderHistoryActivity` — lists the logged-in user's past orders.
- `ProfileActivity` — shows user info and logout.

---

## 5. Screenshots

Insert screenshots here (at least one per screen):

1. **Splash Screen:** ![splash]  
2. **Login Screen:** ![login]  
3. **Register Screen (form with 6 components):** ![register]  
4. **Main Menu (food listing):** ![main]  
5. **Food Detail:** ![detail]  
6. **Cart & Checkout:** ![cart]  
7. **Order History:** ![orders]  
8. **Profile:** ![profile]

---

## 6. GitHub Link

Repository: https://github.com/YOURUSERNAME/REPO_NAME  
Instructions: Source code is uploaded to GitHub. Team members added as collaborators.

---

## 7. Conclusion

The application successfully fulfills all project requirements: Intents & Activities, a complete 6-component form, SQLite database storage, and a clean workflow with Material Design aesthetics. The app solves a real campus need: digital canteen food ordering.
