package com.vrs.models;

/**
 * DRIVER - Assigned to bookings, approved by Admin
 * OOP: Encapsulation
 * Pattern: STATE (PENDING → APPROVED/REJECTED)
 */
public class Driver {

    public enum ApprovalStatus { PENDING, APPROVED, REJECTED }

    private String         driverId;
    private String         name;
    private String         licenseNo;
    private String         phone;
    private ApprovalStatus approvalStatus;
    private String         currentBookingId;
    private double         latitude;
    private double         longitude;

    public Driver(String driverId, String name, String licenseNo, String phone) {
        this.driverId       = driverId;
        this.name           = name;
        this.licenseNo      = licenseNo;
        this.phone          = phone;
        this.approvalStatus = ApprovalStatus.PENDING;
    }

    public ApprovalStatus getStatus() {
        return approvalStatus;
    }

    public void updateLocation(double lat, double lng) {
        this.latitude  = lat;
        this.longitude = lng;
        System.out.println("[Driver] " + name + " location updated: " + lat + ", " + lng);
    }

    public void viewAssignment() {
        if (currentBookingId != null)
            System.out.println("[Driver] " + name + " assigned to booking: " + currentBookingId);
        else
            System.out.println("[Driver] " + name + " has no current assignment.");
    }

    // Getters & Setters
    public String         getDriverId()                      { return driverId; }
    public String         getName()                          { return name; }
    public String         getLicenseNo()                     { return licenseNo; }
    public String         getPhone()                         { return phone; }
    public ApprovalStatus getApprovalStatus()                { return approvalStatus; }
    public void           setApprovalStatus(ApprovalStatus s){ this.approvalStatus = s; }
    public String         getCurrentBookingId()              { return currentBookingId; }
    public void           setCurrentBookingId(String id)     { this.currentBookingId = id; }
    public double         getLatitude()                      { return latitude; }
    public double         getLongitude()                     { return longitude; }

    @Override
    public String toString() {
        return "Driver{id='" + driverId + "', name='" + name + "', status=" + approvalStatus + "}";
    }
}
