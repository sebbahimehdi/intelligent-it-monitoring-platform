package com.itmonitoring.aiagentservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

@Component
public class DecisionPublisher {

    private static final Logger log = LoggerFactory.getLogger(DecisionPublisher.class);

    private final KafkaTemplate<String, String> kafka;
    private final String topic;
    private final JsonMapper mapper = JsonMapper.builder().build();

    public DecisionPublisher(KafkaTemplate<String, String> kafka,
                             @Value("${agent.decisions-topic}") String topic) {
        this.kafka = kafka;
        this.topic = topic;
    }

    public void publish(Decision decision) {
        try {
            kafka.send(topic, decision.device(), mapper.writeValueAsString(decision));
        } catch (RuntimeException e) {
            log.error("Could not publish decision for incident {}", decision.incidentId(), e);
        }
    }
}