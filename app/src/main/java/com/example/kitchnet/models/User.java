package com.example.kitchnet.models;

public class User {

    public String username;
    public String mobile;
    public String email;
    public String role;
    public String profileImageUrl;
    private String uid;

    // Empty constructor required for Firebase
    public User() {}

    public User(String username, String mobile, String email, String role, String profileImageUrl, String uid) {
        this.username = username;
        this.mobile = mobile;
        this.email = email;
        this.role = role;
        this.profileImageUrl = profileImageUrl;
        this.uid = uid;
    }

    //  getters & setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public void setProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }

    public String getUid() {
        return uid;
    }
}
