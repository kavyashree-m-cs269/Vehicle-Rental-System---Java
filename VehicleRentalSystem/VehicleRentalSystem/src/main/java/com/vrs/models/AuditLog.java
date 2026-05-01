package com.vrs.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * AUDIT LOG - Records every significant system action
 * OOP: Single Responsibility
 * Pattern: Used with SINGLETON (only one audit logger exists)
 */
public class AuditLog {
    private String        logId;
    private String        userId;
    private String        action;     // e.g., "BOOKING_CREATED", "PAYMENT_SUCCESS"
    private String        entityId;   // e.g., bookingId, vehicleId
    private LocalDateTime timestamp;

    // In-memory store (in real app, would persist to DB)
    private static final List<AuditLog> logs = new ArrayList<>();

    public AuditLog(String logId, String userId, String action, String entityId) {
        this.logId     = logId;
        this.userId    = userId;
        this.action    = action;
        this.entityId  = entityId;
        this.timestamp = LocalDateTime.now();
    }

    /** Record a new audit entry */
    public static void record(String userId, String action, String entityId) {
        AuditLog entry = new AuditLog(
            "LOG" + System.currentTimeMillis(), userId, action, entityId
        );
        logs.add(entry);
        System.out.println("[AuditLog] " + entry.timestamp + " | User:" + userId
                           + " | " + action + " | Entity:" + entityId);
    }

    /** Retrieve all logs (Admin only) */
    public static List<AuditLog> retrieve() {
        return new ArrayList<>(logs);
    }

    public String        getLogId()    { return logId; }
    public String        getUserId()   { return userId; }
    public String        getAction()   { return action; }
    public String        getEntityId() { return entityId; }
    public LocalDateTime getTimestamp(){ return timestamp; }

    @Override
    public String toString() {
        return String.format("AuditLog{%s | user='%s' | action='%s' | entity='%s'}",
            timestamp, userId, action, entityId);
    }
}
