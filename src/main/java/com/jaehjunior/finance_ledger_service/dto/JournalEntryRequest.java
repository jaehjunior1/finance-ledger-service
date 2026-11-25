package com.jaehjunior.finance_ledger_service.dto;

import java.time.LocalDate;
import java.util.List;

public class JournalEntryRequest {

    private String reference;

    private String description;

    private LocalDate transactionDate;

    private List<JournalLineRequest> journalLines;

    public JournalEntryRequest() {
    }

    public JournalEntryRequest(
            String reference,
            String description,
            LocalDate transactionDate,
            List<JournalLineRequest> journalLines) {
        this.reference = reference;
        this.description = description;
        this.transactionDate = transactionDate;
        this.journalLines = journalLines;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
    }

    public List<JournalLineRequest> getJournalLines() {
        return journalLines;
    }

    public void setJournalLines(List<JournalLineRequest> journalLines) {
        this.journalLines = journalLines;
    }
}