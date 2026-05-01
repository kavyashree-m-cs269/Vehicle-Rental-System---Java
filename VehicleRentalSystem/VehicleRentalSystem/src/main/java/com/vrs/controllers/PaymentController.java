package com.vrs.controllers;

import com.vrs.models.*;
import com.vrs.dao.*;
import com.vrs.views.ConsoleView;

/**
 * PAYMENT CONTROLLER - MVC Controller layer
 * Handles: Make Payment → Process via Gateway → SUCCESS/FAIL
 * From Activity Diagram: Payment → Coupon? → Make Payment → Process via Gateway → SUCCESS?
 * Pattern: STRATEGY (payment method switchable at runtime)
 */
public class PaymentController {

    private final PaymentDAO  paymentDAO;
    private final BookingDAO  bookingDAO;
    private final ConsoleView view;
    private final PaymentGateway gateway;
    private final NotificationController notifCtrl;

    public PaymentController() {
        this.paymentDAO = new PaymentDAO();
        this.bookingDAO = new BookingDAO();
        this.view       = new ConsoleView();
        this.gateway    = new PaymentGateway("GW001", "Razorpay");
        this.notifCtrl  = new NotificationController();
    }

    /**
     * ACTIVITY: Make Payment → Process via Gateway → SUCCESS?
     */
    public Payment processPayment(Booking booking, Payment.PaymentMethod method) {
        view.showMessage("\n[PaymentController] Processing payment...");
        view.showMessage("  Booking : " + booking.getBookingId());
        view.showMessage("  Amount  : ₹" + String.format("%.2f", booking.getTotalCost()));
        view.showMessage("  Method  : " + method);

        Payment payment = new Payment(
            "PAY" + System.currentTimeMillis(),
            booking.getBookingId(),
            booking.getTotalCost(),
            method
        );

        // Delegate to PaymentGateway (Facade/SRP)
        boolean success = payment.processPayment(gateway);

        paymentDAO.save(payment);

        if (success) {
            booking.setPaymentId(payment.getPaymentId());
            bookingDAO.save(booking);
            AuditLog.record(booking.getCustomerId(), "PAYMENT_SUCCESS", payment.getPaymentId());

            // ACTIVITY: SUCCESS? YES → Send Notification
            notifCtrl.sendNotification(booking.getCustomerId(),
                Notification.NotificationType.SMS,
                "Payment of ₹" + String.format("%.2f", booking.getTotalCost())
                + " successful! Ref: " + payment.getTransactionRef());

            view.showSuccess("Payment successful! Ref: " + payment.getTransactionRef());
        } else {
            AuditLog.record(booking.getCustomerId(), "PAYMENT_FAILED", payment.getPaymentId());
            view.showError("Payment failed. Please retry.");
        }
        return payment;
    }

    /**
     * ACTIVITY: Cancel → Process Refund
     */
    public boolean processRefund(String bookingId) {
        view.showMessage("[PaymentController] Processing refund for booking: " + bookingId);
        Payment payment = paymentDAO.findByBookingId(bookingId);
        if (payment == null) {
            view.showError("No payment found for booking: " + bookingId);
            return false;
        }
        boolean refunded = payment.refund();
        if (refunded) {
            paymentDAO.save(payment);
            AuditLog.record("SYSTEM", "REFUND_PROCESSED", bookingId);
            view.showSuccess("Refund of ₹" + payment.getAmount() + " processed.");
        }
        return refunded;
    }

    public Payment getPaymentByBooking(String bookingId) {
        return paymentDAO.findByBookingId(bookingId);
    }
}
