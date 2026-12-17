
package com.jaehjunior.finance_ledger_service.dto;

import com.jaehjunior.finance_ledger_service.entity.InvoiceStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public class InvoiceResponse {

    private Long id;
    private String invoiceNumber;
    private String customerName;
    private String customerReference;
    private String description;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private BigDecimal totalAmount;
    private BigDecimal amountPaid;
    private BigDecimal outstandingAmount;
    private InvoiceStatus status;
    private OffsetDateTime createdAt;

    public InvoiceResponse(
            Long id,
            String invoiceNumber,
            String customerName,
            String customerReference,
            String description,
            LocalDate issueDate,
            LocalDate dueDate,
            BigDecimal totalAmount,
            BigDecimal amountPaid,
            BigDecimal outstandingAmount,
            InvoiceStatus status,
            OffsetDateTime createdAt) {

        this.id = id;
        this.invoiceNumber = invoiceNumber;
        this.customerName = customerName;
        this.customerReference = customerReference;
        this.description = description;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.totalAmount = totalAmount;
        this.amountPaid = amountPaid;
        this.outstandingAmount = outstandingAmount;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerReference() {
        return customerReference;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public BigDecimal getOutstandingAmount() {
        return outstandingAmount;
    }

    public InvoiceStatus getStatus() {
        return status;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
