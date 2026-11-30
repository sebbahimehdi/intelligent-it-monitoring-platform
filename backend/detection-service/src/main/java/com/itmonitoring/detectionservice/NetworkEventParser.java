package com.itmonitoring.detectionservice;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

@Component
public class NetworkEventParser {

    private static final Logger log = LoggerFactory.getLogger(NetworkEventParser.class);

    private final JsonMapper mapper = JsonMapper.builder().build();

    public Optional<NetworkEvent> parse(String raw) {
        try {
            NetworkEvent ev = mapper.readValue(raw, NetworkEvent.class);
            if (ev == null || !ev.isValid()) {
                log.warn("Skipped event that does not match the contract: {}", raw);
                return Optional.empty();
            }
            return Optional.of(ev);
        } catch (RuntimeException e) {
            log.warn("Skipped message that is not valid JSON: {}", raw);
            return Optional.empty();
        }
    }
}