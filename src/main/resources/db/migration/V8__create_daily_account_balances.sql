CREATE TABLE daily_account_balances (
    id BIGSERIAL PRIMARY KEY,

    ledger_account_id BIGINT NOT NULL,

    balance_date DATE NOT NULL,

    total_debits NUMERIC(19, 2) NOT NULL DEFAULT 0,

    total_credits NUMERIC(19, 2) NOT NULL DEFAULT 0,

    debit_balance NUMERIC(19, 2) NOT NULL DEFAULT 0,

    credit_balance NUMERIC(19, 2) NOT NULL DEFAULT 0,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_daily_balance_ledger_account
        FOREIGN KEY (ledger_account_id)
        REFERENCES ledger_accounts(id),

    CONSTRAINT uk_daily_balance_account_date
        UNIQUE (ledger_account_id, balance_date)
);

CREATE INDEX idx_daily_account_balances_date
    ON daily_account_balances(balance_date);