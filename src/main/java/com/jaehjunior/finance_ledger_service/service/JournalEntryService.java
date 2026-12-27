package com.jaehjunior.finance_ledger_service.service;

import com.jaehjunior.finance_ledger_service.dto.JournalEntryRequest;
import com.jaehjunior.finance_ledger_service.dto.JournalLineRequest;
import com.jaehjunior.finance_ledger_service.dto.JournalEntryResponse;
import com.jaehjunior.finance_ledger_service.dto.JournalLineResponse;

import com.jaehjunior.finance_ledger_service.entity.JournalEntry;
import com.jaehjunior.finance_ledger_service.entity.JournalLine;
import com.jaehjunior.finance_ledger_service.entity.LedgerAccount;

import com.jaehjunior.finance_ledger_service.repository.JournalEntryRepository;
import com.jaehjunior.finance_ledger_service.repository.LedgerAccountRepository;

import com.jaehjunior.finance_ledger_service.exception.DuplicateReferenceException;
import com.jaehjunior.finance_ledger_service.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class JournalEntryService {

    private final JournalEntryRepository journalEntryRepository;
    private final LedgerAccountRepository ledgerAccountRepository;
    private final AuditLogService auditLogService;

    public JournalEntryService(
            JournalEntryRepository journalEntryRepository,
            LedgerAccountRepository ledgerAccountRepository,
            AuditLogService auditLogService) {

        this.journalEntryRepository = journalEntryRepository;
        this.ledgerAccountRepository = ledgerAccountRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public JournalEntryResponse createJournalEntry(
            JournalEntryRequest request) {

        if (journalEntryRepository.existsByReference(request.getReference())) {
            throw new DuplicateReferenceException(
                    "A journal entry with this reference already exists: "
                            + request.getReference()
            );
        }

        validateJournalEntry(request);

        JournalEntry entry = new JournalEntry(
                request.getReference(),
                request.getDescription(),
                "DRAFT",
                request.getTransactionDate()
        );

        for (JournalLineRequest lineRequest : request.getJournalLines()) {

            LedgerAccount account = ledgerAccountRepository
                    .findById(lineRequest.getAccountId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Ledger account not found with ID: "
                                            + lineRequest.getAccountId()
                            )
                    );

            JournalLine line = new JournalLine();

            line.setJournalEntry(entry);
            line.setLedgerAccount(account);

            line.setDebit(
                    lineRequest.getDebit() == null
                            ? BigDecimal.ZERO : lineRequest.getDebit()
            );

            line.setCredit(
                    lineRequest.getCredit() == null
                            ? BigDecimal.ZERO : lineRequest.getCredit()
            );

            entry.getJournalLines().add(line);
        }

        JournalEntry savedEntry = journalEntryRepository.save(entry);

        return convertToResponse(savedEntry);
    }

    @Transactional(readOnly = true)
    public List<JournalEntryResponse> getAllJournalEntries() {

        return journalEntryRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public JournalEntryResponse getJournalEntryById(Long id) {

        JournalEntry entry = journalEntryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Journal entry not found with ID: " + id
                        )
                );

        return convertToResponse(entry);
    }

    @Transactional
    public JournalEntryResponse postJournalEntry(Long id) {

        JournalEntry entry = journalEntryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Journal entry not found with ID: " + id
                        )
                );

        if (!"DRAFT".equals(entry.getStatus())) {
            throw new IllegalArgumentException(
                    "Only draft journal entries can be posted."
            );
        }

        JournalEntryRequest validationRequest = new JournalEntryRequest(
                entry.getReference(),
                entry.getDescription(),
                entry.getTransactionDate(),
                entry.getJournalLines().stream()
                        .map(line -> new JournalLineRequest(
                                line.getLedgerAccount().getId(),
                                line.getDebit(),
                                line.getCredit()
                        ))
                        .toList()
        );

        validateJournalEntry(validationRequest);

        entry.setStatus("POSTED");

        JournalEntry savedEntry = journalEntryRepository.save(entry);

        auditLogService.record(
                "JOURNAL_ENTRY_POSTED",
                "JOURNAL_ENTRY",
                savedEntry.getId(),
                "Journal entry " + savedEntry.getReference()
                        + " posted successfully."
        );

        return convertToResponse(savedEntry);
    }

    private JournalEntryResponse convertToResponse(JournalEntry entry) {

        List<JournalLineResponse> lines = entry.getJournalLines()
                .stream()
                .map(line -> new JournalLineResponse(
                        line.getLedgerAccount().getId(),
                        line.getDebit(),
                        line.getCredit()
                ))
                .toList();

        return new JournalEntryResponse(
                entry.getId(),
                entry.getReference(),
                entry.getDescription(),
                entry.getStatus(),
                entry.getTransactionDate(),
                lines
        );
    }

    public void validateJournalEntry(JournalEntryRequest request) {

        if (request.getJournalLines() == null ||
                request.getJournalLines().size() < 2) {

            throw new IllegalArgumentException(
                    "A journal entry must contain at least two lines"
            );
        }

        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;

        for (JournalLineRequest line : request.getJournalLines()) {

            BigDecimal debit = line.getDebit() == null
                    ? BigDecimal.ZERO : line.getDebit();

            BigDecimal credit = line.getCredit() == null
                    ? BigDecimal.ZERO : line.getCredit();

            if (debit.signum() < 0 || credit.signum() < 0) {
                throw new IllegalArgumentException(
                        "Debit and credit amounts cannot be negative"
                );
            }

            boolean hasDebit = debit.compareTo(BigDecimal.ZERO) > 0;
            boolean hasCredit = credit.compareTo(BigDecimal.ZERO) > 0;

            if (hasDebit == hasCredit) {
                throw new IllegalArgumentException(
                        "Each line must have either a debit or a credit, not both"
                );
            }

            totalDebit = totalDebit.add(debit);
            totalCredit = totalCredit.add(credit);
        }

        if (totalDebit.compareTo(totalCredit) != 0) {
            throw new IllegalArgumentException(
                    "Journal entry is not balanced. Total debit must equal total credit"
            );
        }
    }
}