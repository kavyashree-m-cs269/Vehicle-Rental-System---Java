package com.vrs.models;

/**
 * PRICING - Rental rate per vehicle type
 * OOP: Decoupled from Vehicle (one policy can cover many vehicles)
 * Pattern: STRATEGY (pricing can be swapped - fixed vs dynamic)
 */
public class Pricing {
    private String pricingId;
    private String vehicleType;
    private double dailyRate;
    private double weeklyRate;
    private double monthlyRate;

    public Pricing(String pricingId, String vehicleType, double dailyRate) {
        this.pricingId   = pricingId;
        this.vehicleType = vehicleType;
        this.dailyRate   = dailyRate;
        this.weeklyRate  = dailyRate * 6.5;   // 7 days for price of 6.5
        this.monthlyRate = dailyRate * 25.0;  // 30 days for price of 25
    }

    /** Calculate fare based on duration */
    public double calculateFare(long days) {
        double fare;
        if      (days >= 30) fare = monthlyRate * Math.ceil(days / 30.0);
        else if (days >= 7)  fare = weeklyRate  * Math.ceil(days / 7.0);
        else                 fare = dailyRate   * days;
        System.out.println("[Pricing] " + vehicleType + " | " + days + " days = ₹" + fare);
        return fare;
    }

    public void updateRate(double newDailyRate) {
        this.dailyRate   = newDailyRate;
        this.weeklyRate  = newDailyRate * 6.5;
        this.monthlyRate = newDailyRate * 25.0;
        System.out.println("[Pricing] Rates updated for " + vehicleType + " → ₹" + newDailyRate + "/day");
    }

    public String getPricingId()   { return pricingId; }
    public String getVehicleType() { return vehicleType; }
    public double getDailyRate()   { return dailyRate; }
    public double getWeeklyRate()  { return weeklyRate; }
    public double getMonthlyRate() { return monthlyRate; }

    @Override
    public String toString() {
        return String.format("Pricing{type='%s', daily=₹%.0f, weekly=₹%.0f, monthly=₹%.0f}",
            vehicleType, dailyRate, weeklyRate, monthlyRate);
    }
}
