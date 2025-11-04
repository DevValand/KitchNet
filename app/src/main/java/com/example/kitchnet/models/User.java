package com.example.kitchnet.models;

public class User {
    public String username;
    public String mobile;
    public String email;
    public String role;

    public User() {} // required for Firebase

    public User(String username, String mobile, String email, String role) {
        this.username = username;
        this.mobile = mobile;
        this.email = email;
        this.role = role;

    }
}
