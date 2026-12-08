package com.example.canteenapp;

public class Order {
    private final int id;
    private final int userId;
    private final double total;
    private final String status;
    private final String date;
    private final String notes;

    public Order(int id, int userId, double total, String status, String date, String notes) {
        this.id = id;
        this.userId = userId;
        this.total = total;
        this.status = status;
        this.date = date;
        this.notes = notes;
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public double getTotal() {
        return total;
    }

    public String getStatus() {
        return status;
    }

    public String getDate() {
        return date;
    }

    public String getNotes() {
        return notes;
    }
}
