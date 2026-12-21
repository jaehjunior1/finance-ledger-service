package com.jaehjunior.finance_ledger_service.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(
    name = "suspense_transactions",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_suspense_transaction_reference",
            columnNames = "transaction_reference"
        )
    }
)
public class SuspenseTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "transaction_reference", nullable = false, length = 80)
    private String transactionReference;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 30)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SuspenseTransactionStatus status =
            SuspenseTransactionStatus.PENDING;

    @Column(name = "original_journal_entry_id", nullable = false)
    private Long originalJournalEntryId;

    @Column(name = "resolution_journal_entry_id")
    private Long resolutionJournalEntryId;

    @Column(name = "invoice_id")
    private Long invoiceId;

    @Column(name = "payment_id")
    private Long paymentId;

    @Column(name = "resolved_at")
    private OffsetDateTime resolvedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    public Long getId() {
        return id;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public void setTransactionReference(String transactionReference) {
        this.transactionReference = transactionReference;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public SuspenseTransactionStatus getStatus() {
        return status;
    }

    public void setStatus(SuspenseTransactionStatus status) {
        this.status = status;
    }

    public Long getOriginalJournalEntryId() {
        return originalJournalEntryId;
    }

    public void setOriginalJournalEntryId(Long originalJournalEntryId) {
        this.originalJournalEntryId = originalJournalEntryId;
    }

    public Long getResolutionJournalEntryId() {
        return resolutionJournalEntryId;
    }

    public void setResolutionJournalEntryId(Long resolutionJournalEntryId) {
        this.resolutionJournalEntryId = resolutionJournalEntryId;
    }

    public Long getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(Long invoiceId) {
        this.invoiceId = invoiceId;
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(Long paymentId) {
        this.paymentId = paymentId;
    }

    public OffsetDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(OffsetDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}