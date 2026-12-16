package com.itmonitoring.detectionservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import tools.jackson.databind.json.JsonMapper;

@Component
public class IncidentPublisher {

    private static final Logger log = LoggerFactory.getLogger(IncidentPublisher.class);

    private final KafkaTemplate<String, String> kafka;
    private final String topic;
    private final long sendTimeoutMillis;
    private final JsonMapper mapper = JsonMapper.builder().build();

    public IncidentPublisher(KafkaTemplate<String, String> kafka,
                             @Value("${detection.incidents-topic:incidents}") String topic,
                             @Value("${detection.incident-send-timeout:10s}") Duration sendTimeout) {
        this.kafka = kafka;
        this.topic = topic;
        this.sendTimeoutMillis = sendTimeout.toMillis();
    }

    public void publish(Incident incident) {
        try {
            kafka.send(topic, incident.device(), mapper.writeValueAsString(IncidentEvent.from(incident)))
                    .get(sendTimeoutMillis, TimeUnit.MILLISECONDS);
            log.info("Published incident {} to {}", incident.id(), topic);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Interrupted while publishing incident {}", incident.id(), e);
        } catch (Exception e) {
            log.error("Could not publish incident {}", incident.id(), e);
        }
    }
}
