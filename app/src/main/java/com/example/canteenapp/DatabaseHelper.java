package com.example.canteenapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "canteen.db";
    private static final int DATABASE_VERSION = 2;
    public static final String STATUS_PENDING = "Pending";

    /* ---------- Users ---------- */
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "id";
    public static final String COLUMN_FULL_NAME = "full_name";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_PASSWORD = "password";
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

    /* ---------- Order Items ---------- */
    public static final String TABLE_ORDER_ITEMS = "order_items";
    public static final String COLUMN_ITEM_ID = "id";
    public static final String COLUMN_ITEM_ORDER_ID = "order_id";
    public static final String COLUMN_ITEM_FOOD_ID = "food_id";
    public static final String COLUMN_ITEM_QUANTITY = "quantity";
    public static final String COLUMN_ITEM_PRICE = "price";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_FULL_NAME + " TEXT,"
                + COLUMN_USERNAME + " TEXT,"
                + COLUMN_EMAIL + " TEXT UNIQUE,"
                + COLUMN_PASSWORD + " TEXT,"
                + COLUMN_ROLE + " TEXT,"
                + COLUMN_SPICE_LEVEL + " INTEGER" + ")";
        db.execSQL(CREATE_USERS);

        String CREATE_FOODS = "CREATE TABLE " + TABLE_FOODS + "("
                + COLUMN_FOOD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_FOOD_NAME + " TEXT,"
                + COLUMN_FOOD_DESC + " TEXT,"
                + COLUMN_FOOD_PRICE + " REAL,"
                + COLUMN_FOOD_CATEGORY + " TEXT" + ")";
        db.execSQL(CREATE_FOODS);

        String CREATE_ORDERS = "CREATE TABLE " + TABLE_ORDERS + "("
                + COLUMN_ORDER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_ORDER_USER_ID + " INTEGER,"
                + COLUMN_ORDER_TOTAL + " REAL,"
                + COLUMN_ORDER_STATUS + " TEXT,"
                + COLUMN_ORDER_DATE + " TEXT" + ")";
        db.execSQL(CREATE_ORDERS);

        String CREATE_ORDER_ITEMS = "CREATE TABLE " + TABLE_ORDER_ITEMS + "("
                + COLUMN_ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_ITEM_ORDER_ID + " INTEGER,"
                + COLUMN_ITEM_FOOD_ID + " INTEGER,"
                + COLUMN_ITEM_QUANTITY + " INTEGER,"
                + COLUMN_ITEM_PRICE + " REAL" + ")";
        db.execSQL(CREATE_ORDER_ITEMS);

        seedFoods(db);
    }

    private void seedFoods(SQLiteDatabase db) {
        ContentValues cv = new ContentValues();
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
        for (Object[] f : foods) {
            cv.put(COLUMN_FOOD_NAME, (String) f[0]);
            cv.put(COLUMN_FOOD_DESC, (String) f[1]);
            cv.put(COLUMN_FOOD_PRICE, (Double) f[2]);
            cv.put(COLUMN_FOOD_CATEGORY, (String) f[3]);
            db.insert(TABLE_FOODS, null, cv);
            cv.clear();
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FOODS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDER_ITEMS);
        onCreate(db);
    }

    public void resetDatabase() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FOODS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDER_ITEMS);
        onCreate(db);
    }

    /* ---------- User operations ---------- */
    public long registerUser(String fullName, String username, String email, String password,
                             String role, int spiceLevel) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_FULL_NAME, fullName);
        cv.put(COLUMN_USERNAME, username);
        cv.put(COLUMN_EMAIL, email);
        cv.put(COLUMN_PASSWORD, password);
        cv.put(COLUMN_ROLE, role);
        cv.put(COLUMN_SPICE_LEVEL, spiceLevel);
        return db.insert(TABLE_USERS, null, cv);
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_USERS
                        + " WHERE " + COLUMN_EMAIL + "=? AND " + COLUMN_PASSWORD + "=?",
                new String[]{email, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public boolean emailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT 1 FROM " + TABLE_USERS + " WHERE " + COLUMN_EMAIL + "=?",
                new String[]{email});
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    public String getUserRole(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COLUMN_ROLE + " FROM " + TABLE_USERS
                        + " WHERE " + COLUMN_EMAIL + "=?",
                new String[]{email});
        String role = null;
        if (cursor.moveToFirst()) role = cursor.getString(0);
        cursor.close();
        return role;
    }

    public int getUserId(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COLUMN_USER_ID + " FROM " + TABLE_USERS
                        + " WHERE " + COLUMN_EMAIL + "=?",
                new String[]{email});
        int id = -1;
        if (cursor.moveToFirst()) id = cursor.getInt(0);
        cursor.close();
        return id;
    }

    public String getUsername(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COLUMN_FULL_NAME + " FROM " + TABLE_USERS
                        + " WHERE " + COLUMN_EMAIL + "=?",
                new String[]{email});
        String name = null;
        if (cursor.moveToFirst()) name = cursor.getString(0);
        cursor.close();
        return name;
    }

    public int getSpiceLevel(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COLUMN_SPICE_LEVEL + " FROM " + TABLE_USERS
                        + " WHERE " + COLUMN_EMAIL + "=?",
                new String[]{email});
        int level = 5;
        if (cursor.moveToFirst()) level = cursor.getInt(0);
        cursor.close();
        return level;
    }

    /* ---------- Food operations ---------- */
    public List<Food> getAllFoods() {
        List<Food> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_FOODS, null);
        if (cursor.moveToFirst()) {
            do {
                list.add(new Food(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getDouble(3),
                        cursor.getString(4)
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public Food getFoodById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_FOODS + " WHERE " + COLUMN_FOOD_ID + "=?",
                new String[]{String.valueOf(id)});
        Food food = null;
        if (cursor.moveToFirst()) {
            food = new Food(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getDouble(3),
                    cursor.getString(4)
            );
        }
        cursor.close();
        return food;
    }

    /* ---------- Order operations ---------- */
    /**
     * Saves an order and all of its items in one transaction. Returns the new
     * order id, or -1 if anything failed.
     */
    public long placeOrderWithItems(int userId, double total, String status, String date,
                                    List<CartSession.CartItem> items) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues order = new ContentValues();
            order.put(COLUMN_ORDER_USER_ID, userId);
            order.put(COLUMN_ORDER_TOTAL, total);
            order.put(COLUMN_ORDER_STATUS, status);
            order.put(COLUMN_ORDER_DATE, date);
            long orderId = db.insertOrThrow(TABLE_ORDERS, null, order);

            for (CartSession.CartItem item : items) {
                ContentValues line = new ContentValues();
                line.put(COLUMN_ITEM_ORDER_ID, orderId);
                line.put(COLUMN_ITEM_FOOD_ID, item.foodId);
                line.put(COLUMN_ITEM_QUANTITY, item.quantity);
                line.put(COLUMN_ITEM_PRICE, item.price);
                db.insertOrThrow(TABLE_ORDER_ITEMS, null, line);
            }

            db.setTransactionSuccessful();
            return orderId;
        } catch (Exception e) {
            return -1;
        } finally {
            db.endTransaction();
        }
    }

    public List<OrderItem> getOrderItems(int orderId) {
        List<OrderItem> items = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT oi." + COLUMN_ITEM_QUANTITY + ", oi." + COLUMN_ITEM_PRICE
                        + ", f." + COLUMN_FOOD_NAME
                        + " FROM " + TABLE_ORDER_ITEMS + " oi"
                        + " LEFT JOIN " + TABLE_FOODS + " f"
                        + " ON f." + COLUMN_FOOD_ID + " = oi." + COLUMN_ITEM_FOOD_ID
                        + " WHERE oi." + COLUMN_ITEM_ORDER_ID + " = ?"
                        + " ORDER BY oi." + COLUMN_ITEM_ID + " ASC",
                new String[]{String.valueOf(orderId)});
        if (cursor.moveToFirst()) {
            do {
                String name = cursor.getString(2);
                items.add(new OrderItem(
                        name,
                        cursor.getInt(0),
                        cursor.getDouble(1)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return items;
    }

    public List<Order> getOrdersByUser(int userId) {
        List<Order> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_ORDERS
                        + " WHERE " + COLUMN_ORDER_USER_ID + "=? "
                        + "ORDER BY " + COLUMN_ORDER_ID + " DESC",
                new String[]{String.valueOf(userId)});
        if (cursor.moveToFirst()) {
            do {
                list.add(new Order(
                        cursor.getInt(0),
                        cursor.getInt(1),
                        cursor.getDouble(2),
                        cursor.getString(3),
                        cursor.getString(4)
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public static String currentDateTime() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                .format(new Date());
    }
}
