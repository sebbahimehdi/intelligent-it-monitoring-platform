package com.itmonitoring.detectionservice;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Component;

@Component
public class DetectionEngine {

    private static final Duration WINDOW = Duration.ofSeconds(60);
    private static final int WARNING_THRESHOLD = 3;

    private final Map<String, Deque<Instant>> warnings = new HashMap<>();
    private final AtomicLong ids = new AtomicLong(1);

    public synchronized Optional<Incident> evaluate(NetworkEvent ev) {
        Instant now = Instant.now();

        if ("CRITICAL".equals(ev.severity())) {
            return Optional.of(newIncident(ev, "Critical event", now));
        }

        if ("WARNING".equals(ev.severity())) {
            Deque<Instant> recent = warnings.computeIfAbsent(ev.device(), d -> new ArrayDeque<>());
            recent.addLast(now);
            while (!recent.isEmpty() && recent.peekFirst().isBefore(now.minus(WINDOW))) {
                recent.removeFirst();
            }
            if (recent.size() >= WARNING_THRESHOLD) {
                recent.clear();
                return Optional.of(newIncident(ev,
                        WARNING_THRESHOLD + " warnings from " + ev.device() + " within 60 seconds", now));
            }
        }

        return Optional.empty();
    }

    private Incident newIncident(NetworkEvent ev, String reason, Instant now) {
        return new Incident(ids.getAndIncrement(), ev.device(), ev.event(), ev.severity(), reason, now);
    }
}