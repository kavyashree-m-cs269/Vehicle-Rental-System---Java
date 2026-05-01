package com.vrs.models;

import java.util.List;

/**
 * ADMIN - extends User
 * OOP Principle: Inheritance, Polymorphism
 * Privileged user - manages fleet, users, pricing, drivers, reports.
 * Pattern: RBAC (Role-Based Access Control)
 */
public class Admin extends User {
    private String adminId;

    public Admin(String userId, String email, String name, String adminId) {
        super(userId, email, name, "admin");
        this.adminId = adminId;
    }

    @Override
    public void register() {
        System.out.println("[Admin] Admin registered: " + getName());
    }

    @Override
    public String getDashboardView() {
        return "admin_dashboard";
    }

    /** Manage fleet - add/remove vehicles */
    public void manageFleet(Fleet fleet, String action, Vehicle vehicle) {
        System.out.println("[Admin] Managing fleet - Action: " + action);
        if ("add".equals(action))    fleet.addVehicle(vehicle);
        if ("remove".equals(action)) fleet.removeVehicle(vehicle);
    }

    /** Manage system users */
    public void manageUser(User user, String action) {
        System.out.println("[Admin] Managing user: " + user.getEmail() + " - Action: " + action);
    }

    /** Generate reports */
    public Report generateReports(String type) {
        System.out.println("[Admin] Generating report of type: " + type);
        return new Report("RPT" + System.currentTimeMillis(), type, getUserId());
    }

    /** Set vehicle pricing */
    public void setPricing(Pricing pricing, double newRate) {
        System.out.println("[Admin] Setting price for " + pricing.getVehicleType() + " to ₹" + newRate);
        pricing.updateRate(newRate);
    }

    /** Approve a driver registration */
    public void approveDriver(Driver driver) {
        System.out.println("[Admin] Approving driver: " + driver.getDriverId());
        driver.setApprovalStatus(Driver.ApprovalStatus.APPROVED);
    }

    public String getAdminId() { return adminId; }

    @Override
    public String toString() {
        return "Admin{id='" + getUserId() + "', adminId='" + adminId + "', name='" + getName() + "'}";
    }
}
