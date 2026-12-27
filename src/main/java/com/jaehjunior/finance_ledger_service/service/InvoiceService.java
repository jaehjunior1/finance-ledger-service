package com.jaehjunior.finance_ledger_service.service;

import com.jaehjunior.finance_ledger_service.dto.InvoiceRequest;
import com.jaehjunior.finance_ledger_service.dto.InvoiceResponse;
import com.jaehjunior.finance_ledger_service.dto.JournalEntryRequest;
import com.jaehjunior.finance_ledger_service.dto.JournalLineRequest;

import com.jaehjunior.finance_ledger_service.entity.Invoice;
import com.jaehjunior.finance_ledger_service.entity.InvoiceStatus;
import com.jaehjunior.finance_ledger_service.entity.LedgerAccount;

import com.jaehjunior.finance_ledger_service.exception.ResourceNotFoundException;

import com.jaehjunior.finance_ledger_service.repository.InvoiceRepository;
import com.jaehjunior.finance_ledger_service.repository.LedgerAccountRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class InvoiceService {

    private static final String RECEIVABLE_ACCOUNT_CODE = "1100";
    private static final String REVENUE_ACCOUNT_CODE = "4002";

    private final InvoiceRepository invoiceRepository;
    private final LedgerAccountRepository ledgerAccountRepository;
    private final JournalEntryService journalEntryService;
    private final AuditLogService auditLogService;

    public InvoiceService(
            InvoiceRepository invoiceRepository,
            LedgerAccountRepository ledgerAccountRepository,
            JournalEntryService journalEntryService,
            AuditLogService auditLogService) {

        this.invoiceRepository = invoiceRepository;
        this.ledgerAccountRepository = ledgerAccountRepository;
        this.journalEntryService = journalEntryService;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public InvoiceResponse createInvoice(InvoiceRequest request) {

        validateInvoice(request);

        if (invoiceRepository.existsByInvoiceNumber(
                request.getInvoiceNumber().trim())) {

            throw new IllegalArgumentException(
                    "An invoice with this invoice number already exists."
            );
        }

        LedgerAccount receivableAccount = ledgerAccountRepository
                .findByAccountCode(RECEIVABLE_ACCOUNT_CODE)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Accounts Receivable account with code 1100 was not found."
                ));

        LedgerAccount revenueAccount = ledgerAccountRepository
                .findByAccountCode(REVENUE_ACCOUNT_CODE)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "School Fees Revenue account with code 4002 was not found."
                ));

        Invoice invoice = new Invoice();

        invoice.setInvoiceNumber(request.getInvoiceNumber().trim());
        invoice.setCustomerName(request.getCustomerName().trim());
        invoice.setCustomerReference(request.getCustomerReference());
        invoice.setDescription(request.getDescription());
        invoice.setIssueDate(request.getIssueDate());
        invoice.setDueDate(request.getDueDate());
        invoice.setTotalAmount(request.getTotalAmount());
        invoice.setAmountPaid(BigDecimal.ZERO);
        invoice.setStatus(InvoiceStatus.UNPAID);

        Invoice savedInvoice = invoiceRepository.save(invoice);

        String journalReference =
                "INV-" + savedInvoice.getInvoiceNumber();

        JournalEntryRequest journalRequest = new JournalEntryRequest(
                journalReference,
                "Invoice issued: " + savedInvoice.getInvoiceNumber(),
                savedInvoice.getIssueDate(),
                List.of(
                        new JournalLineRequest(
                                receivableAccount.getId(),
                                savedInvoice.getTotalAmount(),
                                BigDecimal.ZERO
                        ),
                        new JournalLineRequest(
                                revenueAccount.getId(),
                                BigDecimal.ZERO,
                                savedInvoice.getTotalAmount()
                        )
                )
        );

        var journalEntry =
                journalEntryService.createJournalEntry(journalRequest);

        journalEntryService.postJournalEntry(journalEntry.getId());

        auditLogService.record(
                "INVOICE_CREATED",
                "INVOICE",
                savedInvoice.getId(),
                "Invoice " + savedInvoice.getInvoiceNumber()
                        + " created with total amount "
                        + savedInvoice.getTotalAmount()
        );

        return convertToResponse(savedInvoice);
    }

    @Transactional(readOnly = true)
    public List<InvoiceResponse> getAllInvoices() {

        return invoiceRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public InvoiceResponse getInvoiceById(Long id) {

        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Invoice not found with ID: " + id
                ));

        return convertToResponse(invoice);
    }

    private void validateInvoice(InvoiceRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Invoice request cannot be empty."
            );
        }

        if (request.getInvoiceNumber() == null
                || request.getInvoiceNumber().isBlank()) {
            throw new IllegalArgumentException(
                    "Invoice number is required."
            );
        }

        if (request.getInvoiceNumber().trim().length() > 80) {
            throw new IllegalArgumentException(
                    "Invoice number cannot exceed 80 characters."
            );
        }

        if (request.getCustomerName() == null
                || request.getCustomerName().isBlank()) {
            throw new IllegalArgumentException(
                    "Customer name is required."
            );
        }

        if (request.getCustomerName().trim().length() > 150) {
            throw new IllegalArgumentException(
                    "Customer name cannot exceed 150 characters."
            );
        }

        if (request.getCustomerReference() != null
                && request.getCustomerReference().length() > 100) {
            throw new IllegalArgumentException(
                    "Customer reference cannot exceed 100 characters."
            );
        }

        if (request.getDescription() != null
                && request.getDescription().length() > 255) {
            throw new IllegalArgumentException(
                    "Description cannot exceed 255 characters."
            );
        }

        if (request.getIssueDate() == null) {
            throw new IllegalArgumentException(
                    "Invoice issue date is required."
            );
        }

        if (request.getDueDate() == null) {
            throw new IllegalArgumentException(
                    "Invoice due date is required."
            );
        }

        if (request.getDueDate().isBefore(request.getIssueDate())) {
            throw new IllegalArgumentException(
                    "Invoice due date cannot be before issue date."
            );
        }

        if (request.getTotalAmount() == null
                || request.getTotalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Invoice amount must be greater than zero."
            );
        }

        if (request.getTotalAmount().scale() > 2) {
            throw new IllegalArgumentException(
                    "Invoice amount cannot have more than two decimal places."
            );
        }
    }

    private InvoiceResponse convertToResponse(Invoice invoice) {

        BigDecimal outstandingAmount =
                invoice.getTotalAmount().subtract(invoice.getAmountPaid());

        return new InvoiceResponse(
                invoice.getId(),
                invoice.getInvoiceNumber(),
                invoice.getCustomerName(),
                invoice.getCustomerReference(),
                invoice.getDescription(),
                invoice.getIssueDate(),
                invoice.getDueDate(),
                invoice.getTotalAmount(),
                invoice.getAmountPaid(),
                outstandingAmount,
                invoice.getStatus(),
                invoice.getCreatedAt()
        );
    }
}