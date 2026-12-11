package com.itmonitoring.detectionservice;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

@Component
public class NotificationPublisher {

    private static final Logger log = LoggerFactory.getLogger(NotificationPublisher.class);

    private final KafkaTemplate<String, String> kafka;
    private final String topic;
    private final JsonMapper mapper = JsonMapper.builder().build();

    public NotificationPublisher(KafkaTemplate<String, String> kafka,
                                 @Value("${detection.notifications-topic}") String topic) {
        this.kafka = kafka;
        this.topic = topic;
    }

    public void publish(Incident i) {
        try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("eventId", UUID.randomUUID().toString());
            body.put("incidentId", i.id());
            body.put("device", i.device());
            body.put("event", i.event());
            body.put("severity", i.severity());
            body.put("message", i.reason());
            body.put("timestamp", i.openedAt().toString());
            kafka.send(topic, i.device(), mapper.writeValueAsString(body));
        } catch (RuntimeException e) {
            log.error("Could not publish notification for incident {}", i.id(), e);
        }
    }
}