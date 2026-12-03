
package com.jaehjunior.finance_ledger_service.repository;

import com.jaehjunior.finance_ledger_service.entity.JournalEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JournalEntryRepository
        extends JpaRepository<JournalEntry, Long> {
            
            boolean existsByReference(String reference);

}
