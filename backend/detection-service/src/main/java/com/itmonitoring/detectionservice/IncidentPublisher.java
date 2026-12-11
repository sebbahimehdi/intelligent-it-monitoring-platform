package com.itmonitoring.detectionservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

@Component
public class IncidentPublisher {

    private static final Logger log = LoggerFactory.getLogger(IncidentPublisher.class);

    private final KafkaTemplate<String, String> kafka;
    private final String topic;
    private final JsonMapper mapper = JsonMapper.builder().build();

    public IncidentPublisher(KafkaTemplate<String, String> kafka,
                             @Value("${detection.incidents-topic}") String topic) {
        this.kafka = kafka;
        this.topic = topic;
    }

    public void publish(Incident incident) {
        try {
            kafka.send(topic, incident.device(), mapper.writeValueAsString(incident));
        } catch (RuntimeException e) {
            log.error("Could not publish incident {}", incident.id(), e);
        }
    }
}