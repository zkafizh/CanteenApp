package com.example.canteenapp;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class DatabaseHelperTest {

    private static final String TEST_DB = "test-canteen.db";
    private static final String MIGRATION_DB = "migration-canteen.db";

    private Context context;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        context.deleteDatabase(TEST_DB);
        context.deleteDatabase(MIGRATION_DB);
    }

    @After
    public void tearDown() {
        context.deleteDatabase(TEST_DB);
        context.deleteDatabase(MIGRATION_DB);
    }

    @Test
    public void registrationHashesPasswordAndLoginWorks() {
        DatabaseHelper db = new DatabaseHelper(context, TEST_DB);

        long userId = db.registerUser("Test Student", "tester",
                "test@example.com", "secret123", "Lecturer", 7);
        assertTrue(userId > 0);
        assertTrue(db.checkUser("test@example.com", "secret123"));
        assertFalse(db.checkUser("test@example.com", "wrong-password"));
        assertEquals("Test Student", db.getFullName("test@example.com"));
        assertEquals("Lecturer", db.getUserRole("test@example.com"));
        assertEquals(7, db.getSpiceLevel("test@example.com"));

        Cursor cursor = db.getReadableDatabase().rawQuery(
                "SELECT password, password_hash FROM users WHERE email=?",
                new String[]{"test@example.com"});
        try {
            assertTrue(cursor.moveToFirst());
            assertTrue(cursor.isNull(0));
            String hash = cursor.getString(1);
            assertNotNull(hash);
            assertTrue(hash.startsWith("pbkdf2$"));
        } finally {
            cursor.close();
            db.close();
        }
    }

    @Test
    public void cartIsPersistentAndSeparatedByUser() {
        DatabaseHelper db = new DatabaseHelper(context, TEST_DB);
        long userOne = db.registerUser("First User", "first",
                "first@example.com", "secret123", "Student", 5);
        long userTwo = db.registerUser("Second User", "second",
                "second@example.com", "secret123", "Staff", 2);
        int foodId = db.getAllFoods().get(0).getId();

        assertTrue(db.addToCart((int) userOne, foodId, 2));
        assertTrue(db.addToCart((int) userOne, foodId, 1));
        List<CartItem> firstCart = db.getCartItems((int) userOne);
        assertEquals(1, firstCart.size());
        assertEquals(3, firstCart.get(0).getQuantity());
        assertEquals(45000.0, db.getCartTotal((int) userOne), 0.001);
        assertTrue(db.getCartItems((int) userTwo).isEmpty());

        assertTrue(db.addToCart((int) userOne, foodId, 500));
        assertEquals(CartItem.MAX_QUANTITY,
                db.getCartItems((int) userOne).get(0).getQuantity());
        assertTrue(db.updateCartQuantity((int) userOne, foodId, 0));
        assertTrue(db.getCartItems((int) userOne).isEmpty());
        db.close();
    }

    @Test
    public void checkoutMovesCartToOrderAndClearsOnlyThatUser() {
        DatabaseHelper db = new DatabaseHelper(context, TEST_DB);
        long userOne = db.registerUser("First User", "first",
                "first@example.com", "secret123", "Student", 7);
        long userTwo = db.registerUser("Second User", "second",
                "second@example.com", "secret123", "Student", 2);
        int foodId = db.getAllFoods().get(0).getId();
        db.addToCart((int) userOne, foodId, 2);
        db.addToCart((int) userTwo, foodId, 1);

        long orderId = db.placeOrderFromCart((int) userOne,
                DatabaseHelper.STATUS_PENDING, "2026-12-08 10:00",
                "Spice preference: 7/10");
        assertTrue(orderId > 0);
        assertTrue(db.getCartItems((int) userOne).isEmpty());
        assertEquals(1, db.getCartItems((int) userTwo).size());

        List<Order> orders = db.getOrdersByUser((int) userOne);
        assertEquals(1, orders.size());
        assertEquals(30000.0, orders.get(0).getTotal(), 0.001);
        assertEquals("Spice preference: 7/10", orders.get(0).getNotes());
        assertEquals(1, db.getOrderItems((int) orderId).size());
        assertEquals(2, db.getOrderItems((int) orderId).get(0).getQuantity());

        assertTrue(db.updateOrderStatus((int) orderId, (int) userOne,
                DatabaseHelper.STATUS_COMPLETED));
        assertFalse(db.updateOrderStatus((int) orderId, (int) userTwo,
                DatabaseHelper.STATUS_COMPLETED));
        assertEquals(DatabaseHelper.STATUS_COMPLETED,
                db.getOrdersByUser((int) userOne).get(0).getStatus());
        db.close();
    }

    @Test
    public void versionTwoDatabaseMigratesWithoutLosingUsersOrOrders() {
        SQLiteDatabase old = SQLiteDatabase.openOrCreateDatabase(
                context.getDatabasePath(MIGRATION_DB), null);
        old.execSQL("CREATE TABLE users(id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "full_name TEXT, username TEXT, email TEXT UNIQUE, password TEXT,"
                + "role TEXT, spice_level INTEGER)");
        old.execSQL("CREATE TABLE foods(id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "name TEXT, description TEXT, price REAL, category TEXT)");
        old.execSQL("CREATE TABLE orders(id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "user_id INTEGER, total REAL, status TEXT, date TEXT)");
        old.execSQL("CREATE TABLE order_items(id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "order_id INTEGER, food_id INTEGER, quantity INTEGER, price REAL)");
        old.execSQL("INSERT INTO users(full_name, username, email, password, role, spice_level)"
                + " VALUES('Legacy User','legacy','legacy@example.com','oldpass123','Student',6)");
        old.execSQL("INSERT INTO foods(name, description, price, category)"
                + " VALUES('Legacy Food','Old menu item',15000.0,'Rice')");
        old.execSQL("INSERT INTO orders(user_id, total, status, date)"
                + " VALUES(1,15000.0,'Pending','2026-12-01 10:00')");
        old.execSQL("INSERT INTO order_items(order_id, food_id, quantity, price)"
                + " VALUES(1,1,1,15000.0)");
        old.setVersion(2);
        old.close();

        DatabaseHelper db = new DatabaseHelper(context, MIGRATION_DB);
        assertTrue(db.checkUser("legacy@example.com", "oldpass123"));
        assertEquals("Legacy User", db.getFullName("legacy@example.com"));
        assertEquals(1, db.getOrdersByUser(1).size());
        assertEquals(1, db.getOrderItems(1).size());
        assertTrue(db.getCartItems(1).isEmpty());

        Cursor cursor = db.getReadableDatabase().rawQuery(
                "SELECT password, password_hash FROM users WHERE id=1", null);
        try {
            assertTrue(cursor.moveToFirst());
            assertTrue(cursor.isNull(0));
            assertNotNull(cursor.getString(1));
            assertTrue(cursor.getString(1).startsWith("pbkdf2$"));
        } finally {
            cursor.close();
            db.close();
        }
    }
}
