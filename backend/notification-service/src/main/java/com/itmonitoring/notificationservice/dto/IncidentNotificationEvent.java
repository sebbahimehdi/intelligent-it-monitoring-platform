package com.itmonitoring.notificationservice.dto;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.UUID;

public record IncidentNotificationEvent(
        UUID eventId,
        Long incidentId,
        String device,
        String event,
        String severity,
        String message,
        String timestamp
) {
    public boolean isValid() {
        if (eventId == null || incidentId == null || incidentId < 1
                || isBlank(device) || isBlank(event) || isBlank(message)
                || !("INFO".equals(severity) || "WARNING".equals(severity) || "CRITICAL".equals(severity))
                || isBlank(timestamp)) {
            return false;
        }
        try {
            timestampInstant();
            return true;
        } catch (RuntimeException exception) {
            return false;
        }
    }

    public Instant timestampInstant() {
        try {
            return Instant.parse(timestamp);
        } catch (RuntimeException ignored) {
            return OffsetDateTime.parse(timestamp).toInstant();
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
