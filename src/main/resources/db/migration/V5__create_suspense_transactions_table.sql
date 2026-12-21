CREATE TABLE suspense_transactions (
    id BIGSERIAL PRIMARY KEY,

    transaction_reference VARCHAR(80) NOT NULL UNIQUE,

    amount NUMERIC(19, 2) NOT NULL,

    transaction_date DATE NOT NULL,

    payment_method VARCHAR(30) NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    original_journal_entry_id BIGINT NOT NULL,

    resolution_journal_entry_id BIGINT,

    invoice_id BIGINT,

    payment_id BIGINT UNIQUE,

    resolved_at TIMESTAMP WITH TIME ZONE,

    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_suspense_original_journal
        FOREIGN KEY (original_journal_entry_id)
        REFERENCES journal_entries(id),

    CONSTRAINT fk_suspense_resolution_journal
        FOREIGN KEY (resolution_journal_entry_id)
        REFERENCES journal_entries(id),

    CONSTRAINT fk_suspense_invoice
        FOREIGN KEY (invoice_id)
        REFERENCES invoices(id),

    CONSTRAINT fk_suspense_payment
        FOREIGN KEY (payment_id)
        REFERENCES payments(id),

    CONSTRAINT chk_suspense_amount_positive
        CHECK (amount > 0)
);