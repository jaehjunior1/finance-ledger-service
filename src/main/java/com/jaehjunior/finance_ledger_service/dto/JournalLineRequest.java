package com.jaehjunior.finance_ledger_service.dto;

import java.math.BigDecimal;

public class JournalLineRequest {

    private Long accountId;

    private BigDecimal debit;

    private BigDecimal credit;

    public JournalLineRequest() {
    }

    public JournalLineRequest(Long accountId, BigDecimal debit, BigDecimal credit) {
        this.accountId = accountId;
        this.debit = debit;
        this.credit = credit;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public BigDecimal getDebit() {
        return debit;
    }

    public void setDebit(BigDecimal debit) {
        this.debit = debit;
    }

    public BigDecimal getCredit() {
        return credit;
    }

    public void setCredit(BigDecimal credit) {
        this.credit = credit;
    }
}