package com.jaehjunior.finance_ledger_service.repository;

import com.jaehjunior.finance_ledger_service.entity.ReconciliationBatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReconciliationBatchRepository
        extends JpaRepository<ReconciliationBatch, Long> {

    List<ReconciliationBatch> findAllByOrderByUploadedAtDesc();
}