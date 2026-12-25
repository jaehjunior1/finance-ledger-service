package com.jaehjunior.finance_ledger_service.repository;

import com.jaehjunior.finance_ledger_service.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository
        extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByEntityTypeAndEntityIdOrderByIdDesc(
            String entityType, Long entityId);
}