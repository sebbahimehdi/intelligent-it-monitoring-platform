package com.itmonitoring.aiagentservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

@Component
public class IncidentListener {

    private static final Logger log = LoggerFactory.getLogger(IncidentListener.class);

    private final JsonMapper mapper = JsonMapper.builder().build();
    private final AgentService agent;
    private final DecisionStore store;
    private final DecisionPublisher publisher;

    public IncidentListener(AgentService agent, DecisionStore store, DecisionPublisher publisher) {
        this.agent = agent;
        this.store = store;
        this.publisher = publisher;
    }

    @KafkaListener(topics = "${agent.topic}", groupId = "${agent.group-id}")
    public void onMessage(String raw) {
        try {
            Incident incident = mapper.readValue(raw, Incident.class);
            Decision decision = agent.decide(incident);
            store.add(decision);
            publisher.publish(decision);
            log.info("DECISION for incident #{} ({}): action={} status={} diagnosis={}",
                    decision.incidentId(), decision.device(), decision.action(),
                    decision.status(), decision.diagnosis());
        } catch (RuntimeException e) {
            log.warn("Skipped bad incident message: {}", raw);
        }
    }
}