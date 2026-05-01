package com.vrs.models;

import java.time.LocalDateTime;

/**
 * NOTIFICATION - System-generated message on key events
 * Pattern: OBSERVER (this is the "update" message sent to observers)
 * OOP: Encapsulation, Polymorphism via NotificationType
 */
public class Notification {

    public enum NotificationType { EMAIL, SMS, PUSH }

    private String           notifId;
    private String           userId;
    private NotificationType type;
    private String           message;
    private boolean          read;
    private LocalDateTime    createdAt;

    public Notification(String notifId, String userId, NotificationType type, String message) {
        this.notifId   = notifId;
        this.userId    = userId;
        this.type      = type;
        this.message   = message;
        this.read      = false;
        this.createdAt = LocalDateTime.now();
    }

    public void send() {
        System.out.println("[Notification:" + type + "] To user " + userId + ": " + message);
    }

    public void markRead() {
        this.read = true;
        System.out.println("[Notification] Marked as read: " + notifId);
    }

    public String           getNotifId()   { return notifId; }
    public String           getUserId()    { return userId; }
    public NotificationType getType()      { return type; }
    public String           getMessage()   { return message; }
    public boolean          isRead()       { return read; }
    public LocalDateTime    getCreatedAt() { return createdAt; }

    @Override
    public String toString() {
        return "Notification{id='" + notifId + "', type=" + type + ", message='" + message + "', read=" + read + "}";
    }
}
