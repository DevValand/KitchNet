package models;

public class User {
    public String username, mobile, email;

    public User() {
        // Empty constructor required for Firebase
    }

    public User(String username, String mobile, String email) {
        this.username = username;
        this.mobile = mobile;
        this.email = email;
    }
}
