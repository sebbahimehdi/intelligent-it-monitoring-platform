package com.itmonitoring.notificationservice.messaging;

import com.itmonitoring.notificationservice.dto.IncidentNotificationEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.util.Optional;

@Component
public class IncidentNotificationParser {

    private static final Logger log = LoggerFactory.getLogger(IncidentNotificationParser.class);
    private final JsonMapper mapper = JsonMapper.builder().build();

    public Optional<IncidentNotificationEvent> parse(String raw) {
        try {
            IncidentNotificationEvent event = mapper.readValue(raw, IncidentNotificationEvent.class);
            if (event == null || !event.isValid()) {
                log.warn("Discarded incident notification that does not match the event contract");
                return Optional.empty();
            }
            return Optional.of(event);
        } catch (RuntimeException exception) {
            log.warn("Discarded malformed incident notification JSON", exception);
            return Optional.empty();
        }
    }
}
