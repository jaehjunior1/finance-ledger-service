package com.jaehjunior.finance_ledger_service.dto;

import com.jaehjunior.finance_ledger_service.entity.ReconciliationStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ReconciliationItemResponse {

    private final Long id;
    private final String statementReference;
    private final BigDecimal statementAmount;
    private final LocalDate transactionDate;
    private final ReconciliationStatus status;
    private final Long internalPaymentId;
    private final String internalPaymentReference;
    private final BigDecimal internalPaymentAmount;
    private final String message;

    public ReconciliationItemResponse(
            Long id,
            String statementReference,
            BigDecimal statementAmount,
            LocalDate transactionDate,
            ReconciliationStatus status,
            Long internalPaymentId,
            String internalPaymentReference,
            BigDecimal internalPaymentAmount,
            String message) {

        this.id = id;
        this.statementReference = statementReference;
        this.statementAmount = statementAmount;
        this.transactionDate = transactionDate;
        this.status = status;
        this.internalPaymentId = internalPaymentId;
        this.internalPaymentReference = internalPaymentReference;
        this.internalPaymentAmount = internalPaymentAmount;
        this.message = message;
    }

    public Long getId() {
        return id;
    }

    public String getStatementReference() {
        return statementReference;
    }

    public BigDecimal getStatementAmount() {
        return statementAmount;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public ReconciliationStatus getStatus() {
        return status;
    }

    public Long getInternalPaymentId() {
        return internalPaymentId;
    }

    public String getInternalPaymentReference() {
        return internalPaymentReference;
    }

    public BigDecimal getInternalPaymentAmount() {
        return internalPaymentAmount;
    }

    public String getMessage() {
        return message;
    }
}