package com.vrs.models;

/**
 * ABSTRACT BASE CLASS - User
 * OOP Principle: Abstraction + Inheritance
 * Never instantiated directly. Customer and Admin extend this.
 * Pattern: Template Method (verifyOTP is a template)
 */
public abstract class User {
    private String userId;
    private String email;
    private String name;
    private String role;
    private String passwordHash;

    public User(String userId, String email, String name, String role) {
        this.userId = userId;
        this.email = email;
        this.name = name;
        this.role = role;
    }

    // Abstract methods - subclasses MUST implement
    public abstract void register();
    public abstract String getDashboardView();

    // Concrete methods shared by all users
    public boolean login(String email, String password) {
        // Delegate to AuthService via controller
        System.out.println("[User] Login attempt for: " + email);
        return this.email.equals(email);
    }

    public boolean verifyOTP(String otp) {
        // Template Method: step in authentication flow
        System.out.println("[User] Verifying OTP for user: " + userId);
        return otp != null && otp.equals("123456"); // simplified
    }

    // Getters & Setters
    public String getUserId()             { return userId; }
    public void   setUserId(String id)    { this.userId = id; }
    public String getEmail()              { return email; }
    public void   setEmail(String e)      { this.email = e; }
    public String getName()               { return name; }
    public void   setName(String n)       { this.name = n; }
    public String getRole()               { return role; }
    public void   setRole(String r)       { this.role = r; }
    public String getPasswordHash()       { return passwordHash; }
    public void   setPasswordHash(String h){ this.passwordHash = h; }

    @Override
    public String toString() {
        return "User{userId='" + userId + "', email='" + email + "', role='" + role + "'}";
    }
}
