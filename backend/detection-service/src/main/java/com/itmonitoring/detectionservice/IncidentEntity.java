package com.itmonitoring.detectionservice;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "incidents")
public class IncidentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String device;
    private String event;
    private String severity;
    private String reason;

    @Column(name = "opened_at")
    private Instant openedAt;

    protected IncidentEntity() {
    }

    public IncidentEntity(Incident i) {
        this.device = i.device();
        this.event = i.event();
        this.severity = i.severity();
        this.reason = i.reason();
        this.openedAt = i.openedAt();
    }

    public Incident toIncident() {
        return new Incident(id, device, event, severity, reason, openedAt);
    }
}