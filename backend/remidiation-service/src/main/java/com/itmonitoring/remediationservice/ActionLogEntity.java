package com.itmonitoring.remediationservice;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "action_log")
public class ActionLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "incident_id")
    private Long incidentId;

    private String device;
    private String event;
    private String action;
    private String status;
    private String diagnosis;
    private String detail;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    protected ActionLogEntity() {
    }

    public ActionLogEntity(Long incidentId, String device, String event, String action, String diagnosis) {
        this.incidentId = incidentId;
        this.device = device;
        this.event = event;
        this.action = action;
        this.diagnosis = diagnosis == null ? null : diagnosis.substring(0, Math.min(500, diagnosis.length()));
        this.status = "NEW";
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public String action() {
        return action;
    }

    public String device() {
        return device;
    }

    public String status() {
        return status;
    }

    public void setStatus(String status, String detail) {
        this.status = status;
        this.detail = detail;
        this.updatedAt = Instant.now();
    }

    public ActionView toView() {
        return new ActionView(id, incidentId, device, event, action, status, diagnosis, detail, createdAt, updatedAt);
    }
}