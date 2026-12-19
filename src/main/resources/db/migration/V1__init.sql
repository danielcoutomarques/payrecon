CREATE TABLE payment_transaction (
    id UUID PRIMARY KEY,
    provider VARCHAR(40) NOT NULL,
    external_id VARCHAR(120) NOT NULL,
    amount NUMERIC(18,2) NOT NULL,
    currency CHAR(3) NOT NULL DEFAULT 'BRL',
    status VARCHAR(30) NOT NULL,
    occurred_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_payment_transaction_provider_external_id UNIQUE (provider, external_id)
);

CREATE INDEX idx_payment_transaction_occurred_at ON payment_transaction (occurred_at);

CREATE TABLE reconciliation_run (
    id UUID PRIMARY KEY,
    period_start TIMESTAMPTZ NOT NULL,
    period_end TIMESTAMPTZ NOT NULL,
    status VARCHAR(30) NOT NULL,
    matched_count INT NOT NULL DEFAULT 0,
    unmatched_count INT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
