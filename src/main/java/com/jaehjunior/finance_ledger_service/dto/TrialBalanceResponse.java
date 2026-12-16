package com.jaehjunior.finance_ledger_service.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class TrialBalanceResponse {

    private LocalDate asOfDate;
    private List<TrialBalanceAccountResponse> accounts;
    private BigDecimal totalDebitBalances;
    private BigDecimal totalCreditBalances;
    private BigDecimal difference;
    private boolean balanced;

    public TrialBalanceResponse(
            LocalDate asOfDate,
            List<TrialBalanceAccountResponse> accounts,
            BigDecimal totalDebitBalances,
            BigDecimal totalCreditBalances,
            BigDecimal difference,
            boolean balanced) {

        this.asOfDate = asOfDate;
        this.accounts = accounts;
        this.totalDebitBalances = totalDebitBalances;
        this.totalCreditBalances = totalCreditBalances;
        this.difference = difference;
        this.balanced = balanced;
    }

    public LocalDate getAsOfDate() {
        return asOfDate;
    }

    public List<TrialBalanceAccountResponse> getAccounts() {
        return accounts;
    }

    public BigDecimal getTotalDebitBalances() {
        return totalDebitBalances;
    }

    public BigDecimal getTotalCreditBalances() {
        return totalCreditBalances;
    }

    public BigDecimal getDifference() {
        return difference;
    }

    public boolean isBalanced() {
        return balanced;
    }
}