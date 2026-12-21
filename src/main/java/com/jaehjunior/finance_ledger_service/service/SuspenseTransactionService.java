package com.jaehjunior.finance_ledger_service.service;

import com.jaehjunior.finance_ledger_service.dto.JournalEntryRequest;
import com.jaehjunior.finance_ledger_service.dto.JournalLineRequest;
import com.jaehjunior.finance_ledger_service.dto.ResolveSuspenseRequest;
import com.jaehjunior.finance_ledger_service.dto.SuspenseTransactionRequest;
import com.jaehjunior.finance_ledger_service.entity.*;
import com.jaehjunior.finance_ledger_service.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Service
public class SuspenseTransactionService {

    private static final String BANK_ACCOUNT_CODE = "1001";
    private static final String SUSPENSE_ACCOUNT_CODE = "2100";
    private static final String RECEIVABLE_ACCOUNT_CODE = "1100";

    private final SuspenseTransactionRepository suspenseRepository;
    private final LedgerAccountRepository accountRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final JournalEntryService journalEntryService;

    public SuspenseTransactionService(
            SuspenseTransactionRepository suspenseRepository,
            LedgerAccountRepository accountRepository,
            InvoiceRepository invoiceRepository,
            PaymentRepository paymentRepository,
            JournalEntryService journalEntryService) {

        this.suspenseRepository = suspenseRepository;
        this.accountRepository = accountRepository;
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.journalEntryService = journalEntryService;
    }

    @Transactional
    public SuspenseTransaction recordUnidentifiedPayment(
            SuspenseTransactionRequest request) {

        if (request.getTransactionReference() == null
                || request.getTransactionReference().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Transaction reference is required."
            );
        }

        if (request.getTransactionReference().length() > 80) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Transaction reference cannot exceed 80 characters."
            );
        }

        if (suspenseRepository.existsByTransactionReference(
                request.getTransactionReference())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Suspense transaction reference already exists."
            );
        }

        validateAmount(request.getAmount());

        if (request.getTransactionDate() == null
                || request.getPaymentMethod() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Transaction date and payment method are required."
            );
        }

        LedgerAccount bank = getAccount(BANK_ACCOUNT_CODE);
        LedgerAccount suspense = getAccount(SUSPENSE_ACCOUNT_CODE);

        JournalEntryRequest journalRequest = new JournalEntryRequest();
        journalRequest.setReference(
                "SUSP-IN-" + request.getTransactionReference()
        );
        journalRequest.setDescription(
                "Unidentified incoming payment recorded in suspense"
        );
        journalRequest.setTransactionDate(request.getTransactionDate());
        journalRequest.setJournalLines(List.of(
                new JournalLineRequest(
                        bank.getId(),
                        request.getAmount(),
                        BigDecimal.ZERO
                ),
                new JournalLineRequest(
                        suspense.getId(),
                        BigDecimal.ZERO,
                        request.getAmount()
                )
        ));

        var journalResponse =
                journalEntryService.createJournalEntry(journalRequest);

        journalEntryService.postJournalEntry(journalResponse.getId());

        SuspenseTransaction transaction = new SuspenseTransaction();
        transaction.setTransactionReference(
                request.getTransactionReference()
        );
        transaction.setAmount(request.getAmount());
        transaction.setTransactionDate(request.getTransactionDate());
        transaction.setPaymentMethod(request.getPaymentMethod());
        transaction.setOriginalJournalEntryId(journalResponse.getId());
        transaction.setStatus(SuspenseTransactionStatus.PENDING);

        return suspenseRepository.save(transaction);
    }

    @Transactional
    public SuspenseTransaction resolveSuspenseTransaction(
            Long suspenseId,
            ResolveSuspenseRequest request) {

        SuspenseTransaction transaction =
                suspenseRepository.findByIdForUpdate(suspenseId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Suspense transaction not found."
                        ));

        if (transaction.getStatus()
                == SuspenseTransactionStatus.RESOLVED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This suspense transaction has already been resolved."
            );
        }

        if (request.getInvoiceId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invoice ID is required."
            );
        }

        Invoice invoice = invoiceRepository
                .findByIdForUpdate(request.getInvoiceId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Invoice not found."
                ));

        BigDecimal outstanding =
                invoice.getTotalAmount().subtract(invoice.getAmountPaid());

        if (transaction.getAmount().compareTo(outstanding) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Suspense amount exceeds the invoice outstanding balance of "
                            + outstanding
            );
        }

        String paymentReference =
                "SUSP-" + transaction.getTransactionReference();

        if (paymentRepository.existsByPaymentReference(paymentReference)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A payment with this reference already exists."
            );
        }

        LedgerAccount suspense = getAccount(SUSPENSE_ACCOUNT_CODE);
        LedgerAccount receivable = getAccount(RECEIVABLE_ACCOUNT_CODE);

        JournalEntryRequest journalRequest = new JournalEntryRequest();
        journalRequest.setReference(
                "SUSP-RES-" + transaction.getTransactionReference()
        );
        journalRequest.setDescription(
                "Transfer of identified suspense payment to accounts receivable"
        );
        journalRequest.setTransactionDate(transaction.getTransactionDate());
        journalRequest.setJournalLines(List.of(
                new JournalLineRequest(
                        suspense.getId(),
                        transaction.getAmount(),
                        BigDecimal.ZERO
                ),
                new JournalLineRequest(
                        receivable.getId(),
                        BigDecimal.ZERO,
                        transaction.getAmount()
                )
        ));

        var journalResponse =
                journalEntryService.createJournalEntry(journalRequest);

        journalEntryService.postJournalEntry(journalResponse.getId());

        Payment payment = new Payment();
        payment.setPaymentReference(paymentReference);
        payment.setInvoice(invoice);
        payment.setAmount(transaction.getAmount());
        payment.setPaymentDate(transaction.getTransactionDate());
        payment.setPaymentMethod(transaction.getPaymentMethod());

        Payment savedPayment = paymentRepository.save(payment);

        BigDecimal newAmountPaid =
                invoice.getAmountPaid().add(transaction.getAmount());

        invoice.setAmountPaid(newAmountPaid);

        if (newAmountPaid.compareTo(invoice.getTotalAmount()) == 0) {
            invoice.setStatus(InvoiceStatus.PAID);
        } else {
            invoice.setStatus(InvoiceStatus.PARTIALLY_PAID);
        }

        invoiceRepository.save(invoice);

        transaction.setStatus(SuspenseTransactionStatus.RESOLVED);
        transaction.setInvoiceId(invoice.getId());
        transaction.setPaymentId(savedPayment.getId());
        transaction.setResolutionJournalEntryId(journalResponse.getId());
        transaction.setResolvedAt(OffsetDateTime.now());

        return suspenseRepository.save(transaction);
    }

    @Transactional(readOnly = true)
    public List<SuspenseTransaction> getAllTransactions() {
        return suspenseRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public SuspenseTransaction getTransactionById(Long id) {
        return suspenseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Suspense transaction not found."
                ));
    }

    private LedgerAccount getAccount(String accountCode) {
        return accountRepository.findByAccountCode(accountCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Ledger account " + accountCode + " not found."
                ));
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Amount must be greater than zero."
            );
        }

        if (amount.scale() > 2) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Amount cannot have more than two decimal places."
            );
        }
    }
}