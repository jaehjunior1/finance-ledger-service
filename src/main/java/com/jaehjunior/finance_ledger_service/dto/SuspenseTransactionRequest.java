package com.jaehjunior.finance_ledger_service.dto;

import com.jaehjunior.finance_ledger_service.entity.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SuspenseTransactionRequest {

    private String transactionReference;
    private BigDecimal amount;
    private LocalDate transactionDate;
    private PaymentMethod paymentMethod;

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
}