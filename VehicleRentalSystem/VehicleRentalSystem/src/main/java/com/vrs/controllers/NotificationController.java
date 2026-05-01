package com.vrs.controllers;

import com.vrs.models.*;
import com.vrs.views.ConsoleView;

/**
 * NOTIFICATION CONTROLLER
 * USE CASE: "include" Send Notification
 * Pattern: OBSERVER — notifies all registered channels
 */
public class NotificationController {

    private final ConsoleView view;

    public NotificationController() {
        this.view = new ConsoleView();
    }

    public Notification sendNotification(String userId,
                                          Notification.NotificationType type,
                                          String message) {
        String notifId = "NTF" + System.currentTimeMillis();
        Notification notif = new Notification(notifId, userId, type, message);
        notif.send();
        return notif;
    }

    /** Broadcast to all channels (EMAIL + SMS + PUSH) */
    public void broadcastNotification(String userId, String message) {
        for (Notification.NotificationType t : Notification.NotificationType.values()) {
            sendNotification(userId, t, message);
        }
    }
}
