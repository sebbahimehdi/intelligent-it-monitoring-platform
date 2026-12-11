package com.itmonitoring.remediationservice;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Decision(Long incidentId, String device, String event,
                       String diagnosis, String action, String status) {}