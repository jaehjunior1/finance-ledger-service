package com.jaehjunior.finance_ledger_service.service;

import com.jaehjunior.finance_ledger_service.dto.PaymentRequest;
import com.jaehjunior.finance_ledger_service.dto.PaymentResponse;
import com.jaehjunior.finance_ledger_service.dto.JournalEntryRequest;
import com.jaehjunior.finance_ledger_service.dto.JournalLineRequest;

import com.jaehjunior.finance_ledger_service.entity.Invoice;
import com.jaehjunior.finance_ledger_service.entity.InvoiceStatus;
import com.jaehjunior.finance_ledger_service.entity.LedgerAccount;
import com.jaehjunior.finance_ledger_service.entity.Payment;

import com.jaehjunior.finance_ledger_service.exception.DuplicateReferenceException;
import com.jaehjunior.finance_ledger_service.exception.ResourceNotFoundException;

import com.jaehjunior.finance_ledger_service.repository.InvoiceRepository;
import com.jaehjunior.finance_ledger_service.repository.LedgerAccountRepository;
import com.jaehjunior.finance_ledger_service.repository.PaymentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PaymentService {

    private static final String BANK_ACCOUNT_CODE = "1001";
    private static final String RECEIVABLE_ACCOUNT_CODE = "1100";

    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;
    private final LedgerAccountRepository ledgerAccountRepository;
    private final JournalEntryService journalEntryService;
    private final AuditLogService auditLogService;

    public PaymentService(
            PaymentRepository paymentRepository,
            InvoiceRepository invoiceRepository,
            LedgerAccountRepository ledgerAccountRepository,
            JournalEntryService journalEntryService,
            AuditLogService auditLogService) {

        this.paymentRepository = paymentRepository;
        this.invoiceRepository = invoiceRepository;
        this.ledgerAccountRepository = ledgerAccountRepository;
        this.journalEntryService = journalEntryService;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public PaymentResponse createPayment(
            PaymentRequest request,
            String idempotencyKey) {

        validatePayment(request);
        validateIdempotencyKey(idempotencyKey);

        String paymentReference = request.getPaymentReference().trim();
        String key = idempotencyKey.trim();

        // First check: has this request already been processed?
        Payment existingPayment = paymentRepository
                .findByIdempotencyKey(key)
                .orElse(null);

        if (existingPayment != null) {
            return handleExistingPayment(existingPayment, request);
        }

        // Lock invoice to protect its outstanding balance.
        Invoice invoice = invoiceRepository
                .findByIdForUpdate(request.getInvoiceId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Invoice not found with ID: " + request.getInvoiceId()
                ));

        // Second check after obtaining invoice lock.
        existingPayment = paymentRepository
                .findByIdempotencyKey(key)
                .orElse(null);

        if (existingPayment != null) {
            return handleExistingPayment(existingPayment, request);
        }

        if (paymentRepository.existsByPaymentReference(paymentReference)) {
            throw new DuplicateReferenceException(
                    "A payment with this reference already exists: "
                            + paymentReference
            );
        }

        BigDecimal outstandingAmount = invoice.getTotalAmount()
                .subtract(invoice.getAmountPaid());

        if (outstandingAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "This invoice has already been fully paid."
            );
        }

        if (request.getAmount().compareTo(outstandingAmount) > 0) {
            throw new IllegalArgumentException(
                    "Payment amount exceeds the outstanding invoice balance of "
                            + outstandingAmount
            );
        }

        LedgerAccount bankAccount = ledgerAccountRepository
                .findByAccountCode(BANK_ACCOUNT_CODE)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Bank Account with code 1001 was not found."
                ));

        LedgerAccount receivableAccount = ledgerAccountRepository
                .findByAccountCode(RECEIVABLE_ACCOUNT_CODE)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Accounts Receivable account with code 1100 was not found."
                ));

        Payment payment = new Payment();

        payment.setPaymentReference(paymentReference);
        payment.setIdempotencyKey(key);
        payment.setInvoice(invoice);
        payment.setAmount(request.getAmount());
        payment.setPaymentDate(request.getPaymentDate());
        payment.setPaymentMethod(request.getPaymentMethod());

        Payment savedPayment = paymentRepository.saveAndFlush(payment);

        BigDecimal newAmountPaid = invoice.getAmountPaid()
                .add(request.getAmount());

        invoice.setAmountPaid(newAmountPaid);

        if (newAmountPaid.compareTo(invoice.getTotalAmount()) == 0) {
            invoice.setStatus(InvoiceStatus.PAID);
        } else {
            invoice.setStatus(InvoiceStatus.PARTIALLY_PAID);
        }

        invoiceRepository.save(invoice);

        String journalReference = "PAY-" + paymentReference;

        JournalEntryRequest journalRequest = new JournalEntryRequest(
                journalReference,
                "Payment received: " + paymentReference,
                request.getPaymentDate(),
                List.of(
                        new JournalLineRequest(
                                bankAccount.getId(),
                                request.getAmount(),
                                BigDecimal.ZERO
                        ),
                        new JournalLineRequest(
                                receivableAccount.getId(),
                                BigDecimal.ZERO,
                                request.getAmount()
                        )
                )
        );

        var journalEntry =
                journalEntryService.createJournalEntry(journalRequest);

        journalEntryService.postJournalEntry(journalEntry.getId());

        // Record the audit event only for a newly created payment.
        auditLogService.record(
                "PAYMENT_RECORDED",
                "PAYMENT",
                savedPayment.getId(),
                "Payment " + paymentReference
                        + " recorded for invoice "
                        + invoice.getInvoiceNumber()
                        + " with amount " + savedPayment.getAmount()
        );

        return convertToResponse(savedPayment);
    }

    private PaymentResponse handleExistingPayment(
            Payment existingPayment,
            PaymentRequest request) {

        boolean sameRequest =
                existingPayment.getPaymentReference()
                        .equals(request.getPaymentReference().trim())
                && existingPayment.getInvoice().getId()
                        .equals(request.getInvoiceId())
                && existingPayment.getAmount()
                        .compareTo(request.getAmount()) == 0
                && existingPayment.getPaymentDate()
                        .equals(request.getPaymentDate())
                && existingPayment.getPaymentMethod()
                        == request.getPaymentMethod();

        if (!sameRequest) {
            throw new DuplicateReferenceException(
                    "This Idempotency-Key has already been used "
                            + "with different payment details."
            );
        }

        return convertToResponse(existingPayment);
    }

    private void validateIdempotencyKey(String key) {

        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException(
                    "Idempotency-Key header is required."
            );
        }

        if (key.trim().length() > 100) {
            throw new IllegalArgumentException(
                    "Idempotency-Key cannot exceed 100 characters."
            );
        }
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getAllPayments() {

        return paymentRepository.findAllByOrderByPaymentDateDesc()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(Long id) {

        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment not found with ID: " + id
                ));

        return convertToResponse(payment);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsByInvoiceId(Long invoiceId) {

        if (!invoiceRepository.existsById(invoiceId)) {
            throw new ResourceNotFoundException(
                    "Invoice not found with ID: " + invoiceId
            );
        }

        return paymentRepository
                .findByInvoice_IdOrderByPaymentDateDesc(invoiceId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    private void validatePayment(PaymentRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Payment request cannot be empty."
            );
        }

        if (request.getPaymentReference() == null
                || request.getPaymentReference().isBlank()) {
            throw new IllegalArgumentException(
                    "Payment reference is required."
            );
        }

        if (request.getPaymentReference().trim().length() > 80) {
            throw new IllegalArgumentException(
                    "Payment reference cannot exceed 80 characters."
            );
        }

        if (request.getInvoiceId() == null
                || request.getInvoiceId() <= 0) {
            throw new IllegalArgumentException(
                    "A valid invoice ID is required."
            );
        }

        if (request.getAmount() == null
                || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero."
            );
        }

        if (request.getAmount().scale() > 2) {
            throw new IllegalArgumentException(
                    "Payment amount cannot have more than two decimal places."
            );
        }

        if (request.getPaymentDate() == null) {
            throw new IllegalArgumentException(
                    "Payment date is required."
            );
        }

        if (request.getPaymentMethod() == null) {
            throw new IllegalArgumentException(
                    "Payment method is required."
            );
        }
    }

    private PaymentResponse convertToResponse(Payment payment) {

        Invoice invoice = payment.getInvoice();

        return new PaymentResponse(
                payment.getId(),
                payment.getPaymentReference(),
                invoice.getId(),
                invoice.getInvoiceNumber(),
                invoice.getCustomerName(),
                payment.getAmount(),
                payment.getPaymentDate(),
                payment.getPaymentMethod(),
                payment.getCreatedAt()
        );
    }
}