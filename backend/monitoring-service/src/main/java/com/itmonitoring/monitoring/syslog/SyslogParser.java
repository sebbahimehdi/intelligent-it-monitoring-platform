package com.itmonitoring.monitoring.syslog;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class SyslogParser {

    private static final Pattern RFC5424 = Pattern.compile(
            "^<(\\d{1,3})>\\d+\\s+(\\S+)\\s+(\\S+)\\s+(\\S+)\\s+(\\S+)\\s+(\\S+)\\s+(.*)$");
    private static final Pattern RFC3164 = Pattern.compile(
            "^<(\\d{1,3})>([A-Z][a-z]{2}\\s+\\d{1,2}\\s+\\d{2}:\\d{2}:\\d{2})\\s+(\\S+)(?:\\s+(.*))?$");
    private static final DateTimeFormatter RFC3164_TIMESTAMP = new DateTimeFormatterBuilder()
            .parseCaseInsensitive()
            .appendPattern("MMM d HH:mm:ss yyyy")
            .toFormatter(Locale.US);

    public Optional<ParsedSyslogMessage> parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }

        String message = raw.strip();
        if (message.startsWith("\uFEFF")) {
            message = message.substring(1);
        }

        Matcher rfc5424 = RFC5424.matcher(message);
        if (rfc5424.matches()) {
            return parseRfc5424(rfc5424);
        }

        Matcher rfc3164 = RFC3164.matcher(message);
        if (rfc3164.matches()) {
            return parseRfc3164(rfc3164);
        }
        return Optional.empty();
    }

    private Optional<ParsedSyslogMessage> parseRfc5424(Matcher matcher) {
        try {
            SyslogSeverity severity = SyslogSeverity.fromPriority(Integer.parseInt(matcher.group(1)));
            Instant timestamp = parseRfc5424Timestamp(matcher.group(2));
            String hostname = nilValueToNull(matcher.group(3));
            String message = extractRfc5424Message(matcher.group(7));
            return Optional.of(new ParsedSyslogMessage(hostname, severity, timestamp, stripBom(message)));
        } catch (IllegalArgumentException | DateTimeParseException exception) {
            return Optional.empty();
        }
    }

    private Optional<ParsedSyslogMessage> parseRfc3164(Matcher matcher) {
        try {
            SyslogSeverity severity = SyslogSeverity.fromPriority(Integer.parseInt(matcher.group(1)));
            String normalizedTimestamp = matcher.group(2).trim().replaceAll("\\s+", " ");
            int year = LocalDateTime.now(ZoneOffset.UTC).getYear();
            Instant timestamp = LocalDateTime.parse(normalizedTimestamp + " " + year, RFC3164_TIMESTAMP)
                    .toInstant(ZoneOffset.UTC);
            return Optional.of(new ParsedSyslogMessage(
                    nilValueToNull(matcher.group(3)),
                    severity,
                    timestamp,
                    stripBom(matcher.group(4) == null ? "" : matcher.group(4))));
        } catch (IllegalArgumentException | DateTimeParseException exception) {
            return Optional.empty();
        }
    }

    private Instant parseRfc5424Timestamp(String value) {
        if ("-".equals(value)) {
            return Instant.now();
        }
        try {
            return Instant.parse(value);
        } catch (DateTimeParseException ignored) {
            return OffsetDateTime.parse(value, DateTimeFormatter.ISO_OFFSET_DATE_TIME).toInstant();
        }
    }

    private String extractRfc5424Message(String remaining) {
        if (remaining.equals("-")) {
            return "";
        }
        if (remaining.startsWith("-")) {
            return remaining.length() == 1 ? "" : remaining.substring(1).stripLeading();
        }
        if (!remaining.startsWith("[")) {
            return remaining;
        }

        int depth = 0;
        boolean inQuotes = false;
        boolean escaped = false;
        for (int i = 0; i < remaining.length(); i++) {
            char current = remaining.charAt(i);
            if (escaped) {
                escaped = false;
                continue;
            }
            if (current == '\\') {
                escaped = true;
                continue;
            }
            if (current == '"') {
                inQuotes = !inQuotes;
            } else if (!inQuotes && current == '[') {
                depth++;
            } else if (!inQuotes && current == ']') {
                depth--;
                if (depth == 0 && (i + 1 == remaining.length() || remaining.charAt(i + 1) != '[')) {
                    return i + 1 == remaining.length() ? "" : remaining.substring(i + 1).stripLeading();
                }
            }
        }
        throw new IllegalArgumentException("Unterminated RFC5424 structured data");
    }

    private String nilValueToNull(String value) {
        return "-".equals(value) ? null : value;
    }

    private String stripBom(String value) {
        return value != null && value.startsWith("\uFEFF") ? value.substring(1) : value;
    }
}
