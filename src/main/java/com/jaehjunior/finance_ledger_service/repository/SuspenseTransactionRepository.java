package com.jaehjunior.finance_ledger_service.repository;

import com.jaehjunior.finance_ledger_service.entity.SuspenseTransaction;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SuspenseTransactionRepository
        extends JpaRepository<SuspenseTransaction, Long> {

    boolean existsByTransactionReference(String transactionReference);

    List<SuspenseTransaction> findAllByOrderByCreatedAtDesc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT transaction
        FROM SuspenseTransaction transaction
        WHERE transaction.id = :id
    """)
    Optional<SuspenseTransaction> findByIdForUpdate(@Param("id") Long id);
}