package com.vrs.models;

import java.time.LocalDateTime;

/**
 * PAYMENT - Financial transaction per booking
 * Pattern: STRATEGY (payment method is interchangeable)
 * OOP: Encapsulation of payment lifecycle
 */
public class Payment {

    public enum PaymentStatus { INITIATED, SUCCESS, FAILED, REFUNDED }
    public enum PaymentMethod { CREDIT_CARD, DEBIT_CARD, UPI, NET_BANKING, WALLET }

    private String        paymentId;
    private String        bookingId;
    private double        amount;
    private PaymentMethod method;
    private PaymentStatus status;
    private LocalDateTime createdAt;
    private String        transactionRef;

    public Payment(String paymentId, String bookingId, double amount, PaymentMethod method) {
        this.paymentId  = paymentId;
        this.bookingId  = bookingId;
        this.amount     = amount;
        this.method     = method;
        this.status     = PaymentStatus.INITIATED;
        this.createdAt  = LocalDateTime.now();
    }

    /** Delegates actual processing to PaymentGateway */
    public boolean processPayment(PaymentGateway gateway) {
        System.out.println("[Payment] Processing ₹" + amount + " via " + method);
        boolean result = gateway.chargeCard(amount, method.name());
        if (result) {
            this.status         = PaymentStatus.SUCCESS;
            this.transactionRef = "TXN" + System.currentTimeMillis();
            System.out.println("[Payment] SUCCESS - Ref: " + transactionRef);
        } else {
            this.status = PaymentStatus.FAILED;
            System.out.println("[Payment] FAILED");
        }
        return result;
    }

    /** Triggered on booking cancellation */
    public boolean refund() {
        if (this.status != PaymentStatus.SUCCESS) {
            System.out.println("[Payment] Cannot refund - status: " + status);
            return false;
        }
        this.status = PaymentStatus.REFUNDED;
        System.out.println("[Payment] Refund of ₹" + amount + " processed.");
        return true;
    }

    // Getters
    public String        getPaymentId()     { return paymentId; }
    public String        getBookingId()     { return bookingId; }
    public double        getAmount()        { return amount; }
    public PaymentMethod getMethod()        { return method; }
    public PaymentStatus getStatus()        { return status; }
    public void          setStatus(PaymentStatus s){ this.status = s; }
    public LocalDateTime getCreatedAt()     { return createdAt; }
    public String        getTransactionRef(){ return transactionRef; }

    @Override
    public String toString() {
        return String.format("Payment{id='%s', booking='%s', amount=₹%.2f, method=%s, status=%s}",
            paymentId, bookingId, amount, method, status);
    }
}
