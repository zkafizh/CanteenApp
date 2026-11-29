package com.example.canteenapp;

public class Order {
    private int id;
    private int userId;
    private double total;
    private String status;
    private String date;

    public Order(int id, int userId, double total, String status, String date) {
        this.id = id;
        this.userId = userId;
        this.total = total;
        this.status = status;
        this.date = date;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public double getTotal() { return total; }
    public String getStatus() { return status; }
    public String getDate() { return date; }
}
