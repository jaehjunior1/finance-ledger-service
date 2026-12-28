package com.jaehjunior.finance_ledger_service.dto;

import com.jaehjunior.finance_ledger_service.entity.AccountType;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DailyAccountBalanceResponse {

    private Long accountId;
    private String accountCode;
    private String accountName;
    private AccountType accountType;
    private LocalDate balanceDate;
    private BigDecimal totalDebits;
    private BigDecimal totalCredits;
    private BigDecimal debitBalance;
    private BigDecimal creditBalance;

    public DailyAccountBalanceResponse(
            Long accountId,
            String accountCode,
            String accountName,
            AccountType accountType,
            LocalDate balanceDate,
            BigDecimal totalDebits,
            BigDecimal totalCredits,
            BigDecimal debitBalance,
            BigDecimal creditBalance) {

        this.accountId = accountId;
        this.accountCode = accountCode;
        this.accountName = accountName;
        this.accountType = accountType;
        this.balanceDate = balanceDate;
        this.totalDebits = totalDebits;
        this.totalCredits = totalCredits;
        this.debitBalance = debitBalance;
        this.creditBalance = creditBalance;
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

    public LocalDate getBalanceDate() {
        return balanceDate;
    }

    public BigDecimal getTotalDebits() {
        return totalDebits;
    }

    public BigDecimal getTotalCredits() {
        return totalCredits;
    }

    public BigDecimal getDebitBalance() {
        return debitBalance;
    }

    public BigDecimal getCreditBalance() {
        return creditBalance;
    }
}