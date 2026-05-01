package com.vrs.patterns;

import com.vrs.models.*;
import java.util.ArrayList;
import java.util.List;

// ============================================================
// 1. SINGLETON PATTERN - DatabaseConnection
//    Only ONE database connection exists across the entire app.
// ============================================================
class DatabaseConnection {
    private static DatabaseConnection instance;
    private String connectionUrl;
    private boolean connected;

    private DatabaseConnection() {
        this.connectionUrl = "jdbc:sqlite:vehicle_rental.db";
        this.connected     = true;
        System.out.println("[Singleton] DatabaseConnection created — URL: " + connectionUrl);
    }

    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }

    public boolean isConnected() { return connected; }
    public String  getUrl()      { return connectionUrl; }

    public Object executeQuery(String sql) {
        System.out.println("[DB] Executing: " + sql);
        return new ArrayList<>();
    }
}


// ============================================================
// 2. FACTORY PATTERN - UserFactory
//    Creates Customer or Admin objects without exposing "new"
// ============================================================
class UserFactory {
    public static User createUser(String type, String userId,
                                  String email, String name, String extra) {
        switch (type.toLowerCase()) {
            case "customer":
                System.out.println("[Factory] Creating Customer: " + name);
                return new Customer(userId, email, name, extra); // extra = phone
            case "admin":
                System.out.println("[Factory] Creating Admin: " + name);
                return new Admin(userId, email, name, extra);    // extra = adminId
            default:
                throw new IllegalArgumentException("[Factory] Unknown user type: " + type);
        }
    }
}


// ============================================================
// 3. OBSERVER PATTERN - NotificationService
//    When a booking event occurs, all registered observers
//    (Email, SMS, Push) are automatically notified.
// ============================================================
interface NotificationObserver {
    void update(String event, String userId, String message);
}

class EmailObserver implements NotificationObserver {
    @Override
    public void update(String event, String userId, String message) {
        System.out.println("[Observer:EMAIL] To user " + userId + " | Event: " + event + " | " + message);
    }
}

class SMSObserver implements NotificationObserver {
    @Override
    public void update(String event, String userId, String message) {
        System.out.println("[Observer:SMS] To user " + userId + " | Event: " + event + " | " + message);
    }
}

class PushObserver implements NotificationObserver {
    @Override
    public void update(String event, String userId, String message) {
        System.out.println("[Observer:PUSH] To user " + userId + " | Event: " + event + " | " + message);
    }
}

class NotificationService {
    private List<NotificationObserver> observers = new ArrayList<>();

    public void subscribe(NotificationObserver observer) {
        observers.add(observer);
        System.out.println("[NotificationService] Observer registered: " + observer.getClass().getSimpleName());
    }

    public void notifyAll(String event, String userId, String message) {
        System.out.println("[NotificationService] Broadcasting event: " + event);
        for (NotificationObserver obs : observers) {
            obs.update(event, userId, message);
        }
    }
}


// ============================================================
// 4. STRATEGY PATTERN - PaymentStrategy
//    Payment method can be swapped at runtime without changing
//    the booking flow.
// ============================================================
interface PaymentStrategy {
    boolean pay(double amount);
    String  getMethodName();
}

class CreditCardStrategy implements PaymentStrategy {
    private String cardNumber;
    public CreditCardStrategy(String cardNumber) { this.cardNumber = cardNumber; }
    @Override public boolean pay(double amount) {
        System.out.println("[Strategy:CreditCard] Charging ₹" + amount + " to card ending " + cardNumber.substring(cardNumber.length()-4));
        return true;
    }
    @Override public String getMethodName() { return "CREDIT_CARD"; }
}

class UPIStrategy implements PaymentStrategy {
    private String upiId;
    public UPIStrategy(String upiId) { this.upiId = upiId; }
    @Override public boolean pay(double amount) {
        System.out.println("[Strategy:UPI] Charging ₹" + amount + " to UPI ID: " + upiId);
        return true;
    }
    @Override public String getMethodName() { return "UPI"; }
}

class NetBankingStrategy implements PaymentStrategy {
    private String bankCode;
    public NetBankingStrategy(String bankCode) { this.bankCode = bankCode; }
    @Override public boolean pay(double amount) {
        System.out.println("[Strategy:NetBanking] Charging ₹" + amount + " via bank: " + bankCode);
        return true;
    }
    @Override public String getMethodName() { return "NET_BANKING"; }
}

