package com.itmonitoring.monitoring.syslog;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SyslogParserTest {

    private final SyslogParser parser = new SyslogParser();

    @Test
    void parsesRfc5424WithStructuredDataAndOffsetTimestamp() {
        var parsed = parser.parse("<132>1 2026-12-01T10:15:30+01:00 Router-01 net 42 ID47 "
                + "[origin ip=\"192.0.2.10\"] Interface GigabitEthernet0/0 changed state to down");

        assertTrue(parsed.isPresent());
        assertEquals("Router-01", parsed.get().hostname());
        assertEquals(SyslogSeverity.WARNING, parsed.get().severity());
        assertEquals("2026-12-01T09:15:30Z", parsed.get().timestamp().toString());
        assertEquals("Interface GigabitEthernet0/0 changed state to down", parsed.get().message());
    }

    @Test
    void parsesRfc3164AndMapsNoticeToWarning() {
        var parsed = parser.parse("<13>Nov 30 14:45:12 Router-02 sshd[123]: login accepted");

        assertTrue(parsed.isPresent());
        assertEquals("Router-02", parsed.get().hostname());
        assertEquals(SyslogSeverity.NOTICE, parsed.get().severity());
        assertEquals("sshd[123]: login accepted", parsed.get().message());
    }

    @Test
    void mapsAllSyslogSeverityCodesToDetectionContract() {
        String[] expected = {"CRITICAL", "CRITICAL", "CRITICAL", "CRITICAL", "WARNING", "WARNING", "INFO", "INFO"};
        for (int code = 0; code < expected.length; code++) {
            assertEquals(expected[code], SyslogSeverity.fromPriority(code).detectionSeverity());
            assertEquals(expected[code], SyslogSeverity.fromPriority(16 + code).detectionSeverity());
        }
        assertThrows(IllegalArgumentException.class, () -> SyslogSeverity.fromPriority(192));
    }

    @Test
    void rejectsMalformedHeadersAndTimestamps() {
        assertTrue(parser.parse("not a syslog message").isEmpty());
        assertTrue(parser.parse("<999>Nov 30 14:45:12 Router bad priority").isEmpty());
        assertTrue(parser.parse("<13>1 not-a-date Router app 1 msgid - text").isEmpty());
    }
}
