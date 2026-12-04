package com.itmonitoring.detectionservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
public class IncidentNotificationPublisher {

    private static final Logger log = LoggerFactory.getLogger(IncidentNotificationPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String topic;
    private final long sendTimeoutMillis;
    private final JsonMapper mapper = JsonMapper.builder().build();

    public IncidentNotificationPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${detection.notification-topic:incident-notifications}") String topic,
            @Value("${detection.notification-send-timeout:10s}") Duration sendTimeout
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
        this.sendTimeoutMillis = sendTimeout.toMillis();
    }

    public void publish(Incident incident) {
        IncidentNotificationEvent event = new IncidentNotificationEvent(
                UUID.randomUUID(), incident.id(), incident.device(), incident.event(), incident.severity(),
                incident.reason(), incident.openedAt().toString());
        try {
            String json = mapper.writeValueAsString(event);
            kafkaTemplate.send(topic, incident.device(), json).get(sendTimeoutMillis, TimeUnit.MILLISECONDS);
            log.info("Published notification event for incident {} to {}", incident.id(), topic);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            log.error("Interrupted while publishing notification event for incident {}", incident.id(), exception);
        } catch (Exception exception) {
            // The incident is already persisted. Keep detection processing independent of notification delivery.
            log.error("Could not publish notification event for persisted incident {}", incident.id(), exception);
        }
    }
}
