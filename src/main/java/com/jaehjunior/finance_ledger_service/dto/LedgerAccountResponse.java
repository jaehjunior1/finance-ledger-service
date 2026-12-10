
package com.jaehjunior.finance_ledger_service.dto;

import java.time.OffsetDateTime;

import com.jaehjunior.finance_ledger_service.entity.AccountType;

public class LedgerAccountResponse {

    private Long id;
    private String accountCode;
    private String accountName;
    private AccountType accountType;
    private OffsetDateTime createdAt;

    public LedgerAccountResponse(
            Long id,
            String accountCode,
            String accountName,
            AccountType accountType,
            OffsetDateTime createdAt) {

        this.id = id;
        this.accountCode = accountCode;
        this.accountName = accountName;
        this.accountType = accountType;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getAccountCode() {
        return accountCode;
    }

    public String getAccountName() {
        return accountName;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
