package com.itmonitoring.notificationservice.service;

public class NotificationNotFoundException extends RuntimeException {
    public NotificationNotFoundException(long id) {
        super("Notification not found: " + id);
    }
}
