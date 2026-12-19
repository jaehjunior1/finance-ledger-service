package com.jaehjunior.finance_ledger_service.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "reconciliation_items")
public class ReconciliationItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "batch_id", nullable = false)
    private ReconciliationBatch batch;

    @Column(name = "statement_reference", length = 80)
    private String statementReference;

    @Column(name = "statement_amount", precision = 19, scale = 2)
    private BigDecimal statementAmount;

    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private ReconciliationStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "internal_payment_id")
    private Payment internalPayment;

    @Column(name = "message", length = 500)
    private String message;

    public ReconciliationItem() {
    }

    public Long getId() {
        return id;
    }

    public ReconciliationBatch getBatch() {
        return batch;
    }

    public void setBatch(ReconciliationBatch batch) {
        this.batch = batch;
    }

    public String getStatementReference() {
        return statementReference;
    }

    public void setStatementReference(String statementReference) {
        this.statementReference = statementReference;
    }

    public BigDecimal getStatementAmount() {
        return statementAmount;
    }

    public void setStatementAmount(BigDecimal statementAmount) {
        this.statementAmount = statementAmount;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
    }

    public ReconciliationStatus getStatus() {
        return status;
    }

    public void setStatus(ReconciliationStatus status) {
        this.status = status;
    }

    public Payment getInternalPayment() {
        return internalPayment;
    }

    public void setInternalPayment(Payment internalPayment) {
        this.internalPayment = internalPayment;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}