
package com.jaehjunior.finance_ledger_service.dto;

import java.time.LocalDate;
import java.util.List;

public class JournalEntryResponse {

    private Long id;
    private String reference;
    private String description;
    private String status;
    private LocalDate transactionDate;
    private List<JournalLineResponse> journalLines;

    public JournalEntryResponse(
            Long id,
            String reference,
            String description,
            String status,
            LocalDate transactionDate,
            List<JournalLineResponse> journalLines) {

        this.id = id;
        this.reference = reference;
        this.description = description;
        this.status = status;
        this.transactionDate = transactionDate;
        this.journalLines = journalLines;
    }

    public Long getId() {
        return id;
    }

    public String getReference() {
        return reference;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public List<JournalLineResponse> getJournalLines() {
        return journalLines;
    }
}
