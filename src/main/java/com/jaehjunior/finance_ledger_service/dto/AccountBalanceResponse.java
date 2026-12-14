
package com.jaehjunior.finance_ledger_service.dto;

import com.jaehjunior.finance_ledger_service.entity.AccountType;

import java.math.BigDecimal;

public class AccountBalanceResponse {

    private Long accountId;
    private String accountCode;
    private String accountName;
    private AccountType accountType;
    private BigDecimal totalDebits;
    private BigDecimal totalCredits;
    private BigDecimal balance;

    public AccountBalanceResponse(
            Long accountId,
            String accountCode,
            String accountName,
            AccountType accountType,
            BigDecimal totalDebits,
            BigDecimal totalCredits,
            BigDecimal balance) {

        this.accountId = accountId;
        this.accountCode = accountCode;
        this.accountName = accountName;
        this.accountType = accountType;
        this.totalDebits = totalDebits;
        this.totalCredits = totalCredits;
        this.balance = balance;
    }

    public Long getAccountId() {
        return accountId;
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

    public BigDecimal getTotalDebits() {
        return totalDebits;
    }

    public BigDecimal getTotalCredits() {
        return totalCredits;
    }

    public BigDecimal getBalance() {
        return balance;
    }
}
