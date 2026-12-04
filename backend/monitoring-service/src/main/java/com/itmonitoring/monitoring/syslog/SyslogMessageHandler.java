package com.itmonitoring.monitoring.syslog;

import com.itmonitoring.monitoring.entity.Log;
import com.itmonitoring.monitoring.service.LogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Component
public class SyslogMessageHandler {

    private static final Logger log = LoggerFactory.getLogger(SyslogMessageHandler.class);
    private static final String EVENT_TYPE = "SYSLOG_MESSAGE";

    private final SyslogParser parser;
    private final RecentSyslogMessageFilter duplicateFilter;
    private final LogService logService;
    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    public SyslogMessageHandler(SyslogParser parser, RecentSyslogMessageFilter duplicateFilter, LogService logService) {
        this.parser = parser;
        this.duplicateFilter = duplicateFilter;
        this.logService = logService;
    }

    public void handle(String rawMessage, String sourceIp) {
        Optional<ParsedSyslogMessage> parsed = parser.parse(rawMessage);
        if (parsed.isEmpty()) {
            log.warn("Discarded malformed Syslog datagram from {}", sourceIp);
            return;
        }
        if (duplicateFilter.isDuplicate(sourceIp, rawMessage)) {
            log.debug("Discarded duplicate Syslog datagram from {}", sourceIp);
            return;
        }

        ParsedSyslogMessage message = parsed.get();
        String device = message.hostname() == null || message.hostname().isBlank() ? sourceIp : message.hostname();
        String severity = message.severity().detectionSeverity();
        Log entity = new Log();
        entity.setSourceService("syslog");
        entity.setLevel(severity);
        entity.setMessage(message.message().isBlank() ? rawMessage : message.message());
        entity.setSourceIp(sourceIp);
        entity.setEventTimestamp(OffsetDateTime.ofInstant(message.timestamp(), ZoneOffset.UTC));
        entity.setExternalEventId(duplicateFilter.eventId(sourceIp, rawMessage));
        entity.setRawPayload(createNetworkPayload(device, severity));

        Log saved = logService.saveLog(entity);
        duplicateFilter.remember(sourceIp, rawMessage);
        log.info("Ingested Syslog event: logId={} device={} sourceIp={} severity={}",
                saved.getId(), device, sourceIp, severity);
    }

    private String createNetworkPayload(String device, String severity) {
        Map<String, String> payload = new LinkedHashMap<>();
        payload.put("device", device);
        payload.put("event", EVENT_TYPE);
        payload.put("severity", severity);
        try {
            return jsonMapper.writeValueAsString(payload);
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Could not encode Syslog event payload", exception);
        }
    }
}
