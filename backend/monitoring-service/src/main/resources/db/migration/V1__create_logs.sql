CREATE TABLE IF NOT EXISTS public.logs (
    id BIGSERIAL PRIMARY KEY,
    source_service VARCHAR(100) NOT NULL,
    level VARCHAR(20) NOT NULL,
    message TEXT NOT NULL,
    environment VARCHAR(50),
    source_ip VARCHAR(45),
    trace_id VARCHAR(100),
    event_timestamp TIMESTAMPTZ,
    received_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    device_id BIGINT,
    raw_payload JSONB,
    external_event_id VARCHAR(255)
);
