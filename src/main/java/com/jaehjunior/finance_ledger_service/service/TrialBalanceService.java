package com.jaehjunior.finance_ledger_service.service;

import com.jaehjunior.finance_ledger_service.dto.TrialBalanceAccountResponse;
import com.jaehjunior.finance_ledger_service.dto.TrialBalanceResponse;

import com.jaehjunior.finance_ledger_service.entity.AccountType;
import com.jaehjunior.finance_ledger_service.entity.LedgerAccount;

import com.jaehjunior.finance_ledger_service.repository.AccountTotalsProjection;
import com.jaehjunior.finance_ledger_service.repository.JournalLineRepository;
import com.jaehjunior.finance_ledger_service.repository.LedgerAccountRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TrialBalanceService {

    private final LedgerAccountRepository ledgerAccountRepository;
    private final JournalLineRepository journalLineRepository;

    public TrialBalanceService(
            LedgerAccountRepository ledgerAccountRepository,
            JournalLineRepository journalLineRepository) {

        this.ledgerAccountRepository = ledgerAccountRepository;
        this.journalLineRepository = journalLineRepository;
    }

    @Transactional(readOnly = true)
    public TrialBalanceResponse generateTrialBalance(LocalDate asOfDate) {

        List<AccountTotalsProjection> accountTotals =
                journalLineRepository.calculateAccountTotalsAsOfDate(asOfDate);

        Map<Long, AccountTotalsProjection> totalsMap = new HashMap<>();

        for (AccountTotalsProjection totals : accountTotals) {
            totalsMap.put(totals.getAccountId(), totals);
        }

        List<LedgerAccount> ledgerAccounts =
                ledgerAccountRepository.findAll()
                        .stream()
                        .sorted(Comparator.comparing(
                                LedgerAccount::getAccountCode
                        ))
                        .toList();

        List<TrialBalanceAccountResponse> accountResponses =
                new java.util.ArrayList<>();

        BigDecimal totalDebitBalances = BigDecimal.ZERO;
        BigDecimal totalCreditBalances = BigDecimal.ZERO;

        for (LedgerAccount account : ledgerAccounts) {

            AccountTotalsProjection totals =
                    totalsMap.get(account.getId());

            BigDecimal totalDebits = totals == null
                    ? BigDecimal.ZERO
                    : totals.getTotalDebits();

            BigDecimal totalCredits = totals == null
                    ? BigDecimal.ZERO
                    : totals.getTotalCredits();

            BigDecimal debitBalance = BigDecimal.ZERO;
            BigDecimal creditBalance = BigDecimal.ZERO;

            BigDecimal netBalance;

            if (account.getAccountType() == AccountType.ASSET
                    || account.getAccountType() == AccountType.EXPENSE) {

                netBalance = totalDebits.subtract(totalCredits);

            } else {

                netBalance = totalCredits.subtract(totalDebits);
            }

            if (netBalance.signum() >= 0) {

                if (account.getAccountType() == AccountType.ASSET
                        || account.getAccountType() == AccountType.EXPENSE) {

                    debitBalance = netBalance;

                } else {

                    creditBalance = netBalance;
                }

            } else {

                if (account.getAccountType() == AccountType.ASSET
                        || account.getAccountType() == AccountType.EXPENSE) {

                    creditBalance = netBalance.abs();

                } else {

                    debitBalance = netBalance.abs();
                }
            }

            totalDebitBalances =
                    totalDebitBalances.add(debitBalance);

            totalCreditBalances =
                    totalCreditBalances.add(creditBalance);

            accountResponses.add(
                    new TrialBalanceAccountResponse(
                            account.getId(),
                            account.getAccountCode(),
                            account.getAccountName(),
                            account.getAccountType(),
                            totalDebits,
                            totalCredits,
                            debitBalance,
                            creditBalance
                    )
            );
        }

        BigDecimal difference = totalDebitBalances
                .subtract(totalCreditBalances)
                .abs();

        boolean balanced = difference.compareTo(BigDecimal.ZERO) == 0;

        return new TrialBalanceResponse(
                asOfDate,
                accountResponses,
                totalDebitBalances,
                totalCreditBalances,
                difference,
                balanced
        );
    }
}