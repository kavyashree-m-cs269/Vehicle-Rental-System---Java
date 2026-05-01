package com.vrs.models;

import java.util.ArrayList;
import java.util.List;

/**
 * CUSTOMER - extends User
 * OOP Principle: Inheritance, Polymorphism
 * A registered end-user who books vehicles.
 */
public class Customer extends User {
    private String phone;
    private List<Booking> bookings;
    private List<Review>  reviews;

    public Customer(String userId, String email, String name, String phone) {
        super(userId, email, name, "customer");
        this.phone    = phone;
        this.bookings = new ArrayList<>();
        this.reviews  = new ArrayList<>();
    }

    @Override
    public void register() {
        System.out.println("[Customer] Registered: " + getName() + " | " + getEmail());
    }

    @Override
    public String getDashboardView() {
        return "customer_dashboard";
    }

    /** Search available vehicles (delegates to VehicleController) */
    public List<Vehicle> searchVehicle(String type) {
        System.out.println("[Customer] Searching vehicles of type: " + type);
        return new ArrayList<>(); // Filled by controller
    }

    /** Create a booking record */
    public Booking bookVehicle(Vehicle vehicle, String startDate, String endDate) {
        System.out.println("[Customer] " + getName() + " booking vehicle: " + vehicle.getVehicleId());
        Booking booking = new Booking(
            "BK" + System.currentTimeMillis(),
            getUserId(), vehicle.getVehicleId(),
            startDate, endDate
        );
        bookings.add(booking);
        return booking;
    }

    /** Cancel an existing booking */
    public void cancelBooking(Booking booking) {
        System.out.println("[Customer] Cancelling booking: " + booking.getBookingId());
        booking.cancel();
    }

    /** Submit a review after completed booking */
    public Review rateAndReview(String vehicleId, int rating, String comment) {
        System.out.println("[Customer] Submitting review for vehicle: " + vehicleId);
        Review review = new Review(
            "RV" + System.currentTimeMillis(),
            getUserId(), vehicleId, rating, comment
        );
        reviews.add(review);
        return review;
    }

    public String       getPhone()               { return phone; }
    public void         setPhone(String phone)   { this.phone = phone; }
    public List<Booking> getBookings()           { return bookings; }
    public List<Review>  getReviews()            { return reviews; }

    @Override
    public String toString() {
        return "Customer{id='" + getUserId() + "', name='" + getName() + "', phone='" + phone + "'}";
    }
}
