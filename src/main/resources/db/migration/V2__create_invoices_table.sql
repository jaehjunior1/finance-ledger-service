
CREATE TABLE invoices (
    id BIGSERIAL PRIMARY KEY,

    invoice_number VARCHAR(80) NOT NULL UNIQUE,

    customer_name VARCHAR(150) NOT NULL,

    customer_reference VARCHAR(100),

    description VARCHAR(255),

    issue_date DATE NOT NULL,

    due_date DATE NOT NULL,

    total_amount NUMERIC(19, 2) NOT NULL,

    amount_paid NUMERIC(19, 2) NOT NULL DEFAULT 0,

    status VARCHAR(20) NOT NULL DEFAULT 'UNPAID',

    created_at TIMESTAMP WITH TIME ZONE NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_invoice_amounts
        CHECK (
            total_amount > 0
            AND amount_paid >= 0
            AND amount_paid <= total_amount
        ),

    CONSTRAINT chk_invoice_dates
        CHECK (due_date >= issue_date),

    CONSTRAINT chk_invoice_status
        CHECK (
            status IN (
                'UNPAID',
                'PARTIALLY_PAID',
                'PAID'
            )
        )
);
