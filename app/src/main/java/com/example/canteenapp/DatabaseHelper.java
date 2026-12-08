package com.example.canteenapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "canteen.db";
    private static final int DATABASE_VERSION = 3;

    public static final String STATUS_PENDING = "Pending";
    public static final String STATUS_COMPLETED = "Completed";

    /* ---------- Users ---------- */
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "id";
    public static final String COLUMN_FULL_NAME = "full_name";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_PASSWORD = "password";
    public static final String COLUMN_PASSWORD_HASH = "password_hash";
    public static final String COLUMN_ROLE = "role";
    public static final String COLUMN_SPICE_LEVEL = "spice_level";

    /* ---------- Foods ---------- */
    public static final String TABLE_FOODS = "foods";
    public static final String COLUMN_FOOD_ID = "id";
    public static final String COLUMN_FOOD_NAME = "name";
    public static final String COLUMN_FOOD_DESC = "description";
    public static final String COLUMN_FOOD_PRICE = "price";
    public static final String COLUMN_FOOD_CATEGORY = "category";

    /* ---------- Orders ---------- */
    public static final String TABLE_ORDERS = "orders";
    public static final String COLUMN_ORDER_ID = "id";
    public static final String COLUMN_ORDER_USER_ID = "user_id";
    public static final String COLUMN_ORDER_TOTAL = "total";
    public static final String COLUMN_ORDER_STATUS = "status";
    public static final String COLUMN_ORDER_DATE = "date";
    public static final String COLUMN_ORDER_NOTES = "notes";

    /* ---------- Order Items ---------- */
    public static final String TABLE_ORDER_ITEMS = "order_items";
    public static final String COLUMN_ITEM_ID = "id";
    public static final String COLUMN_ITEM_ORDER_ID = "order_id";
    public static final String COLUMN_ITEM_FOOD_ID = "food_id";
    public static final String COLUMN_ITEM_QUANTITY = "quantity";
    public static final String COLUMN_ITEM_PRICE = "price";

    /* ---------- Cart Items ---------- */
    public static final String TABLE_CART_ITEMS = "cart_items";
    public static final String COLUMN_CART_ID = "id";
    public static final String COLUMN_CART_USER_ID = "user_id";
    public static final String COLUMN_CART_FOOD_ID = "food_id";
    public static final String COLUMN_CART_QUANTITY = "quantity";

    public DatabaseHelper(Context context) {
        this(context, DATABASE_NAME);
    }

    /** Allows tests to use an isolated database file. */
    DatabaseHelper(Context context, String databaseName) {
        super(context, databaseName, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_FULL_NAME + " TEXT,"
                + COLUMN_USERNAME + " TEXT,"
                + COLUMN_EMAIL + " TEXT UNIQUE,"
                + COLUMN_PASSWORD + " TEXT,"
                + COLUMN_PASSWORD_HASH + " TEXT,"
                + COLUMN_ROLE + " TEXT,"
                + COLUMN_SPICE_LEVEL + " INTEGER" + ")");

        db.execSQL("CREATE TABLE " + TABLE_FOODS + "("
                + COLUMN_FOOD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_FOOD_NAME + " TEXT,"
                + COLUMN_FOOD_DESC + " TEXT,"
                + COLUMN_FOOD_PRICE + " REAL,"
                + COLUMN_FOOD_CATEGORY + " TEXT" + ")");

        db.execSQL("CREATE TABLE " + TABLE_ORDERS + "("
                + COLUMN_ORDER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_ORDER_USER_ID + " INTEGER,"
                + COLUMN_ORDER_TOTAL + " REAL,"
                + COLUMN_ORDER_STATUS + " TEXT,"
                + COLUMN_ORDER_DATE + " TEXT,"
                + COLUMN_ORDER_NOTES + " TEXT" + ")");

        db.execSQL("CREATE TABLE " + TABLE_ORDER_ITEMS + "("
                + COLUMN_ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_ITEM_ORDER_ID + " INTEGER,"
                + COLUMN_ITEM_FOOD_ID + " INTEGER,"
                + COLUMN_ITEM_QUANTITY + " INTEGER,"
                + COLUMN_ITEM_PRICE + " REAL" + ")");

        createCartTable(db);
        createIndexes(db);
        seedFoods(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE " + TABLE_USERS
                    + " ADD COLUMN " + COLUMN_PASSWORD_HASH + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_ORDERS
                    + " ADD COLUMN " + COLUMN_ORDER_NOTES + " TEXT");
            createCartTable(db);
            createIndexes(db);
            migrateLegacyPasswords(db);
        }
    }

    private void createCartTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_CART_ITEMS + "("
                + COLUMN_CART_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_CART_USER_ID + " INTEGER NOT NULL,"
                + COLUMN_CART_FOOD_ID + " INTEGER NOT NULL,"
                + COLUMN_CART_QUANTITY + " INTEGER NOT NULL"
                + " CHECK(" + COLUMN_CART_QUANTITY + " >= 1 AND "
                + COLUMN_CART_QUANTITY + " <= " + CartItem.MAX_QUANTITY + "),"
                + " UNIQUE(" + COLUMN_CART_USER_ID + ", " + COLUMN_CART_FOOD_ID + "),"
                + " FOREIGN KEY(" + COLUMN_CART_USER_ID + ") REFERENCES "
                + TABLE_USERS + "(" + COLUMN_USER_ID + ") ON DELETE CASCADE,"
                + " FOREIGN KEY(" + COLUMN_CART_FOOD_ID + ") REFERENCES "
                + TABLE_FOODS + "(" + COLUMN_FOOD_ID + ") ON DELETE CASCADE)");
    }

    private void createIndexes(SQLiteDatabase db) {
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_orders_user ON "
                + TABLE_ORDERS + "(" + COLUMN_ORDER_USER_ID + ")");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_order_items_order ON "
                + TABLE_ORDER_ITEMS + "(" + COLUMN_ITEM_ORDER_ID + ")");
    }

    private void migrateLegacyPasswords(SQLiteDatabase db) {
        List<Long> userIds = new ArrayList<>();
        List<String> hashes = new ArrayList<>();

        Cursor cursor = db.rawQuery("SELECT " + COLUMN_USER_ID + ", " + COLUMN_PASSWORD
                + " FROM " + TABLE_USERS
                + " WHERE " + COLUMN_PASSWORD + " IS NOT NULL"
                + " AND " + COLUMN_PASSWORD_HASH + " IS NULL", null);
        try {
            while (cursor.moveToNext()) {
                String plain = cursor.getString(1);
                if (plain == null) continue;
                try {
                    hashes.add(PasswordUtils.hash(plain));
                    userIds.add(cursor.getLong(0));
                } catch (RuntimeException ignored) {
                    // Leave the account for the lazy upgrade path in checkUser().
                }
            }
        } finally {
            cursor.close();
        }

        for (int i = 0; i < userIds.size(); i++) {
            ContentValues values = new ContentValues();
            values.put(COLUMN_PASSWORD_HASH, hashes.get(i));
            values.putNull(COLUMN_PASSWORD);
            db.update(TABLE_USERS, values, COLUMN_USER_ID + "=?",
                    new String[]{String.valueOf(userIds.get(i))});
        }
    }

    private void seedFoods(SQLiteDatabase db) {
        if (countRows(db, TABLE_FOODS) > 0) {
            return;
        }
        ContentValues values = new ContentValues();
        Object[][] foods = {
                {"Nasi Goreng", "Fried rice with egg and chicken", 15000.0, "Rice"},
                {"Mie Ayam", "Chicken noodle soup with veggies", 12000.0, "Noodle"},
                {"Sate Ayam", "Grilled chicken skewers with peanut sauce", 20000.0, "Snack"},
                {"Nasi Uduk", "Coconut rice with side dishes", 14000.0, "Rice"},
                {"Bakso", "Beef meatball soup with noodles", 13000.0, "Noodle"},
                {"Es Teh Manis", "Sweetened iced tea", 5000.0, "Drink"},
                {"Es Jeruk", "Fresh orange ice", 6000.0, "Drink"},
                {"Gado-Gado", "Mixed vegetables with peanut dressing", 16000.0, "Snack"}
        };
        for (Object[] food : foods) {
            values.put(COLUMN_FOOD_NAME, (String) food[0]);
            values.put(COLUMN_FOOD_DESC, (String) food[1]);
            values.put(COLUMN_FOOD_PRICE, (Double) food[2]);
            values.put(COLUMN_FOOD_CATEGORY, (String) food[3]);
            db.insert(TABLE_FOODS, null, values);
            values.clear();
        }
    }

    private int countRows(SQLiteDatabase db, String table) {
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + table, null);
        try {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        } finally {
            cursor.close();
        }
    }

    /* ---------- User operations ---------- */
    public long registerUser(String fullName, String username, String email, String password,
                             String role, int spiceLevel) {
        String passwordHash;
        try {
            passwordHash = PasswordUtils.hash(password);
        } catch (RuntimeException e) {
            return -1;
        }

        ContentValues values = new ContentValues();
        values.put(COLUMN_FULL_NAME, fullName);
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_EMAIL, email);
        values.putNull(COLUMN_PASSWORD);
        values.put(COLUMN_PASSWORD_HASH, passwordHash);
        values.put(COLUMN_ROLE, role);
        values.put(COLUMN_SPICE_LEVEL, spiceLevel);
        return getWritableDatabase().insert(TABLE_USERS, null, values);
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COLUMN_PASSWORD_HASH + ", "
                        + COLUMN_PASSWORD + " FROM " + TABLE_USERS
                        + " WHERE " + COLUMN_EMAIL + "=?",
                new String[]{email});
        String hash = null;
        String legacyPassword = null;
        try {
            if (cursor.moveToFirst()) {
                hash = cursor.isNull(0) ? null : cursor.getString(0);
                legacyPassword = cursor.isNull(1) ? null : cursor.getString(1);
            } else {
                return false;
            }
        } finally {
            cursor.close();
        }

        if (hash != null && PasswordUtils.verify(password, hash)) {
            return true;
        }
        if (legacyPassword != null && MessageDigest.isEqual(
                legacyPassword.getBytes(StandardCharsets.UTF_8),
                password.getBytes(StandardCharsets.UTF_8))) {
            upgradeLegacyPassword(email, password);
            return true;
        }
        return false;
    }

    private void upgradeLegacyPassword(String email, String password) {
        try {
            ContentValues values = new ContentValues();
            values.put(COLUMN_PASSWORD_HASH, PasswordUtils.hash(password));
            values.putNull(COLUMN_PASSWORD);
            getWritableDatabase().update(TABLE_USERS, values,
                    COLUMN_EMAIL + "=?", new String[]{email});
        } catch (RuntimeException ignored) {
            // The legacy password remains usable; retry on the next login.
        }
    }

    public boolean emailExists(String email) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT 1 FROM " + TABLE_USERS
                        + " WHERE " + COLUMN_EMAIL + "=?",
                new String[]{email});
        try {
            return cursor.moveToFirst();
        } finally {
            cursor.close();
        }
    }

    public String getUserRole(String email) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COLUMN_ROLE + " FROM " + TABLE_USERS
                        + " WHERE " + COLUMN_EMAIL + "=?",
                new String[]{email});
        try {
            return cursor.moveToFirst() ? cursor.getString(0) : null;
        } finally {
            cursor.close();
        }
    }

    public int getUserId(String email) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COLUMN_USER_ID + " FROM " + TABLE_USERS
                        + " WHERE " + COLUMN_EMAIL + "=?",
                new String[]{email});
        try {
            return cursor.moveToFirst() ? cursor.getInt(0) : -1;
        } finally {
            cursor.close();
        }
    }

    /** Returns the user's full name (the users.full_name column). */
    public String getFullName(String email) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COLUMN_FULL_NAME + " FROM " + TABLE_USERS
                        + " WHERE " + COLUMN_EMAIL + "=?",
                new String[]{email});
        try {
            return cursor.moveToFirst() ? cursor.getString(0) : null;
        } finally {
            cursor.close();
        }
    }

    public int getSpiceLevel(String email) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COLUMN_SPICE_LEVEL + " FROM " + TABLE_USERS
                        + " WHERE " + COLUMN_EMAIL + "=?",
                new String[]{email});
        try {
            return cursor.moveToFirst() ? cursor.getInt(0) : 5;
        } finally {
            cursor.close();
        }
    }

    /* ---------- Food operations ---------- */
    public List<Food> getAllFoods() {
        List<Food> foods = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COLUMN_FOOD_ID + ", "
                + COLUMN_FOOD_NAME + ", " + COLUMN_FOOD_DESC + ", "
                + COLUMN_FOOD_PRICE + ", " + COLUMN_FOOD_CATEGORY
                + " FROM " + TABLE_FOODS + " ORDER BY " + COLUMN_FOOD_ID, null);
        try {
            while (cursor.moveToNext()) {
                foods.add(new Food(cursor.getInt(0), cursor.getString(1),
                        cursor.getString(2), cursor.getDouble(3), cursor.getString(4)));
            }
        } finally {
            cursor.close();
        }
        return foods;
    }

    public Food getFoodById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COLUMN_FOOD_ID + ", "
                        + COLUMN_FOOD_NAME + ", " + COLUMN_FOOD_DESC + ", "
                        + COLUMN_FOOD_PRICE + ", " + COLUMN_FOOD_CATEGORY
                        + " FROM " + TABLE_FOODS + " WHERE " + COLUMN_FOOD_ID + "=?",
                new String[]{String.valueOf(id)});
        try {
            if (cursor.moveToFirst()) {
                return new Food(cursor.getInt(0), cursor.getString(1),
                        cursor.getString(2), cursor.getDouble(3), cursor.getString(4));
            }
            return null;
        } finally {
            cursor.close();
        }
    }

    /* ---------- Cart operations ---------- */
    public List<CartItem> getCartItems(int userId) {
        return getCartItems(getReadableDatabase(), userId);
    }

    private List<CartItem> getCartItems(SQLiteDatabase db, int userId) {
        List<CartItem> items = new ArrayList<>();
        Cursor cursor = db.rawQuery("SELECT c." + COLUMN_CART_FOOD_ID + ", f."
                        + COLUMN_FOOD_NAME + ", f." + COLUMN_FOOD_PRICE + ", c."
                        + COLUMN_CART_QUANTITY
                        + " FROM " + TABLE_CART_ITEMS + " c"
                        + " JOIN " + TABLE_FOODS + " f ON f." + COLUMN_FOOD_ID
                        + " = c." + COLUMN_CART_FOOD_ID
                        + " WHERE c." + COLUMN_CART_USER_ID + "=?"
                        + " ORDER BY c." + COLUMN_CART_ID,
                new String[]{String.valueOf(userId)});
        try {
            while (cursor.moveToNext()) {
                items.add(new CartItem(cursor.getInt(0), cursor.getString(1),
                        cursor.getDouble(2), cursor.getInt(3)));
            }
        } finally {
            cursor.close();
        }
        return items;
    }

    public boolean addToCart(int userId, int foodId, int quantity) {
        int amount = Math.max(1, Math.min(CartItem.MAX_QUANTITY, quantity));
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            int current = 0;
            Cursor cursor = db.rawQuery("SELECT " + COLUMN_CART_QUANTITY
                            + " FROM " + TABLE_CART_ITEMS
                            + " WHERE " + COLUMN_CART_USER_ID + "=? AND "
                            + COLUMN_CART_FOOD_ID + "=?",
                    new String[]{String.valueOf(userId), String.valueOf(foodId)});
            try {
                if (cursor.moveToFirst()) {
                    current = cursor.getInt(0);
                }
            } finally {
                cursor.close();
            }

            ContentValues values = new ContentValues();
            values.put(COLUMN_CART_QUANTITY,
                    Math.min(CartItem.MAX_QUANTITY, current + amount));
            if (current > 0) {
                db.update(TABLE_CART_ITEMS, values,
                        COLUMN_CART_USER_ID + "=? AND " + COLUMN_CART_FOOD_ID + "=?",
                        new String[]{String.valueOf(userId), String.valueOf(foodId)});
            } else {
                values.put(COLUMN_CART_USER_ID, userId);
                values.put(COLUMN_CART_FOOD_ID, foodId);
                db.insertOrThrow(TABLE_CART_ITEMS, null, values);
            }
            db.setTransactionSuccessful();
            return true;
        } catch (RuntimeException e) {
            return false;
        } finally {
            db.endTransaction();
        }
    }

    public boolean updateCartQuantity(int userId, int foodId, int quantity) {
        if (quantity <= 0) {
            removeCartItem(userId, foodId);
            return true;
        }
        int amount = Math.min(CartItem.MAX_QUANTITY, quantity);
        ContentValues values = new ContentValues();
        values.put(COLUMN_CART_QUANTITY, amount);
        return getWritableDatabase().update(TABLE_CART_ITEMS, values,
                COLUMN_CART_USER_ID + "=? AND " + COLUMN_CART_FOOD_ID + "=?",
                new String[]{String.valueOf(userId), String.valueOf(foodId)}) > 0;
    }

    public void removeCartItem(int userId, int foodId) {
        getWritableDatabase().delete(TABLE_CART_ITEMS,
                COLUMN_CART_USER_ID + "=? AND " + COLUMN_CART_FOOD_ID + "=?",
                new String[]{String.valueOf(userId), String.valueOf(foodId)});
    }

    public void clearCart(int userId) {
        getWritableDatabase().delete(TABLE_CART_ITEMS,
                COLUMN_CART_USER_ID + "=?", new String[]{String.valueOf(userId)});
    }

    public int getCartQuantityTotal(int userId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COALESCE(SUM(" + COLUMN_CART_QUANTITY
                        + "), 0) FROM " + TABLE_CART_ITEMS
                        + " WHERE " + COLUMN_CART_USER_ID + "=?",
                new String[]{String.valueOf(userId)});
        try {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        } finally {
            cursor.close();
        }
    }

    public double getCartTotal(int userId) {
        double total = 0;
        for (CartItem item : getCartItems(userId)) {
            total += item.getSubtotal();
        }
        return total;
    }

    /* ---------- Order operations ---------- */
    /**
     * Moves the user's database cart into an order in one transaction. The
     * cart is cleared only when the order and all order items were inserted.
     */
    public long placeOrderFromCart(int userId, String status, String date, String notes) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            List<CartItem> items = getCartItems(db, userId);
            if (items.isEmpty()) {
                return -1;
            }

            double total = 0;
            for (CartItem item : items) {
                total += item.getSubtotal();
            }

            ContentValues order = new ContentValues();
            order.put(COLUMN_ORDER_USER_ID, userId);
            order.put(COLUMN_ORDER_TOTAL, total);
            order.put(COLUMN_ORDER_STATUS, status);
            order.put(COLUMN_ORDER_DATE, date);
            if (notes == null) {
                order.putNull(COLUMN_ORDER_NOTES);
            } else {
                order.put(COLUMN_ORDER_NOTES, notes);
            }
            long orderId = db.insertOrThrow(TABLE_ORDERS, null, order);

            for (CartItem item : items) {
                ContentValues line = new ContentValues();
                line.put(COLUMN_ITEM_ORDER_ID, orderId);
                line.put(COLUMN_ITEM_FOOD_ID, item.getFoodId());
                line.put(COLUMN_ITEM_QUANTITY, item.getQuantity());
                line.put(COLUMN_ITEM_PRICE, item.getPrice());
                db.insertOrThrow(TABLE_ORDER_ITEMS, null, line);
            }

            db.delete(TABLE_CART_ITEMS, COLUMN_CART_USER_ID + "=?",
                    new String[]{String.valueOf(userId)});
            db.setTransactionSuccessful();
            return orderId;
        } catch (RuntimeException e) {
            return -1;
        } finally {
            db.endTransaction();
        }
    }

    public List<OrderItem> getOrderItems(int orderId) {
        List<OrderItem> items = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT oi." + COLUMN_ITEM_QUANTITY + ", oi."
                        + COLUMN_ITEM_PRICE + ", f." + COLUMN_FOOD_NAME
                        + " FROM " + TABLE_ORDER_ITEMS + " oi"
                        + " LEFT JOIN " + TABLE_FOODS + " f ON f." + COLUMN_FOOD_ID
                        + " = oi." + COLUMN_ITEM_FOOD_ID
                        + " WHERE oi." + COLUMN_ITEM_ORDER_ID + "=?"
                        + " ORDER BY oi." + COLUMN_ITEM_ID + " ASC",
                new String[]{String.valueOf(orderId)});
        try {
            while (cursor.moveToNext()) {
                items.add(new OrderItem(cursor.getString(2), cursor.getInt(0),
                        cursor.getDouble(1)));
            }
        } finally {
            cursor.close();
        }
        return items;
    }

    public List<Order> getOrdersByUser(int userId) {
        List<Order> orders = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COLUMN_ORDER_ID + ", "
                        + COLUMN_ORDER_USER_ID + ", " + COLUMN_ORDER_TOTAL + ", "
                        + COLUMN_ORDER_STATUS + ", " + COLUMN_ORDER_DATE + ", "
                        + COLUMN_ORDER_NOTES
                        + " FROM " + TABLE_ORDERS
                        + " WHERE " + COLUMN_ORDER_USER_ID + "=?"
                        + " ORDER BY " + COLUMN_ORDER_ID + " DESC",
                new String[]{String.valueOf(userId)});
        try {
            while (cursor.moveToNext()) {
                orders.add(new Order(cursor.getInt(0), cursor.getInt(1),
                        cursor.getDouble(2), cursor.getString(3), cursor.getString(4),
                        cursor.getString(5)));
            }
        } finally {
            cursor.close();
        }
        return orders;
    }

    public boolean updateOrderStatus(int orderId, int userId, String status) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_ORDER_STATUS, status);
        return getWritableDatabase().update(TABLE_ORDERS, values,
                COLUMN_ORDER_ID + "=? AND " + COLUMN_ORDER_USER_ID + "=?",
                new String[]{String.valueOf(orderId), String.valueOf(userId)}) > 0;
    }

    public static String currentDateTime() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                .format(new Date());
    }
}
