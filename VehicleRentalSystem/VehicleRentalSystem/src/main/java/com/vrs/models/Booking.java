package com.vrs.models;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * BOOKING - Core transactional entity
 * Pattern: STATE pattern (PENDING → CONFIRMED → CANCELLED/COMPLETED)
 * OOP: Encapsulation of booking lifecycle
 */
public class Booking {

    // State Pattern - Booking lifecycle
    public enum BookingStatus { PENDING, CONFIRMED, CANCELLED, COMPLETED }

    private String        bookingId;
    private String        customerId;
    private String        vehicleId;
    private String        driverId;
    private LocalDate     startDate;
    private LocalDate     endDate;
    private BookingStatus status;
    private double        totalCost;
    private String        couponId;
    private String        paymentId;

    public Booking(String bookingId, String customerId, String vehicleId,
                   String startDate, String endDate) {
        this.bookingId  = bookingId;
        this.customerId = customerId;
        this.vehicleId  = vehicleId;
        this.startDate  = LocalDate.parse(startDate);
        this.endDate    = LocalDate.parse(endDate);
        this.status     = BookingStatus.PENDING;
        this.totalCost  = 0.0;
    }

    /** STATE TRANSITION: PENDING → CONFIRMED */
    public boolean confirm() {
        if (this.status != BookingStatus.PENDING) {
            System.out.println("[Booking] Cannot confirm - current status: " + status);
            return false;
        }
        this.status = BookingStatus.CONFIRMED;
        System.out.println("[Booking] " + bookingId + " CONFIRMED ✓");
        return true;
    }

    /** STATE TRANSITION: → CANCELLED */
    public void cancel() {
        if (this.status == BookingStatus.COMPLETED) {
            System.out.println("[Booking] Cannot cancel a completed booking.");
            return;
        }
        this.status = BookingStatus.CANCELLED;
        System.out.println("[Booking] " + bookingId + " CANCELLED");
    }

    /** STATE TRANSITION: CONFIRMED → COMPLETED */
    public void complete() {
        this.status = BookingStatus.COMPLETED;
        System.out.println("[Booking] " + bookingId + " COMPLETED");
    }

    /** Calculate cost based on days × pricePerDay */
    public double calculateCost(double pricePerDay) {
        long days = ChronoUnit.DAYS.between(startDate, endDate);
        if (days <= 0) days = 1;
        this.totalCost = days * pricePerDay;
        System.out.println("[Booking] Cost for " + days + " days @ ₹" + pricePerDay + "/day = ₹" + totalCost);
        return totalCost;
    }

    /** Apply coupon discount */
    public double applyCouponDiscount(double discountPct) {
        double discount = totalCost * (discountPct / 100.0);
        totalCost -= discount;
        System.out.println("[Booking] Coupon applied! Discount: ₹" + discount + " | New total: ₹" + totalCost);
        return totalCost;
    }

    public long getDurationDays() {
        return ChronoUnit.DAYS.between(startDate, endDate);
    }

    // Getters & Setters
    public String        getBookingId()              { return bookingId; }
    public String        getCustomerId()             { return customerId; }
    public String        getVehicleId()              { return vehicleId; }
    public String        getDriverId()               { return driverId; }
    public void          setDriverId(String id)      { this.driverId = id; }
    public LocalDate     getStartDate()              { return startDate; }
    public LocalDate     getEndDate()                { return endDate; }
    public BookingStatus getStatus()                 { return status; }
    public void          setStatus(BookingStatus s)  { this.status = s; }
    public double        getTotalCost()              { return totalCost; }
    public void          setTotalCost(double c)      { this.totalCost = c; }
    public String        getCouponId()               { return couponId; }
    public void          setCouponId(String id)      { this.couponId = id; }
    public String        getPaymentId()              { return paymentId; }
    public void          setPaymentId(String id)     { this.paymentId = id; }

    @Override
    public String toString() {
        return String.format("Booking{id='%s', customer='%s', vehicle='%s', %s to %s, status=%s, cost=₹%.2f}",
            bookingId, customerId, vehicleId, startDate, endDate, status, totalCost);
    }
}
