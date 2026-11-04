
package com.jaehjunior.finance_ledger_service.repository;

import com.jaehjunior.finance_ledger_service.entity.JournalLine;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JournalLineRepository
        extends JpaRepository<JournalLine, Long> {

}
