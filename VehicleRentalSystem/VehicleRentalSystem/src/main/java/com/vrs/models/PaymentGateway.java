package com.vrs.models;

/**
 * PAYMENT GATEWAY - External service abstracted as a class
 * Pattern: FACADE (hides complex 3rd-party integration)
 * OOP: Single Responsibility Principle
 */
public class PaymentGateway {
    private String gatewayId;
    private String provider;  // e.g., "Razorpay", "Stripe"

    public PaymentGateway(String gatewayId, String provider) {
        this.gatewayId = gatewayId;
        this.provider  = provider;
    }

    public boolean chargeCard(double amount, String method) {
        System.out.println("[PaymentGateway:" + provider + "] Charging ₹" + amount + " via " + method);
        // Simulate 90% success rate
        boolean success = Math.random() > 0.1;
        System.out.println("[PaymentGateway:" + provider + "] Result: " + (success ? "SUCCESS" : "FAILED"));
        return success;
    }

    public boolean processRefund(double amount, String transactionRef) {
        System.out.println("[PaymentGateway:" + provider + "] Refunding ₹" + amount + " for Ref: " + transactionRef);
        return true;
    }

    public String getGatewayId() { return gatewayId; }
    public String getProvider()  { return provider; }
}
