package com.jaehjunior.finance_ledger_service.repository;

import com.jaehjunior.finance_ledger_service.entity.DailyAccountBalance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DailyAccountBalanceRepository
        extends JpaRepository<DailyAccountBalance, Long> {

    List<DailyAccountBalance> findByBalanceDate(
            LocalDate balanceDate
    );

    List<DailyAccountBalance>
    findByBalanceDateOrderByLedgerAccount_AccountCode(
            LocalDate balanceDate
    );

    List<DailyAccountBalance>
    findByBalanceDateBetweenOrderByBalanceDateAscLedgerAccount_AccountCode(
            LocalDate fromDate,
            LocalDate toDate
    );
}