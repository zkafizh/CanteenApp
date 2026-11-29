package com.example.canteenapp;

public class User {
    private int id;
    private String username;
    private String email;
    private String password;
    private String role;
    private int spiceLevel;

    public User(int id, String username, String email, String password, String role, int spiceLevel) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
        this.spiceLevel = spiceLevel;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public int getSpiceLevel() { return spiceLevel; }
}
