CREATE TABLE action_settings (
                                 action           VARCHAR(40) PRIMARY KEY,
                                 mode             VARCHAR(20) NOT NULL,
                                 cooldown_seconds INT NOT NULL DEFAULT 600
);

INSERT INTO action_settings (action, mode, cooldown_seconds) VALUES
                                                                 ('RESTART_INTERFACE', 'AUTO', 600),
                                                                 ('RESET_PORT', 'AUTO', 600),
                                                                 ('BLOCK_IP', 'APPROVAL', 0),
                                                                 ('ISOLATE_DEVICE', 'APPROVAL', 0);

CREATE TABLE action_log (
                            id          BIGSERIAL PRIMARY KEY,
                            incident_id BIGINT,
                            device      VARCHAR(100) NOT NULL,
                            event       VARCHAR(100) NOT NULL,
                            action      VARCHAR(40)  NOT NULL,
                            status      VARCHAR(30)  NOT NULL,
                            diagnosis   VARCHAR(500),
                            detail      VARCHAR(500),
                            created_at  TIMESTAMPTZ  NOT NULL,
                            updated_at  TIMESTAMPTZ  NOT NULL
);