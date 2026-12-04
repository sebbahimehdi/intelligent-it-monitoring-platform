package com.itmonitoring.monitoring.syslog;

import java.time.Instant;

public record ParsedSyslogMessage(String hostname, SyslogSeverity severity, Instant timestamp, String message) {
}
