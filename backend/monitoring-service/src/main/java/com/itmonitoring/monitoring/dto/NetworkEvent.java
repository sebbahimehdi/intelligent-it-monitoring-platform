package com.itmonitoring.monitoring.dto;

/** JSON contract consumed by the Detection Service. */
public record NetworkEvent(
        String device,
        String event,
        String severity,
        String eventId,
        String timestamp,
        String source,
        String message
) {
}
