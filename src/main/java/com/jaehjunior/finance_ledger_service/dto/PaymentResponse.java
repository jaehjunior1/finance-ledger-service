package com.jaehjunior.finance_ledger_service.dto;

import com.jaehjunior.finance_ledger_service.entity.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public class PaymentResponse {

    private final Long id;
    private final String paymentReference;
    private final Long invoiceId;
    private final String invoiceNumber;
    private final String customerName;
    private final BigDecimal amount;
    private final LocalDate paymentDate;
    private final PaymentMethod paymentMethod;
    private final OffsetDateTime createdAt;

    public PaymentResponse(
            Long id,
            String paymentReference,
            Long invoiceId,
            String invoiceNumber,
            String customerName,
            BigDecimal amount,
            LocalDate paymentDate,
            PaymentMethod paymentMethod,
            OffsetDateTime createdAt) {

        this.id = id;
        this.paymentReference = paymentReference;
        this.invoiceId = invoiceId;
        this.invoiceNumber = invoiceNumber;
        this.customerName = customerName;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public Long getInvoiceId() {
        return invoiceId;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}