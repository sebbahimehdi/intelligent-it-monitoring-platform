
package com.itmonitoring.monitoring.service;

import com.itmonitoring.monitoring.entity.Log;
import com.itmonitoring.monitoring.dto.NetworkEvent;
import com.itmonitoring.monitoring.producer.NetworkEventProducer;
import com.itmonitoring.monitoring.repository.LogRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class LogService {

    private final LogRepository logRepository;
    private final NetworkEventProducer eventProducer;
    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    public LogService(LogRepository logRepository, NetworkEventProducer eventProducer) {
        this.logRepository = logRepository;
        this.eventProducer = eventProducer;
    }

    public Log saveLog(Log log) {
        NetworkEvent event = toNetworkEvent(log);
        String json;
        try {
            json = jsonMapper.writeValueAsString(event);
        } catch (RuntimeException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Log could not be converted to a network event", exception);
        }

        Log saved = logRepository.save(log);
        try {
            eventProducer.publish(event, json);
        } catch (NetworkEventProducer.KafkaPublishException exception) {
            throw new NetworkEventPublishFailedException(saved.getId(), exception);
        }
        return saved;
    }

    private NetworkEvent toNetworkEvent(Log log) {
        if (log == null || isBlank(log.getSourceService()) || isBlank(log.getLevel()) || isBlank(log.getMessage())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "sourceService, level, and message are required");
        }

        JsonNode payload;
        try {
            payload = isBlank(log.getRawPayload()) ? jsonMapper.createObjectNode()
                    : jsonMapper.readTree(log.getRawPayload());
        } catch (RuntimeException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "rawPayload must contain valid JSON", exception);
        }
        if (payload == null || !payload.isObject()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "rawPayload must be a JSON object");
        }

        String device = text(payload, "device");
        String eventName = text(payload, "event");
        String suppliedSeverity = text(payload, "severity");
        String severity = normalizeSeverity(isBlank(suppliedSeverity) ? log.getLevel() : suppliedSeverity);
        if (isBlank(device) || isBlank(eventName)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "rawPayload.device and rawPayload.event are required for detection");
        }
        if (severity == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "severity must be INFO, WARNING, CRITICAL, or a syslog level from 0 to 7");
        }

        String eventId = isBlank(log.getExternalEventId()) ? UUID.randomUUID().toString() : log.getExternalEventId();
        String timestamp = log.getEventTimestamp() == null
                ? OffsetDateTime.now(java.time.ZoneOffset.UTC).toString()
                : log.getEventTimestamp().toInstant().toString();
        String source = isBlank(log.getSourceIp()) ? log.getSourceService() : log.getSourceIp();
        return new NetworkEvent(device, eventName, severity, eventId, timestamp, source, log.getMessage());
    }

    private String normalizeSeverity(String value) {
        if (isBlank(value)) return null;
        String normalized = value.trim().toUpperCase(java.util.Locale.ROOT);
        if (normalized.matches("[0-7]")) {
            int level = Integer.parseInt(normalized);
            return level <= 3 ? "CRITICAL" : level <= 5 ? "WARNING" : "INFO";
        }
        return switch (normalized) {
            case "INFO", "DEBUG", "TRACE" -> "INFO";
            case "WARNING", "WARN" -> "WARNING";
            case "CRITICAL", "ERROR", "FATAL", "SEVERE" -> "CRITICAL";
            default -> null;
        };
    }

    private String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? null : value.asString(null);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public List<Log> getAllLogs() {
        return logRepository.findAll();
    }

    public Log getLogById(Long id) {
        return logRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Log not found with ID: " + id));
    }
}