/** Context class that uses a PaymentStrategy */
class PaymentContext {
    private PaymentStrategy strategy;
    public void setStrategy(PaymentStrategy strategy) {
        this.strategy = strategy;
        System.out.println("[PaymentContext] Strategy set: " + strategy.getMethodName());
    }
    public boolean executePayment(double amount) {
        if (strategy == null) throw new IllegalStateException("No payment strategy set!");
        return strategy.pay(amount);
    }
}


// ============================================================
// 5. FACADE PATTERN - BookingFacade
//    Hides the complexity of the full booking flow behind ONE
//    simple method: createBooking()
// ============================================================
class BookingFacade {
    private final NotificationService notificationService;
    private final PaymentContext      paymentContext;

    public BookingFacade() {
        this.notificationService = new NotificationService();
        this.notificationService.subscribe(new EmailObserver());
        this.notificationService.subscribe(new SMSObserver());
        this.notificationService.subscribe(new PushObserver());
        this.paymentContext = new PaymentContext();
    }

    /**
     * FACADE: One call coordinates:
     *   1. Check vehicle availability
     *   2. Create booking record
     *   3. Calculate cost (with optional coupon)
     *   4. Process payment via strategy
     *   5. Confirm booking
     *   6. Send notifications
     *   7. Write audit log
     */
    public Booking createBooking(Customer customer, Vehicle vehicle,
                                 String startDate, String endDate,
                                 PaymentStrategy paymentStrategy,
                                 Coupon coupon) {
        System.out.println("\n========== BOOKING FACADE START ==========");

        // Step 1: Check availability
        if (!vehicle.getAvailability()) {
            System.out.println("[Facade] Vehicle not available!");
            return null;
        }

        // Step 2: Create booking
        Booking booking = customer.bookVehicle(vehicle, startDate, endDate);
        AuditLog.record(customer.getUserId(), "BOOKING_CREATED", booking.getBookingId());

        // Step 3: Calculate cost
        double cost = booking.calculateCost(vehicle.getPricePerDay());

        // Step 4: Apply coupon if provided
        if (coupon != null && coupon.isValid()) {
            cost = coupon.apply(cost);
            booking.setTotalCost(cost);
            booking.setCouponId(coupon.getCouponId());
            AuditLog.record(customer.getUserId(), "COUPON_APPLIED", coupon.getCouponId());
        } else {
            booking.setTotalCost(cost);
        }

        // Step 5: Process payment
        paymentContext.setStrategy(paymentStrategy);
        boolean paid = paymentContext.executePayment(booking.getTotalCost());
        if (!paid) {
            booking.cancel();
            AuditLog.record(customer.getUserId(), "PAYMENT_FAILED", booking.getBookingId());
            System.out.println("[Facade] Payment failed — booking cancelled.");
            return booking;
        }
        Payment payment = new Payment("PAY" + System.currentTimeMillis(),
            booking.getBookingId(), booking.getTotalCost(), Payment.PaymentMethod.CREDIT_CARD);
        payment.setStatus(Payment.PaymentStatus.SUCCESS);
        booking.setPaymentId(payment.getPaymentId());
        AuditLog.record(customer.getUserId(), "PAYMENT_SUCCESS", payment.getPaymentId());

        // Step 6: Confirm booking & mark vehicle booked
        booking.confirm();
        vehicle.updateStatus(Vehicle.VehicleStatus.BOOKED);

        // Step 7: Notify
        notificationService.notifyAll("BOOKING_CONFIRMED", customer.getUserId(),
            "Booking " + booking.getBookingId() + " confirmed for ₹" + booking.getTotalCost());
        AuditLog.record(customer.getUserId(), "BOOKING_CONFIRMED", booking.getBookingId());

        System.out.println("========== BOOKING FACADE END ==========\n");
        return booking;
    }
}


// ============================================================
// 6. DECORATOR PATTERN - CouponDecorator
//    Wraps the base cost calculator to add discount behaviour.
// ============================================================
interface CostCalculator {
    double calculate(long days, double pricePerDay);
}

class BaseCostCalculator implements CostCalculator {
    @Override
    public double calculate(long days, double pricePerDay) {
        double cost = days * pricePerDay;
        System.out.println("[BaseCost] " + days + " days × ₹" + pricePerDay + " = ₹" + cost);
        return cost;
    }
}

class CouponDecorator implements CostCalculator {
    private CostCalculator wrapped;
    private double         discountPct;

    public CouponDecorator(CostCalculator wrapped, double discountPct) {
        this.wrapped     = wrapped;
        this.discountPct = discountPct;
    }

