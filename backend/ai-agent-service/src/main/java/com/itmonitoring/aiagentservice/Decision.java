package com.itmonitoring.aiagentservice;

public record Decision(Long incidentId, String device, String event,
                       String diagnosis, ActionType action, String status, Double confidence) {}
