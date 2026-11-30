CREATE TABLE incidents (
                           id         BIGSERIAL PRIMARY KEY,
                           device     VARCHAR(100) NOT NULL,
                           event      VARCHAR(100) NOT NULL,
                           severity   VARCHAR(20)  NOT NULL,
                           reason     VARCHAR(255) NOT NULL,
                           opened_at  TIMESTAMPTZ  NOT NULL
);