package com.vrs.models;

import java.time.LocalDate;

/**
 * COUPON - Optional discount applied at checkout
 * Pattern: DECORATOR (extends booking cost calculation)
 * OOP: Encapsulation
 */
public class Coupon {
    private String    couponId;
    private String    code;
    private double    discountPct;
    private LocalDate expiryDate;
    private boolean   used;

    public Coupon(String couponId, String code, double discountPct, String expiryDate) {
        this.couponId    = couponId;
        this.code        = code;
        this.discountPct = discountPct;
        this.expiryDate  = LocalDate.parse(expiryDate);
        this.used        = false;
    }

    /** Validate expiry and usage, then apply discount */
    public double apply(double originalAmount) {
        if (used) {
            System.out.println("[Coupon] Already used: " + code);
            return originalAmount;
        }
        if (LocalDate.now().isAfter(expiryDate)) {
            System.out.println("[Coupon] Expired: " + code);
            return originalAmount;
        }
        double discount = originalAmount * (discountPct / 100.0);
        this.used = true;
        System.out.println("[Coupon] Applied " + discountPct + "% off → save ₹" + String.format("%.2f", discount));
        return originalAmount - discount;
    }

    public boolean isValid() {
        return !used && !LocalDate.now().isAfter(expiryDate);
    }

    public String getCouponId()    { return couponId; }
    public String getCode()        { return code; }
    public double getDiscountPct() { return discountPct; }
    public LocalDate getExpiryDate(){ return expiryDate; }
    public boolean isUsed()        { return used; }

    @Override
    public String toString() {
        return "Coupon{code='" + code + "', discount=" + discountPct + "%, expires=" + expiryDate + ", used=" + used + "}";
    }
}
