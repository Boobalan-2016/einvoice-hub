CREATE TABLE submission (
    id                  CHAR(36)     NOT NULL PRIMARY KEY,
    invoice_id          CHAR(36)     NOT NULL,
    country             CHAR(2)      NOT NULL,
    invoice_number      VARCHAR(64)  NOT NULL,
    status              VARCHAR(30)  NOT NULL,
    attempts            INT          NOT NULL DEFAULT 0,
    authority_reference VARCHAR(100) NULL,
    failure_reason      VARCHAR(500) NULL,
    payload             JSON         NOT NULL,
    version             BIGINT       NOT NULL DEFAULT 0,
    created_at          TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at          TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    UNIQUE KEY uk_submission_invoice (invoice_id),
    KEY idx_submission_status (status)
);

-- One row per Kafka event already handled. The primary key is what makes the consumer idempotent.
CREATE TABLE processed_event (
    event_id     CHAR(36)     NOT NULL PRIMARY KEY,
    topic        VARCHAR(100) NOT NULL,
    processed_at TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3)
);

-- Same outbox pattern as invoice-ingest, for the submission.requested events.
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