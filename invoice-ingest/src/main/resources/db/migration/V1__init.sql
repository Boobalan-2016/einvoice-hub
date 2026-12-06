CREATE TABLE invoice (
    id              CHAR(36)       NOT NULL PRIMARY KEY,
    idempotency_key VARCHAR(100)   NOT NULL,
    country         CHAR(2)        NOT NULL,
    invoice_number  VARCHAR(64)    NOT NULL,
    seller_id       VARCHAR(64)    NOT NULL,
    buyer_id        VARCHAR(64)    NOT NULL,
    currency        CHAR(3)        NOT NULL,
    total_amount    DECIMAL(18, 2) NOT NULL,
    payload         JSON           NOT NULL,
    created_at      TIMESTAMP(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    UNIQUE KEY uk_invoice_idempotency (idempotency_key),
    UNIQUE KEY uk_invoice_seller_number (seller_id, invoice_number)
);

CREATE TABLE outbox_event (
    id           CHAR(36)     NOT NULL PRIMARY KEY,
    aggregate_id CHAR(36)     NOT NULL,
    topic        VARCHAR(100) NOT NULL,
    event_key    VARCHAR(100) NOT NULL,
    payload      JSON         NOT NULL,
    created_at   TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    published_at TIMESTAMP(3) NULL,
    KEY idx_outbox_unpublished (published_at, created_at)
);