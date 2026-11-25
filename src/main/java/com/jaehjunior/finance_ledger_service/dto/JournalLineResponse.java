
package com.jaehjunior.finance_ledger_service.dto;

import java.math.BigDecimal;

public class JournalLineResponse {

    private Long accountId;
    private BigDecimal debit;
    private BigDecimal credit;

    public JournalLineResponse(Long accountId, BigDecimal debit, BigDecimal credit) {
        this.accountId = accountId;
        this.debit = debit;
        this.credit = credit;
    }

    public Long getAccountId() {
        return accountId;
    }

    public BigDecimal getDebit() {
        return debit;
    }

    public BigDecimal getCredit() {
        return credit;
    }
}
