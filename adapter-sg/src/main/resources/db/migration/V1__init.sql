CREATE TABLE processed_event (
    event_id     CHAR(36)     NOT NULL PRIMARY KEY,
    topic        VARCHAR(100) NOT NULL,
    processed_at TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3)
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

-- Audit trail: what we sent to the authority, and what happened, per attempt.
CREATE TABLE submission_log (
    id                  CHAR(36)     NOT NULL PRIMARY KEY,
    submission_id       CHAR(36)     NOT NULL,
    invoice_id          CHAR(36)     NOT NULL,
    attempt             INT          NOT NULL,
    outcome             VARCHAR(30)  NOT NULL,
    http_status         INT          NULL,
    authority_reference VARCHAR(100) NULL,
    error_message       VARCHAR(500) NULL,
    request_body        LONGTEXT     NOT NULL,
    created_at          TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    UNIQUE KEY uk_log_submission_attempt (submission_id, attempt),
    KEY idx_log_invoice (invoice_id)
);