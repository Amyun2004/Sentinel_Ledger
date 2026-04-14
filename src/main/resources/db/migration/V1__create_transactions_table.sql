CREATE TABLE transactions (
    id               UUID          PRIMARY KEY,
    idempotency_key  VARCHAR(100)  NOT NULL UNIQUE,
    source_account   VARCHAR(50)   NOT NULL,
    dest_account     VARCHAR(50)   NOT NULL,
    amount           NUMERIC(19,4) NOT NULL CHECK (amount > 0),
    currency         CHAR(3)       NOT NULL,
    status           VARCHAR(20)   NOT NULL,
    created_at       TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    version          BIGINT        NOT NULL DEFAULT 0
);

CREATE INDEX idx_transactions_created_at ON transactions (created_at DESC);
CREATE INDEX idx_transactions_source_account ON transactions (source_account);