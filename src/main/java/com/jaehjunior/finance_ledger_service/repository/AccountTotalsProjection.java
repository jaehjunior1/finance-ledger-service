package com.jaehjunior.finance_ledger_service.repository;

import java.math.BigDecimal;

public interface AccountTotalsProjection {

    Long getAccountId();

    BigDecimal getTotalDebits();

    BigDecimal getTotalCredits();
}