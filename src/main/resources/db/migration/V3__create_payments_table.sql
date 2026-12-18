CREATE TABLE payments (
    id BIGSERIAL PRIMARY KEY,

    payment_reference VARCHAR(80) NOT NULL UNIQUE,

    invoice_id BIGINT NOT NULL,

    amount NUMERIC(19, 2) NOT NULL,

    payment_date DATE NOT NULL,

    payment_method VARCHAR(30) NOT NULL,

    created_at TIMESTAMP WITH TIME ZONE
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_payment_invoice
        FOREIGN KEY (invoice_id)
        REFERENCES invoices(id),

    CONSTRAINT chk_payment_amount
        CHECK (amount > 0),

    CONSTRAINT chk_payment_method
        CHECK (
            payment_method IN (
                'CASH',
                'BANK_TRANSFER',
                'CARD',
                'ONLINE',
                'OTHER'
            )
        )
);

CREATE INDEX idx_payments_invoice_id
    ON payments(invoice_id);