package com.itmonitoring.monitoring.service;

public class NetworkEventPublishFailedException extends RuntimeException {

    private final Long savedLogId;

    public NetworkEventPublishFailedException(Long savedLogId, Throwable cause) {
        super("Log " + savedLogId + " was saved, but its Kafka event was not published", cause);
        this.savedLogId = savedLogId;
    }

    public Long getSavedLogId() {
        return savedLogId;
    }
}
