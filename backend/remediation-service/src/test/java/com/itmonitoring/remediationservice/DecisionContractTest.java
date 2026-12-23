package com.itmonitoring.remediationservice;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DecisionContractTest {
    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    void parsesDecisionJsonPublishedByAiAgent() {
        Decision decision = mapper.readValue("""
                {"incidentId":17,"device":"sw1","event":"PORT_DOWN",
                 "diagnosis":"Single port failure","action":"RESET_PORT","status":"AUTO_APPROVED","confidence":0.8}
                """, Decision.class);
        assertEquals(17L, decision.incidentId());
        assertEquals("RESET_PORT", decision.action());
        assertEquals(0.8, decision.confidence());
    }
}
