package com.vrs.controllers;

import com.vrs.models.*;
import com.vrs.dao.*;
import com.vrs.views.ConsoleView;
import java.util.List;

/**
 * ADMIN CONTROLLER - MVC Controller layer
 * From Use Case - Administration Zone:
 *   Assign Driver, Track Vehicle Live, Manage Fleet, Approve Driver,
 *   Manage Users, Set Pricing/Rates, Generate Reports,
 *   Manage Bookings, Manage Insurance, View Audit Logs
 */
public class AdminController {

    private final VehicleDAO  vehicleDAO;
    private final DriverDAO   driverDAO;
    private final BookingDAO  bookingDAO;
    private final PricingDAO  pricingDAO;
    private final InsuranceDAO insuranceDAO;
    private final ConsoleView view;

    public AdminController() {
        this.vehicleDAO   = new VehicleDAO();
        this.driverDAO    = new DriverDAO();
        this.bookingDAO   = new BookingDAO();
        this.pricingDAO   = new PricingDAO();
        this.insuranceDAO = new InsuranceDAO();
        this.view         = new ConsoleView();
    }

    /** USE CASE: Assign Driver → triggers LiveTracking */
    public boolean assignDriver(String bookingId, String driverId, Admin admin) {
        view.showMessage("[AdminController] Assigning driver " + driverId + " to booking " + bookingId);
        Booking booking = bookingDAO.findById(bookingId);
        Driver  driver  = driverDAO.findById(driverId);
        if (booking == null || driver == null) {
            view.showError("Booking or Driver not found.");
            return false;
        }
        if (driver.getApprovalStatus() != Driver.ApprovalStatus.APPROVED) {
            view.showError("Driver not approved: " + driverId);
            return false;
        }
        booking.setDriverId(driverId);
        driver.setCurrentBookingId(bookingId);
        bookingDAO.save(booking);
        driverDAO.save(driver);
        AuditLog.record(admin.getUserId(), "DRIVER_ASSIGNED", bookingId + ":" + driverId);
        view.showSuccess("Driver " + driver.getName() + " assigned to booking " + bookingId);
        return true;
    }

    /** USE CASE: Approve Driver (Admin approves → Driver status APPROVED) */
    public boolean approveDriver(String driverId, Admin admin) {
        view.showMessage("[AdminController] Approving driver: " + driverId);
        Driver driver = driverDAO.findById(driverId);
        if (driver == null) { view.showError("Driver not found."); return false; }
        admin.approveDriver(driver);
        driverDAO.save(driver);
        AuditLog.record(admin.getUserId(), "DRIVER_APPROVED", driverId);
        view.showSuccess("Driver approved: " + driver.getName());
        return true;
    }

    /** USE CASE: Track Vehicle Live */
    public LiveTracking trackVehicleLive(String vehicleId, String bookingId) {
        view.showMessage("[AdminController] Starting live tracking: vehicle=" + vehicleId);
        LiveTracking tracking = new LiveTracking("TRK" + System.currentTimeMillis(), vehicleId, bookingId);
        tracking.startTracking();
        // Simulate a location update
        tracking.updateLocation(12.9716, 77.5946); // Bangalore coords
        view.showMessage("Last known: " + tracking.getLastKnown());
        return tracking;
    }

    /** USE CASE: Manage Fleet */
    public Fleet manageFleet(String fleetId) {
        Fleet fleet = new Fleet(fleetId);
        vehicleDAO.findAll().forEach(fleet::addVehicle);
        view.showMessage("[AdminController] Fleet " + fleetId + ": " + fleet.getTotalVehicles() + " vehicles");
        return fleet;
    }

    /** USE CASE: Set Pricing/Rates */
    public void setPricingRate(String vehicleType, double newDailyRate, Admin admin) {
        view.showMessage("[AdminController] Setting price for " + vehicleType + " → ₹" + newDailyRate + "/day");
        Pricing pricing = pricingDAO.findByType(vehicleType);
        if (pricing == null) {
            pricing = new Pricing("PRC" + System.currentTimeMillis(), vehicleType, newDailyRate);
            pricingDAO.save(pricing);
        } else {
            admin.setPricing(pricing, newDailyRate);
            pricingDAO.save(pricing);
        }
        AuditLog.record(admin.getUserId(), "PRICING_UPDATED", vehicleType);
        view.showSuccess("Pricing updated: " + pricing);
    }

    /** USE CASE: Generate Reports */
    public Report generateReport(String type, Admin admin) {
        view.showMessage("[AdminController] Generating " + type + " report...");
        Report report = admin.generateReports(type);

        List<?> data;
        switch (type.toUpperCase()) {
            case "BOOKING":  data = bookingDAO.findAll();  break;
            case "VEHICLE":  data = vehicleDAO.findAll();  break;
            default:         data = bookingDAO.findAll();  break;
        }
        report.generate(data);
        AuditLog.record(admin.getUserId(), "REPORT_GENERATED", report.getReportId());
        view.showSuccess("Report generated: " + report.getReportId());
        return report;
    }

    /** USE CASE: Manage Insurance */
    public Insurance addInsurance(String vehicleId, String coverage,
                                   String expiryDate, double premium, Admin admin) {
        String policyId = "INS" + System.currentTimeMillis();
        Insurance ins = new Insurance(policyId, vehicleId, coverage, expiryDate, premium);
        insuranceDAO.save(ins);
        AuditLog.record(admin.getUserId(), "INSURANCE_ADDED", policyId);
        view.showSuccess("Insurance added: " + ins);
        return ins;
    }

    /** USE CASE: View Audit Logs */
    public List<AuditLog> viewAuditLogs(Admin admin) {
        view.showMessage("[AdminController] Fetching audit logs...");
        List<AuditLog> logs = AuditLog.retrieve();
        view.showMessage("Total audit entries: " + logs.size());
        logs.forEach(l -> view.showMessage("  " + l));
        AuditLog.record(admin.getUserId(), "AUDIT_LOGS_VIEWED", "ALL");
        return logs;
    }

    /** USE CASE: Manage Bookings (admin view all) */
    public List<Booking> manageBookings() {
        List<Booking> all = bookingDAO.findAll();
        view.showMessage("[AdminController] All bookings: " + all.size());
        all.forEach(b -> view.showMessage("  " + b));
        return all;
    }

    /** Register new driver */
    public Driver registerDriver(String driverId, String name, String licenseNo, String phone) {
        Driver driver = new Driver(driverId, name, licenseNo, phone);
        driverDAO.save(driver);
        view.showSuccess("Driver registered (pending approval): " + name);
        return driver;
    }
}
