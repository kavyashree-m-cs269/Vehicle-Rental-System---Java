package com.vrs.models;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * INSURANCE - Policy tied to a vehicle
 * OOP: Encapsulation, Single Responsibility
 */
public class Insurance {
    private String    policyId;
    private String    vehicleId;
    private String    coverage;      // e.g., "Comprehensive", "Third-Party"
    private LocalDate expiryDate;
    private double    premium;

    public Insurance(String policyId, String vehicleId, String coverage,
                     String expiryDate, double premium) {
        this.policyId   = policyId;
        this.vehicleId  = vehicleId;
        this.coverage   = coverage;
        this.expiryDate = LocalDate.parse(expiryDate);
        this.premium    = premium;
    }

    public Map<String, Object> getDetails() {
        Map<String, Object> details = new HashMap<>();
        details.put("policyId",   policyId);
        details.put("vehicleId",  vehicleId);
        details.put("coverage",   coverage);
        details.put("expiryDate", expiryDate.toString());
        details.put("premium",    premium);
        details.put("valid",      isValid());
        return details;
    }

    public void renew(String newExpiryDate) {
        this.expiryDate = LocalDate.parse(newExpiryDate);
        System.out.println("[Insurance] Policy " + policyId + " renewed until " + newExpiryDate);
    }

    public boolean isValid() {
        return !LocalDate.now().isAfter(expiryDate);
    }

    public String    getPolicyId()  { return policyId; }
    public String    getVehicleId() { return vehicleId; }
    public String    getCoverage()  { return coverage; }
    public LocalDate getExpiryDate(){ return expiryDate; }
    public double    getPremium()   { return premium; }

    @Override
    public String toString() {
        return "Insurance{policy='" + policyId + "', vehicle='" + vehicleId +
               "', coverage='" + coverage + "', expires=" + expiryDate + ", valid=" + isValid() + "}";
    }
}
