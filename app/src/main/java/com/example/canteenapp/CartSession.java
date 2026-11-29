package com.example.canteenapp;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CartSession {

    public static class CartItem {
        public int foodId;
        public String name;
        public double price;
        public int quantity;

        public CartItem(int foodId, String name, double price, int quantity) {
            this.foodId = foodId;
            this.name = name;
            this.price = price;
            this.quantity = quantity;
        }

        public double getSubtotal() {
            return price * quantity;
        }
    }

    public static final int MAX_QUANTITY = 99;
    private static final List<CartItem> items = new ArrayList<>();
    private static String ownerEmail;

    private CartSession() {
    }

    /**
     * Binds the cart to a user. Switching accounts drops the previous user's
     * items so one student never sees another student's cart.
     */
    public static void setOwner(String email) {
        if (!Objects.equals(ownerEmail, email)) {
            items.clear();
            ownerEmail = email;
        }
    }

    public static String getOwner() {
        return ownerEmail;
    }

    public static void addItem(int foodId, String name, double price, int quantity) {
        for (CartItem item : items) {
            if (item.foodId == foodId) {
                item.quantity = Math.min(MAX_QUANTITY, item.quantity + quantity);
                return;
            }
        }
        items.add(new CartItem(foodId, name, price, Math.min(MAX_QUANTITY, quantity)));
    }

    public static void updateQuantity(int foodId, int quantity) {
        for (CartItem item : items) {
            if (item.foodId == foodId) {
                item.quantity = Math.max(1, Math.min(MAX_QUANTITY, quantity));
                return;
            }
        }
    }

    public static void removeItem(int foodId) {
        items.removeIf(item -> item.foodId == foodId);
    }

    public static List<CartItem> getItems() {
        return items;
    }

    public static double getTotal() {
        double total = 0;
        for (CartItem item : items) total += item.getSubtotal();
        return total;
    }

    public static int getItemCount() {
        int count = 0;
        for (CartItem item : items) count += item.quantity;
        return count;
    }

    public static void clear() {
        items.clear();
    }
}
