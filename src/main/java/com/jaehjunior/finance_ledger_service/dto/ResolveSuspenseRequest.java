package com.jaehjunior.finance_ledger_service.dto;

public class ResolveSuspenseRequest {

    private Long invoiceId;

    public Long getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(Long invoiceId) {
        this.invoiceId = invoiceId;
    }
}