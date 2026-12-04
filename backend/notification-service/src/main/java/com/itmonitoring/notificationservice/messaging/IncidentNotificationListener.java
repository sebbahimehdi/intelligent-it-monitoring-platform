package com.itmonitoring.notificationservice.messaging;

import com.itmonitoring.notificationservice.dto.IncidentNotificationEvent;
import com.itmonitoring.notificationservice.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class IncidentNotificationListener {

    private static final Logger log = LoggerFactory.getLogger(IncidentNotificationListener.class);

    private final IncidentNotificationParser parser;
    private final NotificationService notificationService;

    public IncidentNotificationListener(IncidentNotificationParser parser, NotificationService notificationService) {
        this.parser = parser;
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = "${notification.topic}", groupId = "${notification.group-id}")
    public void onMessage(String raw) {
        parser.parse(raw).ifPresent(this::storeNotification);
    }

    private void storeNotification(IncidentNotificationEvent event) {
        try {
            boolean stored = notificationService.process(event);
            if (stored) {
                log.info("Stored notification for incident {}", event.incidentId());
            } else {
                log.debug("Ignored duplicate notification for incident {}", event.incidentId());
            }
        } catch (RuntimeException exception) {
            log.error("Failed to store notification for incident {}; Kafka will retry", event.incidentId(), exception);
            throw exception;
        }
    }
}
