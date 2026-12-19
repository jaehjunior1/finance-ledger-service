CREATE TABLE reconciliation_batches (
    id BIGSERIAL PRIMARY KEY,
    file_name VARCHAR(255) NOT NULL,
    date_from DATE NOT NULL,
    date_to DATE NOT NULL,
    imported_transaction_count INTEGER NOT NULL DEFAULT 0,
    matched_count INTEGER NOT NULL DEFAULT 0,
    unmatched_count INTEGER NOT NULL DEFAULT 0,
    amount_mismatch_count INTEGER NOT NULL DEFAULT 0,
    duplicate_count INTEGER NOT NULL DEFAULT 0,
    missing_in_statement_count INTEGER NOT NULL DEFAULT 0,
    uploaded_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE reconciliation_items (
    id BIGSERIAL PRIMARY KEY,
    batch_id BIGINT NOT NULL,
    statement_reference VARCHAR(80),
    statement_amount NUMERIC(19, 2),
    transaction_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    internal_payment_id BIGINT,
    message VARCHAR(500),

    CONSTRAINT fk_reconciliation_item_batch
        FOREIGN KEY (batch_id)
        REFERENCES reconciliation_batches(id),

    CONSTRAINT fk_reconciliation_item_payment
        FOREIGN KEY (internal_payment_id)
        REFERENCES payments(id),

    CONSTRAINT chk_reconciliation_status
        CHECK (
            status IN (
                'MATCHED',
                'UNMATCHED',
                'AMOUNT_MISMATCH',
                'DUPLICATE',
                'MISSING_IN_STATEMENT'
            )
        )
);

CREATE INDEX idx_reconciliation_items_batch_id
    ON reconciliation_items(batch_id);

CREATE INDEX idx_reconciliation_items_status
    ON reconciliation_items(status);

CREATE INDEX idx_reconciliation_items_statement_reference
    ON reconciliation_items(statement_reference);