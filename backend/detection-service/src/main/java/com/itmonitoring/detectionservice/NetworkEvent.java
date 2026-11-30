package com.itmonitoring.detectionservice;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NetworkEvent(
        String device,
        String event,
        String severity,
        String eventId,
        String timestamp,
        String source,
        String message
) {
    public boolean isValid() {
        return device != null && !device.isBlank()
                && event != null && !event.isBlank()
                && ("INFO".equals(severity) || "WARNING".equals(severity) || "CRITICAL".equals(severity));
    }
}