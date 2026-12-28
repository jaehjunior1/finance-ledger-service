package com.jaehjunior.finance_ledger_service.dto;

import java.time.LocalDate;

public class DailyBalanceGenerationResponse {

    private LocalDate balanceDate;
    private int createdCount;
    private int skippedCount;

    public DailyBalanceGenerationResponse(
            LocalDate balanceDate,
            int createdCount,
            int skippedCount) {

        this.balanceDate = balanceDate;
        this.createdCount = createdCount;
        this.skippedCount = skippedCount;
    }

    public LocalDate getBalanceDate() {
        return balanceDate;
    }

    public int getCreatedCount() {
        return createdCount;
    }

    public int getSkippedCount() {
        return skippedCount;
    }
}