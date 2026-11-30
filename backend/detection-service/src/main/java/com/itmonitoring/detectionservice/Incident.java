package com.itmonitoring.detectionservice;

import java.time.Instant;

public record Incident(
        Long id,
        String device,
        String event,
        String severity,
        String reason,
        Instant openedAt
) {}