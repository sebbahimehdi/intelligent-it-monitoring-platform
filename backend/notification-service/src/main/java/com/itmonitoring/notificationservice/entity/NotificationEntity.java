package com.itmonitoring.notificationservice.entity;

import com.itmonitoring.notificationservice.dto.IncidentNotificationEvent;
import com.itmonitoring.notificationservice.dto.NotificationResponse;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notifications")
public class NotificationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, unique = true, updatable = false)
    private UUID eventId;

    @Column(name = "incident_id", nullable = false, unique = true, updatable = false)
    private Long incidentId;

    @Column(nullable = false, length = 100, updatable = false)
    private String device;

    @Column(name = "event_type", nullable = false, length = 100, updatable = false)
    private String eventType;

    @Column(nullable = false, length = 20, updatable = false)
    private String severity;

    @Column(nullable = false, columnDefinition = "TEXT", updatable = false)
    private String message;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "is_read", nullable = false)
    private boolean read;

    @Column(name = "read_at")
    private Instant readAt;

    protected NotificationEntity() {
    }

    public static NotificationEntity from(IncidentNotificationEvent event) {
        NotificationEntity entity = new NotificationEntity();
        entity.eventId = event.eventId();
        entity.incidentId = event.incidentId();
        entity.device = event.device();
        entity.eventType = event.event();
        entity.severity = event.severity();
        entity.message = event.message();
        entity.createdAt = event.timestampInstant();
        entity.read = false;
        return entity;
    }

    public void markRead(Instant readAt) {
        if (!read) {
            this.read = true;
            this.readAt = readAt;
        }
    }

    public NotificationResponse toResponse() {
        return new NotificationResponse(id, eventId, incidentId, device, eventType, severity,
                message, createdAt, read, readAt);
    }

    public Long getId() {
        return id;
    }

    public UUID getEventId() {
        return eventId;
    }

    public Long getIncidentId() {
        return incidentId;
    }

    public String getDevice() {
        return device;
    }

    public String getEventType() {
        return eventType;
    }

    public String getSeverity() {
        return severity;
    }

    public String getMessage() {
        return message;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public boolean isRead() {
        return read;
    }

    public Instant getReadAt() {
        return readAt;
    }
}
