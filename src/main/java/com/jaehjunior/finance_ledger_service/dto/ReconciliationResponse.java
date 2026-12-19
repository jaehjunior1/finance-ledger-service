package com.jaehjunior.finance_ledger_service.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public class ReconciliationResponse {

    private final Long id;
    private final String fileName;
    private final LocalDate dateFrom;
    private final LocalDate dateTo;
    private final int importedTransactionCount;
    private final int matchedCount;
    private final int unmatchedCount;
    private final int amountMismatchCount;
    private final int duplicateCount;
    private final int missingInStatementCount;
    private final OffsetDateTime uploadedAt;

    public ReconciliationResponse(
            Long id,
            String fileName,
            LocalDate dateFrom,
            LocalDate dateTo,
            int importedTransactionCount,
            int matchedCount,
            int unmatchedCount,
            int amountMismatchCount,
            int duplicateCount,
            int missingInStatementCount,
            OffsetDateTime uploadedAt) {

        this.id = id;
        this.fileName = fileName;
        this.dateFrom = dateFrom;
        this.dateTo = dateTo;
        this.importedTransactionCount = importedTransactionCount;
        this.matchedCount = matchedCount;
        this.unmatchedCount = unmatchedCount;
        this.amountMismatchCount = amountMismatchCount;
        this.duplicateCount = duplicateCount;
        this.missingInStatementCount = missingInStatementCount;
        this.uploadedAt = uploadedAt;
    }

    public Long getId() {
        return id;
    }

    public String getFileName() {
        return fileName;
    }

    public LocalDate getDateFrom() {
        return dateFrom;
    }

    public LocalDate getDateTo() {
        return dateTo;
    }

    public int getImportedTransactionCount() {
        return importedTransactionCount;
    }

    public int getMatchedCount() {
        return matchedCount;
    }

    public int getUnmatchedCount() {
        return unmatchedCount;
    }

    public int getAmountMismatchCount() {
        return amountMismatchCount;
    }

    public int getDuplicateCount() {
        return duplicateCount;
    }

    public int getMissingInStatementCount() {
        return missingInStatementCount;
    }

    public OffsetDateTime getUploadedAt() {
        return uploadedAt;
    }
}