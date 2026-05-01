package com.vrs.controllers;

import com.vrs.models.*;
import com.vrs.dao.UserDAO;
import com.vrs.views.ConsoleView;

/**
 * AUTH CONTROLLER - MVC Controller layer
 * Handles: Register / Login / OTP Verify
 * From Use Case Diagram: Authentication Zone
 * From Activity Diagram: Register/Login → Verify OTP → Valid? → Access Granted
 */
public class AuthController {

    private final UserDAO     userDAO;
    private final ConsoleView view;

    public AuthController() {
        this.userDAO = new UserDAO();
        this.view    = new ConsoleView();
    }

    /**
     * ACTIVITY DIAGRAM STEP: Register / Login
     * Validates input, creates user via Factory, persists via DAO
     */
    public Customer registerCustomer(String userId, String email, String name,
                                     String phone, String password) {
        view.showMessage("\n[AuthController] Registering customer: " + email);

        // Validate
        if (email == null || !email.contains("@")) {
            view.showError("Invalid email address.");
            return null;
        }
        if (userDAO.findByEmail(email) != null) {
            view.showError("Email already registered: " + email);
            return null;
        }

        Customer customer = new Customer(userId, email, name, phone);
        customer.setPasswordHash(hashPassword(password));
        customer.register();
        userDAO.save(customer);

        // Audit
        AuditLog.record(userId, "CUSTOMER_REGISTERED", userId);
        view.showSuccess("Customer registered successfully: " + name);
        return customer;
    }

    public Admin registerAdmin(String userId, String email, String name,
                               String adminId, String password) {
        view.showMessage("\n[AuthController] Registering admin: " + email);
        Admin admin = new Admin(userId, email, name, adminId);
        admin.setPasswordHash(hashPassword(password));
        admin.register();
        userDAO.save(admin);
        AuditLog.record(userId, "ADMIN_REGISTERED", userId);
        view.showSuccess("Admin registered: " + name);
        return admin;
    }

    /**
     * ACTIVITY DIAGRAM STEP: Verify OTP / Identity
     */
    public boolean verifyOTP(User user, String otp) {
        view.showMessage("[AuthController] Verifying OTP for: " + user.getEmail());
        boolean valid = user.verifyOTP(otp);
        if (valid) {
            view.showSuccess("OTP verified — Access Granted ✓");
            AuditLog.record(user.getUserId(), "OTP_VERIFIED", user.getUserId());
        } else {
            view.showError("OTP verification failed — Access Denied ✗");
            AuditLog.record(user.getUserId(), "OTP_FAILED", user.getUserId());
        }
        return valid;
    }

    /**
     * ACTIVITY DIAGRAM STEP: Login
     */
    public User login(String email, String password) {
        view.showMessage("[AuthController] Login attempt: " + email);
        User user = userDAO.findByEmail(email);
        if (user == null) {
            view.showError("No account found for: " + email);
            return null;
        }
        if (!user.getPasswordHash().equals(hashPassword(password))) {
            view.showError("Incorrect password.");
            AuditLog.record(user.getUserId(), "LOGIN_FAILED", user.getUserId());
            return null;
        }
        view.showSuccess("Login successful! Welcome, " + user.getName());
        AuditLog.record(user.getUserId(), "LOGIN_SUCCESS", user.getUserId());
        return user;
    }

    private String hashPassword(String password) {
        // Simplified hash for demo (in production use BCrypt)
        return "HASH_" + Integer.toHexString(password.hashCode());
    }
}
