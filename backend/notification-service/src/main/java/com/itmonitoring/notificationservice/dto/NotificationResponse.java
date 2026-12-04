package com.itmonitoring.notificationservice.dto;

import java.time.Instant;
import java.util.UUID;

public record NotificationResponse(
        Long id,
        UUID eventId,
        Long incidentId,
        String device,
        String eventType,
        String severity,
        String message,
        Instant createdAt,
        boolean read,
        Instant readAt
) {
}
