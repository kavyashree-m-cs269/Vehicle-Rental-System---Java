package com.vrs;

import com.vrs.controllers.*;
import com.vrs.models.*;
import com.vrs.patterns.DesignPatterns;
import com.vrs.views.ConsoleView;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║         VEHICLE RENTAL SYSTEM — MAIN ENTRY POINT            ║
 * ║                                                              ║
 * ║  Architecture : MVC (Model-View-Controller)                  ║
 * ║  Patterns     : Singleton, Factory, Observer, Strategy,      ║
 * ║                 Facade, Decorator, State, Template Method,   ║
 * ║                 Repository                                   ║
 * ║  OOP          : Abstraction, Inheritance, Polymorphism,      ║
 * ║                 Encapsulation                                 ║
 * ║                                                              ║
 * ║  Team:                                                       ║
 * ║    Kavyasree Panganamala  — PES2UG23CS270                   ║
 * ║    Kavyashree M           — PES2UG23CS269                   ║
 * ║    Koushik Audichya       — PES2UG23CS282                   ║
 * ║    Lakshay Balyan         — PES2UG23CS299                   ║
 * ╚══════════════════════════════════════════════════════════════╝
 */
public class Main {

    public static void main(String[] args) {

        ConsoleView        view            = new ConsoleView();
        AuthController     authCtrl        = new AuthController();
        VehicleController  vehicleCtrl     = new VehicleController();
        BookingController  bookingCtrl     = new BookingController();
        PaymentController  paymentCtrl     = new PaymentController();
        AdminController    adminCtrl       = new AdminController();
        NotificationController notifCtrl   = new NotificationController();

        // ══════════════════════════════════════════════════════
        // SECTION 1 — SEED DATA
        // ══════════════════════════════════════════════════════
        view.showHeader("STEP 1: SYSTEM SETUP — Seed Vehicles & Pricing");

        vehicleCtrl.addVehicle("V001", "Sedan",     "Toyota",  "Camry",   2022, "KA01AB1234", 1500.0, "F001");
        vehicleCtrl.addVehicle("V002", "SUV",       "Honda",   "CR-V",    2023, "KA01CD5678", 2500.0, "F001");
        vehicleCtrl.addVehicle("V003", "Hatchback", "Maruti",  "Swift",   2021, "KA01EF9012",  800.0, "F001");
        vehicleCtrl.addVehicle("V004", "Luxury",    "Mercedes","E-Class", 2023, "KA01GH3456", 5000.0, "F001");

        // ══════════════════════════════════════════════════════
        // SECTION 2 — AUTHENTICATION ZONE (from Use Case Diagram)
        // Register / Login → Verify OTP → Access Granted
        // ══════════════════════════════════════════════════════
        view.showHeader("STEP 2: AUTHENTICATION ZONE");

        // Register Customer
        Customer customer1 = authCtrl.registerCustomer(
            "C001", "kavya@vrs.com", "Kavya Panganamala", "9876543210", "pass123"
        );
        Customer customer2 = authCtrl.registerCustomer(
            "C002", "koushik@vrs.com", "Koushik Audichya", "8765432109", "pass456"
        );

        // Register Admin
        Admin admin = authCtrl.registerAdmin(
            "A001", "admin@vrs.com", "System Admin", "ADM001", "adminpass"
        );

        // Verify OTP (include relation from Use Case Diagram)
        view.showSeparator();
        view.showMessage("\n[Use Case: include → Verify OTP/Identity]");
        authCtrl.verifyOTP(customer1, "123456");  // Valid OTP

        // Login
        view.showSeparator();
        view.showMessage("\n[Use Case: Register/Login]");
        User loggedIn = authCtrl.login("kavya@vrs.com", "pass123");

        // ══════════════════════════════════════════════════════
        // SECTION 3 — CUSTOMER ACTIONS (from Use Case Diagram)
        // ══════════════════════════════════════════════════════
        view.showHeader("STEP 3: CUSTOMER ACTIONS");

        // USE CASE: Search Vehicle
        view.showMessage("\n[Use Case: Search Vehicle]");
        vehicleCtrl.searchVehicles(null);       // All types
        vehicleCtrl.searchVehicles("SUV");      // Filter by type

        // USE CASE: View Vehicle Details
        view.showMessage("\n[Use Case: View Vehicle Details]");
        vehicleCtrl.getVehicleDetails("V001");
        vehicleCtrl.getVehicleDetails("V002");

        // ══════════════════════════════════════════════════════
        // SECTION 4 — BOOKING FLOW (from Activity Diagram)
        // Book Vehicle → Create Record → Coupon? → Payment
        // → SUCCESS? → Confirmed → Notification
        // ══════════════════════════════════════════════════════
        view.showHeader("STEP 4: BOOKING FLOW (Activity Diagram)");

        // Seed a coupon
        com.vrs.dao.CouponDAO couponDAO = new com.vrs.dao.CouponDAO();
        Coupon coupon = new Coupon("CPN001", "SAVE10", 10.0, "2026-12-31");
        couponDAO.save(coupon);
        view.showMessage("\n[Coupon seeded: SAVE10 — 10% off]");

        // ACTIVITY: Customer → Book Vehicle
        view.showMessage("\n[Activity: Book Vehicle → Create Booking Record]");
        Booking booking1 = bookingCtrl.createBooking(
            customer1, "V001", "2026-04-15", "2026-04-18", "SAVE10"
        );

        // ACTIVITY: Make Payment → Process via Gateway
        view.showMessage("\n[Activity: Make Payment → Process via Gateway]");
        Payment payment1 = null;
        if (booking1 != null) {
            payment1 = paymentCtrl.processPayment(booking1, Payment.PaymentMethod.UPI);
        }

        // ACTIVITY: SUCCESS? YES → Booking Confirmed + Send Notification
        if (payment1 != null && payment1.getStatus() == Payment.PaymentStatus.SUCCESS) {
            Vehicle v1 = vehicleCtrl.getVehicleDetails("V001");
            bookingCtrl.confirmBooking(booking1, v1);
        }

        // Second booking — without coupon
        view.showMessage("\n[Booking 2 — No coupon, Credit Card payment]");
        Booking booking2 = bookingCtrl.createBooking(
            customer2, "V002", "2026-04-20", "2026-04-25", null
        );
        if (booking2 != null) {
            Payment payment2 = paymentCtrl.processPayment(booking2, Payment.PaymentMethod.CREDIT_CARD);
            if (payment2.getStatus() == Payment.PaymentStatus.SUCCESS) {
                Vehicle v2 = vehicleCtrl.getVehicleDetails("V002");
                bookingCtrl.confirmBooking(booking2, v2);
            }
        }

        // ══════════════════════════════════════════════════════
        // SECTION 5 — VIEW BOOKING HISTORY
        // ══════════════════════════════════════════════════════
        view.showHeader("STEP 5: View Booking History");
        bookingCtrl.viewBookingHistory(customer1.getUserId());

        // ══════════════════════════════════════════════════════
        // SECTION 6 — CANCEL BOOKING + REFUND
        // Activity: Cancel? YES → Cancel Booking → Process Refund
        // ══════════════════════════════════════════════════════
        view.showHeader("STEP 6: Cancel Booking + Process Refund");
        if (booking2 != null) {
            bookingCtrl.cancelBooking(booking2.getBookingId(), customer2.getUserId());
            paymentCtrl.processRefund(booking2.getBookingId());
        }

        // ══════════════════════════════════════════════════════
        // SECTION 7 — RATE & REVIEW
        // Activity: Rate & Review → Store Review → Audit Log
        // ══════════════════════════════════════════════════════
        view.showHeader("STEP 7: Rate & Review");
        if (booking1 != null) {
            bookingCtrl.submitReview(customer1, booking1.getBookingId(), 5,
                "Excellent car! Very clean and comfortable. Highly recommend.");
        }

        // ══════════════════════════════════════════════════════
        // SECTION 8 — ADMINISTRATION ZONE (from Use Case Diagram)
        // ══════════════════════════════════════════════════════
        view.showHeader("STEP 8: ADMINISTRATION ZONE");

        // USE CASE: Register Driver (pending approval)
        view.showMessage("\n[Admin: Register Driver]");
        Driver driver = adminCtrl.registerDriver("D001", "Ramesh Kumar", "KA-DL-001234", "9123456789");

        // USE CASE: Approve Driver
        view.showMessage("\n[Admin Use Case: Approve Driver]");
        adminCtrl.approveDriver("D001", admin);

        // USE CASE: Assign Driver → triggers LiveTracking
        view.showMessage("\n[Admin Use Case: Assign Driver → Track Vehicle Live]");
        if (booking1 != null) {
            adminCtrl.assignDriver(booking1.getBookingId(), "D001", admin);
        }

        // USE CASE: Track Vehicle Live
        view.showMessage("\n[Admin Use Case: Track Vehicle Live]");
        if (booking1 != null) {
            LiveTracking tracking = adminCtrl.trackVehicleLive("V001", booking1.getBookingId());
            tracking.updateLocation(12.9352, 77.6245); // Updated location
        }

        // USE CASE: Manage Fleet
        view.showMessage("\n[Admin Use Case: Manage Fleet]");
        Fleet fleet = adminCtrl.manageFleet("F001");
        view.showMessage("Available vehicles: " + fleet.listAvailable("").size());

        // USE CASE: Set Pricing/Rates
        view.showMessage("\n[Admin Use Case: Set Pricing / Rates]");
        adminCtrl.setPricingRate("Sedan",     1500.0, admin);
        adminCtrl.setPricingRate("SUV",       2500.0, admin);
        adminCtrl.setPricingRate("Hatchback",  800.0, admin);
        adminCtrl.setPricingRate("Luxury",    5000.0, admin);

        // USE CASE: Manage Insurance
        view.showMessage("\n[Admin Use Case: Manage Insurance]");
        adminCtrl.addInsurance("V001", "Comprehensive", "2027-04-08", 12000.0, admin);
        adminCtrl.addInsurance("V002", "Third-Party",   "2027-06-30",  8000.0, admin);

        // USE CASE: Manage Bookings
        view.showMessage("\n[Admin Use Case: Manage Bookings]");
        adminCtrl.manageBookings();

        // USE CASE: Generate Reports
        view.showMessage("\n[Admin Use Case: Generate Reports]");
        Report bookingReport = adminCtrl.generateReport("BOOKING", admin);
        Report vehicleReport = adminCtrl.generateReport("VEHICLE", admin);
        view.showMessage(bookingReport.export());

        // USE CASE: View Audit Logs
        view.showHeader("STEP 9: View Audit Logs");
        adminCtrl.viewAuditLogs(admin);

        // ══════════════════════════════════════════════════════
        // SECTION 10 — ALL DESIGN PATTERNS DEMO
        // ══════════════════════════════════════════════════════
        view.showHeader("STEP 10: DESIGN PATTERNS DEMONSTRATION");
        DesignPatterns.demonstrateAllPatterns();

        // ══════════════════════════════════════════════════════
        // FINAL SUMMARY
        // ══════════════════════════════════════════════════════
        view.showHeader("SYSTEM SUMMARY");
        view.showMessage("  Total vehicles   : " + vehicleCtrl.getAllVehicles().size());
        view.showMessage("  Total bookings   : " + bookingCtrl.getAllBookings().size());
        view.showMessage("  Total audit logs : " + AuditLog.retrieve().size());
        view.showMessage("  MVC layers       : Model (16 classes) + View (ConsoleView) + Controller (6)");
        view.showMessage("  Design patterns  : Singleton, Factory, Observer, Strategy,");
        view.showMessage("                     Facade, Decorator, State, Template Method, Repository");
        view.showMessage("  OOP principles   : Abstraction, Inheritance, Polymorphism, Encapsulation");
        view.showSeparator();
        view.showSuccess("Vehicle Rental System ran successfully!");
        view.showMessage("\n  Team: Kavyasree (270) | Kavyashree (269) | Koushik (282) | Lakshay (299)");
    }
}
