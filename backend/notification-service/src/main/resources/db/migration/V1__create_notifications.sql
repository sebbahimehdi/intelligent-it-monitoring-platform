CREATE SCHEMA IF NOT EXISTS notifications;

CREATE TABLE notifications.notifications (
    id BIGSERIAL PRIMARY KEY,
    event_id UUID NOT NULL UNIQUE,
    incident_id BIGINT NOT NULL UNIQUE,
    device VARCHAR(100) NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    message TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    read_at TIMESTAMPTZ,
    CONSTRAINT notifications_severity_check CHECK (severity IN ('INFO', 'WARNING', 'CRITICAL')),
    CONSTRAINT notifications_read_timestamp_check CHECK (
        (is_read = TRUE AND read_at IS NOT NULL)
        OR (is_read = FALSE AND read_at IS NULL)
    )
);

CREATE INDEX notifications_created_at_idx ON notifications.notifications (created_at DESC);
CREATE INDEX notifications_unread_created_at_idx ON notifications.notifications (created_at DESC)
    WHERE is_read = FALSE;
