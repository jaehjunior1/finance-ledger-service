package com.jaehjunior.finance_ledger_service.entity;

public enum ReconciliationStatus {
    MATCHED,
    UNMATCHED,
    AMOUNT_MISMATCH,
    DUPLICATE,
    MISSING_IN_STATEMENT
}