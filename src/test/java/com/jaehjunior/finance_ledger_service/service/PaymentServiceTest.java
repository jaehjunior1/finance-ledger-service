
package com.jaehjunior.finance_ledger_service.service;

import com.jaehjunior.finance_ledger_service.dto.JournalEntryRequest;
import com.jaehjunior.finance_ledger_service.dto.JournalEntryResponse;
import com.jaehjunior.finance_ledger_service.dto.PaymentRequest;
import com.jaehjunior.finance_ledger_service.entity.Invoice;
import com.jaehjunior.finance_ledger_service.entity.LedgerAccount;
import com.jaehjunior.finance_ledger_service.entity.Payment;
import com.jaehjunior.finance_ledger_service.entity.PaymentMethod;
import com.jaehjunior.finance_ledger_service.exception.DuplicateReferenceException;
import com.jaehjunior.finance_ledger_service.repository.InvoiceRepository;
import com.jaehjunior.finance_ledger_service.repository.LedgerAccountRepository;
import com.jaehjunior.finance_ledger_service.repository.PaymentRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private InvoiceRepository invoiceRepository;

    @Mock
    private LedgerAccountRepository ledgerAccountRepository;

    @Mock
    private JournalEntryService journalEntryService;

    @Mock
    private AuditLogService auditLogService;

    private PaymentService paymentService;
    private PaymentRequest request;
    private Invoice invoice;
    private PaymentMethod paymentMethod;

    @BeforeEach
    void setUp() {

        paymentService = new PaymentService(
                paymentRepository,
                invoiceRepository,
                ledgerAccountRepository,
                journalEntryService,
                auditLogService
        );

        paymentMethod = PaymentMethod.values()[0];
        invoice = mock(Invoice.class);

        request = new PaymentRequest();
        request.setPaymentReference("PAY-TEST-001");
        request.setInvoiceId(1L);
        request.setAmount(new BigDecimal("5000.00"));
        request.setPaymentDate(LocalDate.of(2026, 12, 30));
        request.setPaymentMethod(paymentMethod);
    }

    @Test
    void shouldRecordSuccessfulPayment() {

        when(paymentRepository.findByIdempotencyKey("KEY-001"))
                .thenReturn(Optional.empty());

        when(invoiceRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(invoice));

        when(paymentRepository.existsByPaymentReference("PAY-TEST-001"))
                .thenReturn(false);

        when(invoice.getTotalAmount())
                .thenReturn(new BigDecimal("10000.00"));

        when(invoice.getAmountPaid())
                .thenReturn(BigDecimal.ZERO);

        when(invoice.getId()).thenReturn(1L);
        when(invoice.getInvoiceNumber()).thenReturn("INV-001");
        when(invoice.getCustomerName()).thenReturn("Test Customer");

        LedgerAccount bankAccount = mock(LedgerAccount.class);
        LedgerAccount receivableAccount = mock(LedgerAccount.class);

        when(bankAccount.getId()).thenReturn(1L);
        when(receivableAccount.getId()).thenReturn(2L);

        when(ledgerAccountRepository.findByAccountCode("1001"))
                .thenReturn(Optional.of(bankAccount));

        when(ledgerAccountRepository.findByAccountCode("1100"))
                .thenReturn(Optional.of(receivableAccount));

        Payment savedPayment = mock(Payment.class);

        when(paymentRepository.saveAndFlush(any(Payment.class)))
                .thenReturn(savedPayment);

        when(savedPayment.getId()).thenReturn(1L);
        when(savedPayment.getPaymentReference())
                .thenReturn("PAY-TEST-001");
        when(savedPayment.getInvoice()).thenReturn(invoice);
        when(savedPayment.getAmount())
                .thenReturn(new BigDecimal("5000.00"));
        when(savedPayment.getPaymentDate())
                .thenReturn(request.getPaymentDate());
        when(savedPayment.getPaymentMethod())
                .thenReturn(paymentMethod);
        when(savedPayment.getCreatedAt()).thenReturn(null);

        // Return a real mocked response instead of null.
        JournalEntryResponse journalResponse =
                mock(JournalEntryResponse.class);

        when(journalResponse.getId()).thenReturn(1L);

        when(journalEntryService.createJournalEntry(
                any(JournalEntryRequest.class)))
                .thenReturn(journalResponse);

        var response = paymentService.createPayment(request, "KEY-001");

        assertNotNull(response);
        assertEquals("PAY-TEST-001", response.getPaymentReference());

        verify(paymentRepository).saveAndFlush(any(Payment.class));

        verify(journalEntryService).createJournalEntry(
                any(JournalEntryRequest.class));

        verify(journalEntryService).postJournalEntry(1L);

        verify(auditLogService).record(
                eq("PAYMENT_RECORDED"),
                eq("PAYMENT"),
                eq(1L),
                anyString()
        );
    }

    @Test
    void shouldRejectPaymentExceedingOutstandingBalance() {

        when(paymentRepository.findByIdempotencyKey("KEY-002"))
                .thenReturn(Optional.empty());

        when(invoiceRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(invoice));

        when(invoice.getTotalAmount())
                .thenReturn(new BigDecimal("10000.00"));

        when(invoice.getAmountPaid())
                .thenReturn(new BigDecimal("7000.00"));

        request.setAmount(new BigDecimal("5000.00"));

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.createPayment(request, "KEY-002")
        );

        verify(paymentRepository, never())
                .saveAndFlush(any(Payment.class));
    }

    @Test
    void shouldReturnExistingPaymentForSameIdempotencyKey() {

        Payment existingPayment = createExistingPayment();

        when(paymentRepository.findByIdempotencyKey("KEY-003"))
                .thenReturn(Optional.of(existingPayment));

        var response = paymentService.createPayment(request, "KEY-003");

        assertNotNull(response);
        assertEquals("PAY-TEST-001", response.getPaymentReference());

        verify(paymentRepository, never())
                .saveAndFlush(any(Payment.class));

        verify(journalEntryService, never())
                .createJournalEntry(any(JournalEntryRequest.class));

        verify(auditLogService, never()).record(
                anyString(), anyString(), anyLong(), anyString()
        );
    }

    @Test
    void shouldRejectDifferentDetailsWithSameIdempotencyKey() {

        Payment existingPayment = mock(Payment.class);
        Invoice existingInvoice = mock(Invoice.class);

        when(existingPayment.getPaymentReference())
                .thenReturn("PAY-TEST-001");

        when(existingPayment.getInvoice())
                .thenReturn(existingInvoice);

        when(existingInvoice.getId()).thenReturn(1L);

        when(existingPayment.getAmount())
                .thenReturn(new BigDecimal("5000.00"));

        request.setAmount(new BigDecimal("6000.00"));

        when(paymentRepository.findByIdempotencyKey("KEY-004"))
                .thenReturn(Optional.of(existingPayment));

        assertThrows(
                DuplicateReferenceException.class,
                () -> paymentService.createPayment(request, "KEY-004")
        );

        verify(paymentRepository, never())
                .saveAndFlush(any(Payment.class));
    }

    private Payment createExistingPayment() {

        Payment existingPayment = mock(Payment.class);
        Invoice existingInvoice = mock(Invoice.class);

        when(existingPayment.getPaymentReference())
                .thenReturn("PAY-TEST-001");

        when(existingPayment.getInvoice())
                .thenReturn(existingInvoice);

        when(existingInvoice.getId()).thenReturn(1L);

        when(existingPayment.getAmount())
                .thenReturn(new BigDecimal("5000.00"));

        when(existingPayment.getPaymentDate())
                .thenReturn(request.getPaymentDate());

        when(existingPayment.getPaymentMethod())
                .thenReturn(paymentMethod);

        when(existingInvoice.getInvoiceNumber())
                .thenReturn("INV-001");

        when(existingInvoice.getCustomerName())
                .thenReturn("Test Customer");

        return existingPayment;
    }
}
