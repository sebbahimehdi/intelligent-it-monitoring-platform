package com.itmonitoring.remediationservice;

import java.time.Instant;

public record ActionView(Long id, Long incidentId, String device, String event, String action,
                         String status, String diagnosis, String detail,
                         Instant createdAt, Instant updatedAt) {}