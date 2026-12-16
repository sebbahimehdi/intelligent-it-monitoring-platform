package com.itmonitoring.aiagentservice;

/** Matches the incident JSON emitted by Detection Service. */
public record Incident(Long id, String device, String event, String severity, String reason, String openedAt) {}
