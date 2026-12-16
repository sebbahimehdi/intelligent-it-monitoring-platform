package com.itmonitoring.detectionservice;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IncidentEventContractTest {

    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    void serializesTheIncidentFieldsExpectedByAiAgent() {
        String json = mapper.writeValueAsString(IncidentEvent.from(new Incident(
                17L, "sw1", "PORT_DOWN", "CRITICAL", "Critical event",
                Instant.parse("2026-12-11T12:00:00Z"))));

        IncidentEvent event = mapper.readValue(json, IncidentEvent.class);
        assertEquals(17L, event.id());
        assertEquals("2026-12-11T12:00:00Z", event.openedAt());
    }
}
