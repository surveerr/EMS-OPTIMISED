package com.technova.ems.model;

/**
 * Represents an authorized HR user account (Section 5).
 */
public class User {
    private final String username;
    private final String password;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() { return username; }

    public boolean matches(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }
}
