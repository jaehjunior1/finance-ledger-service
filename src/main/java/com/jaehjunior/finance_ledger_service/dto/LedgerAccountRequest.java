
package com.jaehjunior.finance_ledger_service.dto;

import com.jaehjunior.finance_ledger_service.entity.AccountType;

public class LedgerAccountRequest {

    private String accountCode;
    private String accountName;
    private AccountType accountType;

    public LedgerAccountRequest() {
    }

    public LedgerAccountRequest(
            String accountCode,
            String accountName,
            AccountType accountType) {

        this.accountCode = accountCode;
        this.accountName = accountName;
        this.accountType = accountType;
    }

    public String getAccountCode() {
        return accountCode;
    }

    public void setAccountCode(String accountCode) {
        this.accountCode = accountCode;
    }

    public String getAccountName() {
        return accountName;
    }

    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public void setAccountType(AccountType accountType) {
        this.accountType = accountType;
    }
}
