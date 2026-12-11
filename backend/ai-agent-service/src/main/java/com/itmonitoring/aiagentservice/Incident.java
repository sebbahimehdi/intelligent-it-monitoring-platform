package com.itmonitoring.aiagentservice;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Incident(Long id, String device, String event, String severity, String reason) {}