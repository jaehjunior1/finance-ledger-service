package com.jaehjunior.finance_ledger_service.repository;

import com.jaehjunior.finance_ledger_service.entity.ReconciliationItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReconciliationItemRepository
        extends JpaRepository<ReconciliationItem, Long> {

    List<ReconciliationItem> findAllByBatch_IdOrderByIdAsc(Long batchId);
}