package com.vrs.controllers;

import com.vrs.models.*;
import com.vrs.dao.*;
import com.vrs.views.ConsoleView;
import java.util.List;

/**
 * BOOKING CONTROLLER - MVC Controller layer
 * Handles: Book Vehicle, View History, Cancel Booking, Rate & Review
 *
 * From Activity Diagram:
 *   Book Vehicle → Create Booking Record → Coupon? → Make Payment
 *   → Process via Gateway → SUCCESS? → Booking Confirmed
 *   → Cancel? → Process Refund
 *   → Rate & Review → Store Review → Record Audit Log
 */
public class BookingController {

    private final BookingDAO    bookingDAO;
    private final VehicleDAO    vehicleDAO;
    private final CouponDAO     couponDAO;
    private final ReviewDAO     reviewDAO;
    private final ConsoleView   view;
    private final NotificationController notifCtrl;

    public BookingController() {
        this.bookingDAO  = new BookingDAO();
        this.vehicleDAO  = new VehicleDAO();
        this.couponDAO   = new CouponDAO();
        this.reviewDAO   = new ReviewDAO();
        this.view        = new ConsoleView();
        this.notifCtrl   = new NotificationController();
    }

    /**
     * MAIN BOOKING FLOW (from Activity Diagram)
     * Step 1: Check availability
     * Step 2: Create booking record
     * Step 3: Calculate cost
     * Step 4: Apply coupon (optional - "extend" relation in Use Case)
     */
    public Booking createBooking(Customer customer, String vehicleId,
                                  String startDate, String endDate, String couponCode) {
        view.showMessage("\n[BookingController] Creating booking...");
        view.showMessage("  Customer : " + customer.getName());
        view.showMessage("  Vehicle  : " + vehicleId);
        view.showMessage("  Dates    : " + startDate + " → " + endDate);

        // Step 1: Check availability
        Vehicle vehicle = vehicleDAO.findById(vehicleId);
        if (vehicle == null || !vehicle.getAvailability()) {
            view.showError("Vehicle not available: " + vehicleId);
            AuditLog.record(customer.getUserId(), "BOOKING_FAILED_UNAVAILABLE", vehicleId);
            return null;
        }

        // Step 2: Create booking record
        String bookingId = "BK" + System.currentTimeMillis();
        Booking booking = new Booking(bookingId, customer.getUserId(), vehicleId, startDate, endDate);
        AuditLog.record(customer.getUserId(), "BOOKING_CREATED", bookingId);

        // Step 3: Calculate cost
        double cost = booking.calculateCost(vehicle.getPricePerDay());

        // Step 4: Apply coupon if provided (USE CASE: "extend" Apply Coupon/Discount)
        if (couponCode != null && !couponCode.isEmpty()) {
            Coupon coupon = couponDAO.findByCode(couponCode);
            if (coupon != null && coupon.isValid()) {
                cost = coupon.apply(cost);
                booking.setTotalCost(cost);
                booking.setCouponId(coupon.getCouponId());
                AuditLog.record(customer.getUserId(), "COUPON_APPLIED", coupon.getCouponId());
                view.showSuccess("Coupon applied! New total: ₹" + String.format("%.2f", cost));
            } else {
                view.showError("Invalid or expired coupon: " + couponCode);
                booking.setTotalCost(cost);
            }
        } else {
            booking.setTotalCost(cost);
        }

        bookingDAO.save(booking);
        view.showMessage("[BookingController] Booking created: " + bookingId
                         + " | Cost: ₹" + String.format("%.2f", cost));
        return booking;
    }

    /**
     * Called after successful payment to confirm booking
     * ACTIVITY: SUCCESS? YES → Send Notification → Booking Confirmed
     */
    public void confirmBooking(Booking booking, Vehicle vehicle) {
        booking.confirm();
        vehicle.updateStatus(Vehicle.VehicleStatus.BOOKED);
        vehicleDAO.save(vehicle);
        bookingDAO.save(booking);

        // USE CASE: "include" Send Notification
        notifCtrl.sendNotification(booking.getCustomerId(),
            Notification.NotificationType.EMAIL,
            "Booking " + booking.getBookingId() + " confirmed! Total: ₹"
            + String.format("%.2f", booking.getTotalCost()));

        AuditLog.record(booking.getCustomerId(), "BOOKING_CONFIRMED", booking.getBookingId());
        view.showSuccess("Booking CONFIRMED: " + booking.getBookingId());
    }

    /**
     * ACTIVITY: Cancel? YES → Cancel Booking → Process Refund
     * USE CASE: Cancel Booking → include Send Notification
     */
    public boolean cancelBooking(String bookingId, String customerId) {
        view.showMessage("[BookingController] Cancelling booking: " + bookingId);
        Booking booking = bookingDAO.findById(bookingId);
        if (booking == null) {
            view.showError("Booking not found: " + bookingId);
            return false;
        }
        if (!booking.getCustomerId().equals(customerId)) {
            view.showError("Unauthorized cancel attempt.");
            return false;
        }
        if (booking.getStatus() == Booking.BookingStatus.CANCELLED) {
            view.showError("Already cancelled.");
            return false;
        }

        booking.cancel();
        bookingDAO.save(booking);

        // Free up the vehicle
        Vehicle vehicle = vehicleDAO.findById(booking.getVehicleId());
        if (vehicle != null) {
            vehicle.updateStatus(Vehicle.VehicleStatus.AVAILABLE);
            vehicleDAO.save(vehicle);
        }

        // Notify
        notifCtrl.sendNotification(customerId,
            Notification.NotificationType.EMAIL,
            "Booking " + bookingId + " has been cancelled. Refund will be processed.");

        AuditLog.record(customerId, "BOOKING_CANCELLED", bookingId);
        view.showSuccess("Booking cancelled. Refund initiated for: " + bookingId);
        return true;
    }

    /**
     * USE CASE: View Booking History
     */
    public List<Booking> viewBookingHistory(String customerId) {
        view.showMessage("[BookingController] Fetching history for: " + customerId);
        List<Booking> history = bookingDAO.findByCustomer(customerId);
        if (history.isEmpty()) {
            view.showMessage("No bookings found.");
        } else {
            view.showMessage("Booking History (" + history.size() + " records):");
            history.forEach(b -> view.showMessage("  " + b));
        }
        return history;
    }

    /**
     * USE CASE: Rate & Review (post-booking)
     * ACTIVITY: Rate & Review → Store Review → Record Audit Log
     */
    public Review submitReview(Customer customer, String bookingId,
                                int rating, String comment) {
        view.showMessage("[BookingController] Submitting review for booking: " + bookingId);
        Booking booking = bookingDAO.findById(bookingId);
        if (booking == null || !booking.getCustomerId().equals(customer.getUserId())) {
            view.showError("Cannot review — booking not found or not yours.");
            return null;
        }
        if (booking.getStatus() != Booking.BookingStatus.COMPLETED
                && booking.getStatus() != Booking.BookingStatus.CONFIRMED) {
            view.showError("Can only review completed/confirmed bookings.");
            return null;
        }

        Review review = customer.rateAndReview(booking.getVehicleId(), rating, comment);
        review.submit();
        reviewDAO.save(review);

        // ACTIVITY: Record Audit Log
        AuditLog.record(customer.getUserId(), "REVIEW_SUBMITTED", review.getReviewId());
        view.showSuccess("Review submitted! Rating: " + rating + "/5");
        return review;
    }

    public Booking getBookingById(String bookingId) {
        return bookingDAO.findById(bookingId);
    }

    public List<Booking> getAllBookings() {
        return bookingDAO.findAll();
    }
}
