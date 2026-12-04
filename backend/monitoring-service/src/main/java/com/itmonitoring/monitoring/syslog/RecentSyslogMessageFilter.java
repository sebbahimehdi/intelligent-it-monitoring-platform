package com.itmonitoring.monitoring.syslog;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class RecentSyslogMessageFilter {

    private static final Duration DEDUPLICATION_WINDOW = Duration.ofSeconds(60);
    private static final int MAX_ENTRIES = 10_000;

    private final Map<String, Instant> recentlySeen = new LinkedHashMap<>();

    public synchronized boolean isDuplicate(String sourceIp, String rawMessage) {
        purgeExpired(Instant.now());
        return recentlySeen.containsKey(fingerprint(sourceIp, rawMessage));
    }

    public synchronized void remember(String sourceIp, String rawMessage) {
        Instant now = Instant.now();
        purgeExpired(now);
        recentlySeen.put(fingerprint(sourceIp, rawMessage), now);
        if (recentlySeen.size() > MAX_ENTRIES) {
            Iterator<String> keys = recentlySeen.keySet().iterator();
            keys.next();
            keys.remove();
        }
    }

    public String eventId(String sourceIp, String rawMessage) {
        return fingerprint(sourceIp, rawMessage);
    }

    private String fingerprint(String sourceIp, String rawMessage) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(sourceIp.getBytes(StandardCharsets.UTF_8));
            digest.update((byte) 0);
            return HexFormat.of().formatHex(digest.digest(rawMessage.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    private void purgeExpired(Instant now) {
        recentlySeen.entrySet().removeIf(entry -> entry.getValue().isBefore(now.minus(DEDUPLICATION_WINDOW)));
    }
}
