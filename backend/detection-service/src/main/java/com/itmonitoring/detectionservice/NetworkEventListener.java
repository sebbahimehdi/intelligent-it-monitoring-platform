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
    private final IncidentPublisher publisher;
    private final EventClassifier classifier;
    private final NotificationPublisher notifier;

    public NetworkEventListener(NetworkEventParser parser, DetectionEngine engine,
                                IncidentStore store, IncidentPublisher publisher,
                                EventClassifier classifier, NotificationPublisher notifier) {
        this.parser = parser;
        this.engine = engine;
        this.store = store;
        this.publisher = publisher;
        this.classifier = classifier;
        this.notifier = notifier;
    }

    @KafkaListener(topics = "${detection.topic}", groupId = "${detection.group-id}")
    public void onMessage(String raw) {
        parser.parse(raw).map(classifier::classify).ifPresent(ev -> {
            log.info("Event received: device={} event={} severity={}", ev.device(), ev.event(), ev.severity());
            engine.evaluate(ev).ifPresent(incident -> {
                Incident saved = store.add(incident);
                publisher.publish(saved);
                notifier.publish(saved);
                log.warn("INCIDENT #{} on {}: {}", saved.id(), saved.device(), saved.reason());
            });
        });
    }
}