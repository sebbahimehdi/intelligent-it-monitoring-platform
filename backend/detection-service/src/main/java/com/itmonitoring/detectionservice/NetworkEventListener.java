package com.itmonitoring.detectionservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class NetworkEventListener {
    private static final Logger log = LoggerFactory.getLogger(NetworkEventListener.class);
    private final NetworkEventParser parser;
    private final DetectionEngine engine;
    private final IncidentStore store;
    private final IncidentPublisher incidentPublisher;
    private final EventClassifier classifier;
    private final IncidentNotificationPublisher notificationPublisher;

    public NetworkEventListener(NetworkEventParser parser, DetectionEngine engine, IncidentStore store,
                                IncidentPublisher incidentPublisher, EventClassifier classifier,
                                IncidentNotificationPublisher notificationPublisher) {
        this.parser = parser;
        this.engine = engine;
        this.store = store;
        this.incidentPublisher = incidentPublisher;
        this.classifier = classifier;
        this.notificationPublisher = notificationPublisher;
    }

    @KafkaListener(topics = "${detection.topic}", groupId = "${detection.group-id}")
    public void onMessage(String raw) {
        parser.parse(raw).map(classifier::classify).ifPresent(ev -> {
            log.info("Event received: device={} event={} severity={}", ev.device(), ev.event(), ev.severity());
            engine.evaluate(ev).ifPresent(incident -> {
                Incident saved = store.add(incident);
                incidentPublisher.publish(saved);
                notificationPublisher.publish(saved);
                log.warn("INCIDENT #{} on {}: {}", saved.id(), saved.device(), saved.reason());
            });
        });
    }
}
