package com.itmonitoring.aiagentservice;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IncidentContractTest {
    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    void parsesDetectionIncidentJsonIncludingPersistedTimestamp() {
        Incident incident = mapper.readValue("""
                {"id":17,"device":"sw1","event":"PORT_DOWN","severity":"CRITICAL",
                 "reason":"Critical event","openedAt":"2026-12-11T12:00:00Z"}
                """, Incident.class);
        assertEquals(17L, incident.id());
        assertEquals("2026-12-11T12:00:00Z", incident.openedAt());
    }

    @Test
    void parsesOllamaConfidenceField() {
        AgentService.ModelAnswer answer = mapper.readValue(
                "{\"diagnosis\":\"port down\",\"action\":\"RESET_PORT\",\"confidence\":0.8}",
                AgentService.ModelAnswer.class);
        assertEquals(0.8, answer.confidence());
    }

    @Test
    void classifierEventNameAllowsBlockIpRecommendation() {
        assertTrue(EventPolicy.isAllowed("AUTH_FAILURE", ActionType.BLOCK_IP));
    }
}
