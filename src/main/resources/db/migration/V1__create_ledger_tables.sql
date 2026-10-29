
-- 1. Create Ledger Accounts Table
CREATE TABLE ledger_accounts (
    id BIGSERIAL PRIMARY KEY,
    account_code VARCHAR(20) NOT NULL UNIQUE,
    account_name VARCHAR(100) NOT NULL,
    account_type VARCHAR(20) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_account_type
        CHECK (account_type IN (
            'ASSET',
            'LIABILITY',
            'EQUITY',
            'REVENUE',
            'EXPENSE'
        ))
);

-- 2. Create Journal Entries Table
CREATE TABLE journal_entries (
    id BIGSERIAL PRIMARY KEY,
    reference VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255),
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    transaction_date DATE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_journal_status
        CHECK (status IN ('DRAFT', 'POSTED'))
);

-- 3. Create Journal Lines Table
CREATE TABLE journal_lines (
    id BIGSERIAL PRIMARY KEY,
    journal_entry_id BIGINT NOT NULL,
    ledger_account_id BIGINT NOT NULL,
    debit NUMERIC(19, 2) NOT NULL DEFAULT 0,
    credit NUMERIC(19, 2) NOT NULL DEFAULT 0,

    CONSTRAINT fk_journal_entry
        FOREIGN KEY (journal_entry_id)
        REFERENCES journal_entries(id),

    CONSTRAINT fk_ledger_account
        FOREIGN KEY (ledger_account_id)
        REFERENCES ledger_accounts(id),

    CONSTRAINT chk_non_negative_amounts
        CHECK (debit >= 0 AND credit >= 0),

    CONSTRAINT chk_debit_or_credit
        CHECK (
            (debit > 0 AND credit = 0)
            OR
            (credit > 0 AND debit = 0)
        )
);

CREATE INDEX idx_journal_lines_entry
    ON journal_lines(journal_entry_id);

CREATE INDEX idx_journal_lines_account
    ON journal_lines(ledger_account_id);

CREATE INDEX idx_journal_entries_date
    ON journal_entries(transaction_date);
