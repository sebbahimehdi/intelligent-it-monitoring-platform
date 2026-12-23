package com.itmonitoring.remediationservice;

/** Matches the decision JSON emitted by the AI Agent Service. */
public record Decision(Long incidentId, String device, String event,
                       String diagnosis, String action, String status, Double confidence) {}
