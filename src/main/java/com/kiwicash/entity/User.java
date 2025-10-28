package com.kiwicash.entity;

import java.time.LocalDateTime;

public class User {
    private String uid;
    private String email;
    private String firstName;
    private String lastName;
    private String phone;
    private String role; // USER, ADMIN
    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;

    // Constructor por defecto
    public User() {
        this.role = "USER";
        this.createdAt = LocalDateTime.now();
    }

    // Constructor completo
    public User(String uid, String email, String firstName, String lastName, String phone, String role) {
        this();
        this.uid = uid;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.role = role != null ? role : "USER";
    }

    // Getters and Setters
    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getLastLogin() { return lastLogin; }
    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }

    // Helper methods
    public boolean isAdmin() {
        return "ADMIN".equals(this.role);
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }
}