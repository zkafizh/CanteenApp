package com.example.canteenapp;

public class CartItem {

    public static final int MAX_QUANTITY = 99;

    private final int foodId;
    private final String name;
    private final double price;
    private final int quantity;

    public CartItem(int foodId, String name, double price, int quantity) {
        this.foodId = foodId;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public int getFoodId() {
        return foodId;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getSubtotal() {
        return price * quantity;
    }
}