    @Override
    public double calculate(long days, double pricePerDay) {
        double base     = wrapped.calculate(days, pricePerDay);
        double discount = base * (discountPct / 100.0);
        double result   = base - discount;
        System.out.println("[Decorator:Coupon] " + discountPct + "% off → save ₹"
            + String.format("%.2f", discount) + " | Final: ₹" + String.format("%.2f", result));
        return result;
    }
}


// ============================================================
// PUBLIC WRAPPER - exposes all patterns for demo/testing
// ============================================================
public class DesignPatterns {

    public static void demonstrateAllPatterns() {
        System.out.println("\n╔══════════════════════════════════════════════════════╗");
        System.out.println("║       VEHICLE RENTAL SYSTEM — DESIGN PATTERNS        ║");
        System.out.println("╚══════════════════════════════════════════════════════╝\n");

        // --- 1. SINGLETON ---
        System.out.println("--- 1. SINGLETON PATTERN ---");
        DatabaseConnection db1 = DatabaseConnection.getInstance();
        DatabaseConnection db2 = DatabaseConnection.getInstance();
        System.out.println("Same instance? " + (db1 == db2));  // true

        // --- 2. FACTORY ---
        System.out.println("\n--- 2. FACTORY PATTERN ---");
        User customer = UserFactory.createUser("customer", "C001", "kavya@vrs.com", "Kavya", "9876543210");
        User admin    = UserFactory.createUser("admin",    "A001", "admin@vrs.com",  "Admin", "ADM001");
        System.out.println("Created: " + customer);
        System.out.println("Created: " + admin);

        // --- 3. OBSERVER ---
        System.out.println("\n--- 3. OBSERVER PATTERN ---");
        NotificationService ns = new NotificationService();
        ns.subscribe(new EmailObserver());
        ns.subscribe(new SMSObserver());
        ns.subscribe(new PushObserver());
        ns.notifyAll("BOOKING_CONFIRMED", "C001", "Your booking BK001 is confirmed!");

        // --- 4. STRATEGY ---
        System.out.println("\n--- 4. STRATEGY PATTERN ---");
        PaymentContext ctx = new PaymentContext();
        ctx.setStrategy(new UPIStrategy("kavya@upi"));
        ctx.executePayment(2500.0);
        ctx.setStrategy(new CreditCardStrategy("4111111111111234"));
        ctx.executePayment(2500.0);

        // --- 5. FACADE ---
        System.out.println("\n--- 5. FACADE PATTERN ---");
        Customer c = new Customer("C001", "kavya@vrs.com", "Kavya", "9876543210");
        Vehicle  v = new Vehicle("V001", "SUV", "Honda", "CR-V", 2023, "KA01AB1234", 2500.0, "F001");
        Coupon   coupon = new Coupon("CPN001", "SAVE10", 10.0, "2026-12-31");
        BookingFacade facade = new BookingFacade();
        Booking booking = facade.createBooking(c, v, "2026-04-15", "2026-04-18",
                                               new UPIStrategy("kavya@upi"), coupon);
        if (booking != null) System.out.println("Result: " + booking);

        // --- 6. DECORATOR ---
        System.out.println("\n--- 6. DECORATOR PATTERN ---");
        CostCalculator base      = new BaseCostCalculator();
        CostCalculator decorated = new CouponDecorator(base, 15.0);
        double finalCost = decorated.calculate(3, 2500.0);
        System.out.println("Final cost after decorator: ₹" + String.format("%.2f", finalCost));

        // --- 7. STATE (shown via Vehicle & Booking) ---
        System.out.println("\n--- 7. STATE PATTERN ---");
        Vehicle car = new Vehicle("V002", "Sedan", "Toyota", "Camry", 2022, "KA02CD5678", 1500.0, "F001");
        System.out.println("Initial: " + car.getStatus());
        car.updateStatus(Vehicle.VehicleStatus.BOOKED);
        System.out.println("After booking: " + car.getStatus());
        car.updateStatus(Vehicle.VehicleStatus.MAINTENANCE);
        System.out.println("After maintenance: " + car.getStatus());
        car.updateStatus(Vehicle.VehicleStatus.AVAILABLE);
        System.out.println("Back to: " + car.getStatus());

        System.out.println("\n╔══════════════════════════════════════════════════════╗");
        System.out.println("║              ALL PATTERNS DEMONSTRATED ✓             ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");
    }

    // Expose for controllers
    public static BookingFacade      getBookingFacade()      { return new BookingFacade(); }
    public static NotificationService getNotificationService(){ return new NotificationService(); }
    public static User createUser(String type, String userId, String email, String name, String extra) {
        return UserFactory.createUser(type, userId, email, name, extra);
    }
}
