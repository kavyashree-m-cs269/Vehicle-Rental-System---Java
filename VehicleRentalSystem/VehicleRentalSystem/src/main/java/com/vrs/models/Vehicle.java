package com.vrs.models;

/**
 * VEHICLE - Rentable asset
 * OOP Principle: Encapsulation
 * Pattern: STATE pattern (available → booked → maintenance)
 */
public class Vehicle {

    // State Pattern - Vehicle lifecycle states
    public enum VehicleStatus { AVAILABLE, BOOKED, MAINTENANCE, RETIRED }

    private String        vehicleId;
    private String        type;         // Sedan, SUV, Hatchback
    private String        make;
    private String        model;
    private int           year;
    private String        licensePlate;
    private VehicleStatus status;
    private double        pricePerDay;
    private String        fleetId;
    private String        insurancePolicyId;

    public Vehicle(String vehicleId, String type, String make, String model,
                   int year, String licensePlate, double pricePerDay, String fleetId) {
        this.vehicleId    = vehicleId;
        this.type         = type;
        this.make         = make;
        this.model        = model;
        this.year         = year;
        this.licensePlate = licensePlate;
        this.pricePerDay  = pricePerDay;
        this.fleetId      = fleetId;
        this.status       = VehicleStatus.AVAILABLE; // Default state
    }

    /** STATE TRANSITION: available → booked */
    public void updateStatus(VehicleStatus newStatus) {
        System.out.println("[Vehicle] " + vehicleId + " status: " + status + " → " + newStatus);
        this.status = newStatus;
    }

    public boolean getAvailability() {
        return this.status == VehicleStatus.AVAILABLE;
    }

    public java.util.Map<String, Object> getDetails() {
        java.util.Map<String, Object> details = new java.util.HashMap<>();
        details.put("vehicleId",    vehicleId);
        details.put("type",         type);
        details.put("make",         make);
        details.put("model",        model);
        details.put("year",         year);
        details.put("licensePlate", licensePlate);
        details.put("status",       status.name());
        details.put("pricePerDay",  pricePerDay);
        return details;
    }

    // Getters & Setters
    public String        getVehicleId()                           { return vehicleId; }
    public String        getType()                                { return type; }
    public void          setType(String t)                        { this.type = t; }
    public String        getMake()                                { return make; }
    public String        getModel()                               { return model; }
    public int           getYear()                                { return year; }
    public String        getLicensePlate()                        { return licensePlate; }
    public VehicleStatus getStatus()                              { return status; }
    public void          setStatus(VehicleStatus s)               { this.status = s; }
    public double        getPricePerDay()                         { return pricePerDay; }
    public void          setPricePerDay(double p)                 { this.pricePerDay = p; }
    public String        getFleetId()                             { return fleetId; }
    public String        getInsurancePolicyId()                   { return insurancePolicyId; }
    public void          setInsurancePolicyId(String id)          { this.insurancePolicyId = id; }

    @Override
    public String toString() {
        return String.format("Vehicle{id='%s', %d %s %s, type='%s', ₹%.0f/day, status=%s}",
            vehicleId, year, make, model, type, pricePerDay, status);
    }
}
