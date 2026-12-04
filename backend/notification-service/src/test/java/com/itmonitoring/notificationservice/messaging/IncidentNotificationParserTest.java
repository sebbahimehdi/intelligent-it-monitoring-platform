package com.itmonitoring.notificationservice.messaging;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IncidentNotificationParserTest {

    private final IncidentNotificationParser parser = new IncidentNotificationParser();

    @Test
    void parsesValidIncidentNotification() {
        var result = parser.parse("""
                {"eventId":"123e4567-e89b-12d3-a456-426614174000","incidentId":12,
                "device":"Router-1","event":"INTERFACE_DOWN","severity":"CRITICAL",
                "message":"uplink down","timestamp":"2026-12-04T10:15:30Z"}
                """);

        assertTrue(result.isPresent());
        assertEquals(12L, result.orElseThrow().incidentId());
        assertEquals("CRITICAL", result.orElseThrow().severity());
    }

    @Test
    void discardsMalformedAndInvalidMessages() {
        assertTrue(parser.parse("not json").isEmpty());
        assertTrue(parser.parse("""
                {"eventId":"123e4567-e89b-12d3-a456-426614174000","incidentId":12,
                "device":"Router-1","event":"INTERFACE_DOWN","severity":"SEVERE",
                "message":"uplink down","timestamp":"bad-time"}
                """).isEmpty());
    }
}
