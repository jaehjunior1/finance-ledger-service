
package com.jaehjunior.finance_ledger_service.repository;

import com.jaehjunior.finance_ledger_service.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    boolean existsByPaymentReference(String paymentReference);

    Optional<Payment> findByPaymentReference(String paymentReference);

    Optional<Payment> findByIdempotencyKey(String idempotencyKey);

    List<Payment> findAllByOrderByPaymentDateDesc();

    List<Payment> findByInvoice_IdOrderByPaymentDateDesc(Long invoiceId);

    List<Payment> findAllByPaymentDateBetween(
            LocalDate startDate,
            LocalDate endDate
    );
}
