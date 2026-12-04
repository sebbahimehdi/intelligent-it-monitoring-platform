package com.itmonitoring.detectionservice;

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
}
