package com.itmonitoring.remediationservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

@Component
public class DecisionListener {

    private static final Logger log = LoggerFactory.getLogger(DecisionListener.class);

    private final JsonMapper mapper = JsonMapper.builder().build();
    private final RemediationService service;

    public DecisionListener(RemediationService service) {
        this.service = service;
    }

    @KafkaListener(topics = "${remediation.topic}", groupId = "${remediation.group-id}")
    public void onMessage(String raw) {
        Decision decision;
        try {
            decision = mapper.readValue(raw, Decision.class);
        } catch (RuntimeException e) {
            log.warn("Skipped bad decision message: {}", raw, e);
            return;
        }

        ActionLogEntity entry = service.handle(decision);
        log.info("Incident #{} action={} -> {}", decision.incidentId(), entry.action(), entry.status());
    }
}
