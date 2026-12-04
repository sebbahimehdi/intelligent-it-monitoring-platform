package com.itmonitoring.monitoring.syslog;

import com.itmonitoring.monitoring.entity.Log;
import com.itmonitoring.monitoring.service.LogService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SyslogMessageHandlerTest {

    private static final String SOURCE_IP = "192.0.2.55";
    private static final String RFC5424_MESSAGE = "<131>1 2026-12-01T10:15:30Z Router-01 net 42 ID47 - "
            + "Link to GigabitEthernet0/0 changed state to down";

    @Test
    void mapsMessageToLogAndUsesExistingLogService() {
        LogService logService = mock(LogService.class);
        when(logService.saveLog(any(Log.class))).thenAnswer(invocation -> invocation.getArgument(0));
        SyslogMessageHandler handler = new SyslogMessageHandler(
                new SyslogParser(), new RecentSyslogMessageFilter(), logService);

        handler.handle(RFC5424_MESSAGE, SOURCE_IP);

        var captor = org.mockito.ArgumentCaptor.forClass(Log.class);
        verify(logService).saveLog(captor.capture());
        Log saved = captor.getValue();
        assertEquals("syslog", saved.getSourceService());
        assertEquals("CRITICAL", saved.getLevel());
        assertEquals("Link to GigabitEthernet0/0 changed state to down", saved.getMessage());
        assertEquals(SOURCE_IP, saved.getSourceIp());
        var payload = tools.jackson.databind.json.JsonMapper.builder().build().readTree(saved.getRawPayload());
        assertEquals("Router-01", payload.get("device").asString());
        assertEquals("SYSLOG_MESSAGE", payload.get("event").asString());
        assertEquals("CRITICAL", payload.get("severity").asString());
        assertEquals(64, saved.getExternalEventId().length());
    }

    @Test
    void skipsMalformedAndDuplicateMessages() {
        LogService logService = mock(LogService.class);
        when(logService.saveLog(any(Log.class))).thenAnswer(invocation -> invocation.getArgument(0));
        SyslogMessageHandler handler = new SyslogMessageHandler(
                new SyslogParser(), new RecentSyslogMessageFilter(), logService);

        handler.handle("malformed", SOURCE_IP);
        handler.handle(RFC5424_MESSAGE, SOURCE_IP);
        handler.handle(RFC5424_MESSAGE, SOURCE_IP);

        verify(logService, times(1)).saveLog(any(Log.class));
    }

    @Test
    void failedPersistenceDoesNotSuppressLaterRetry() {
        LogService logService = mock(LogService.class);
        when(logService.saveLog(any(Log.class)))
                .thenThrow(new RuntimeException("temporary persistence failure"))
                .thenAnswer(invocation -> invocation.getArgument(0));
        SyslogMessageHandler handler = new SyslogMessageHandler(
                new SyslogParser(), new RecentSyslogMessageFilter(), logService);

        assertThrows(RuntimeException.class, () -> handler.handle(RFC5424_MESSAGE, SOURCE_IP));
        handler.handle(RFC5424_MESSAGE, SOURCE_IP);
        handler.handle(RFC5424_MESSAGE, SOURCE_IP);

        verify(logService, times(2)).saveLog(any(Log.class));
    }
}
