
package com.jaehjunior.finance_ledger_service.repository;

import com.jaehjunior.finance_ledger_service.entity.JournalLine;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface JournalLineRepository
        extends JpaRepository<JournalLine, Long> {

    @Query("""
        SELECT COALESCE(SUM(line.debit), 0)
        FROM JournalLine line
        WHERE line.ledgerAccount.id = :accountId
        AND line.journalEntry.status = 'POSTED'
        """)
    BigDecimal calculateTotalDebits(
            @Param("accountId") Long accountId
    );

    @Query("""
        SELECT COALESCE(SUM(line.credit), 0)
        FROM JournalLine line
        WHERE line.ledgerAccount.id = :accountId
        AND line.journalEntry.status = 'POSTED'
        """)
    BigDecimal calculateTotalCredits(
            @Param("accountId") Long accountId
    );

    @Query("""
        SELECT
            line.ledgerAccount.id AS accountId,
            SUM(line.debit) AS totalDebits,
            SUM(line.credit) AS totalCredits
        FROM JournalLine line
        WHERE line.journalEntry.status = 'POSTED'
        AND line.journalEntry.transactionDate <= :asOfDate
        GROUP BY line.ledgerAccount.id
        """)
    List<AccountTotalsProjection> calculateAccountTotalsAsOfDate(
            @Param("asOfDate") LocalDate asOfDate
    );
}
