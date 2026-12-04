package com.itmonitoring.monitoring.syslog;

public enum SyslogSeverity {
    EMERGENCY(0, "CRITICAL"),
    ALERT(1, "CRITICAL"),
    CRITICAL(2, "CRITICAL"),
    ERROR(3, "CRITICAL"),
    WARNING(4, "WARNING"),
    NOTICE(5, "WARNING"),
    INFORMATIONAL(6, "INFO"),
    DEBUG(7, "INFO");

    private final int code;
    private final String detectionSeverity;

    SyslogSeverity(int code, String detectionSeverity) {
        this.code = code;
        this.detectionSeverity = detectionSeverity;
    }

    public int code() {
        return code;
    }

    public String detectionSeverity() {
        return detectionSeverity;
    }

    public static SyslogSeverity fromPriority(int priority) {
        if (priority < 0 || priority > 191) {
            throw new IllegalArgumentException("Syslog priority must be between 0 and 191");
        }
        int severityCode = priority % 8;
        for (SyslogSeverity severity : values()) {
            if (severity.code == severityCode) {
                return severity;
            }
        }
        throw new IllegalStateException("Unsupported Syslog severity code: " + severityCode);
    }
}
