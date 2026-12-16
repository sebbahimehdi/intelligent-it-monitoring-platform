package com.itmonitoring.detectionservice;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NetworkEventListenerTest {

    @Test
    void publishesEachIncidentOnceToAiAndNotificationTopics() {
        NetworkEventParser parser = mock(NetworkEventParser.class);
        DetectionEngine engine = mock(DetectionEngine.class);
        IncidentStore store = mock(IncidentStore.class);
        IncidentPublisher incidents = mock(IncidentPublisher.class);
        IncidentNotificationPublisher notifications = mock(IncidentNotificationPublisher.class);
        NetworkEvent event = new NetworkEvent("sw1", "PORT_DOWN", "CRITICAL", "evt-1",
                "2026-12-11T12:00:00Z", "192.0.2.1", "Port down");
        Incident unsaved = new Incident(null, "sw1", "PORT_DOWN", "CRITICAL", "Critical event", Instant.now());
        Incident saved = new Incident(17L, "sw1", "PORT_DOWN", "CRITICAL", "Critical event", Instant.now());
        when(parser.parse("event-json")).thenReturn(Optional.of(event));
        when(engine.evaluate(event)).thenReturn(Optional.of(unsaved));
        when(store.add(unsaved)).thenReturn(saved);

        NetworkEventListener listener = new NetworkEventListener(parser, engine, store, incidents,
                new EventClassifier(), notifications);
        listener.onMessage("event-json");

        verify(incidents, times(1)).publish(saved);
        verify(notifications, times(1)).publish(saved);
    }
}
