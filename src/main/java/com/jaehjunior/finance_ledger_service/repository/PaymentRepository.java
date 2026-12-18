package com.jaehjunior.finance_ledger_service.repository;

import com.jaehjunior.finance_ledger_service.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    boolean existsByPaymentReference(String paymentReference);

    List<Payment> findAllByOrderByPaymentDateDesc();

    List<Payment> findByInvoice_IdOrderByPaymentDateDesc(Long invoiceId);
}