package com.jaehjunior.finance_ledger_service.service;

import com.jaehjunior.finance_ledger_service.entity.AuditLog;
import com.jaehjunior.finance_ledger_service.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void record(String action, String entityType,
                       Long entityId, String description) {
        auditLogRepository.save(new AuditLog(
                action, entityType, entityId, description
        ));
    }
}