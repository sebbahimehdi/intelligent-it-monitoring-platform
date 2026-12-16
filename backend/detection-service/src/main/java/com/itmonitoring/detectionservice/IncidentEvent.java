package com.itmonitoring.detectionservice;

/** Stable Kafka payload consumed by the AI Agent Service. */
public record IncidentEvent(Long id, String device, String event, String severity,
                            String reason, String openedAt) {

    public static IncidentEvent from(Incident incident) {
        return new IncidentEvent(incident.id(), incident.device(), incident.event(), incident.severity(),
                incident.reason(), incident.openedAt().toString());
    }
}
