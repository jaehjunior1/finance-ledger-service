package com.jaehjunior.finance_ledger_service.service;

import com.jaehjunior.finance_ledger_service.dto.DailyAccountBalanceResponse;
import com.jaehjunior.finance_ledger_service.dto.DailyBalanceGenerationResponse;
import com.jaehjunior.finance_ledger_service.dto.TrialBalanceAccountResponse;
import com.jaehjunior.finance_ledger_service.dto.TrialBalanceResponse;
import com.jaehjunior.finance_ledger_service.entity.DailyAccountBalance;
import com.jaehjunior.finance_ledger_service.entity.LedgerAccount;
import com.jaehjunior.finance_ledger_service.repository.DailyAccountBalanceRepository;
import com.jaehjunior.finance_ledger_service.repository.LedgerAccountRepository;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DailyAccountBalanceService {

    private static final ZoneId LAGOS_ZONE =
            ZoneId.of("Africa/Lagos");

    private final DailyAccountBalanceRepository dailyBalanceRepository;
    private final LedgerAccountRepository ledgerAccountRepository;
    private final TrialBalanceService trialBalanceService;

    public DailyAccountBalanceService(
            DailyAccountBalanceRepository dailyBalanceRepository,
            LedgerAccountRepository ledgerAccountRepository,
            TrialBalanceService trialBalanceService) {

        this.dailyBalanceRepository = dailyBalanceRepository;
        this.ledgerAccountRepository = ledgerAccountRepository;
        this.trialBalanceService = trialBalanceService;
    }

    @Scheduled(cron = "0 5 0 * * *", zone = "Africa/Lagos")
    public void scheduledDailyBalanceGeneration() {

        LocalDate previousDay =
                LocalDate.now(LAGOS_ZONE).minusDays(1);

        generateDailyBalances(previousDay);
    }

    @Transactional
    public DailyBalanceGenerationResponse generateDailyBalances(
            LocalDate balanceDate) {

        TrialBalanceResponse trialBalance =
                trialBalanceService.generateTrialBalance(balanceDate);

        List<LedgerAccount> ledgerAccounts =
                ledgerAccountRepository.findAll();

        Map<Long, LedgerAccount> accountMap =
                ledgerAccounts.stream().collect(
                        Collectors.toMap(
                                LedgerAccount::getId,
                                Function.identity()
                        )
                );

        List<DailyAccountBalance> existingBalances =
                dailyBalanceRepository.findByBalanceDate(balanceDate);

        Set<Long> existingAccountIds = new HashSet<>();

        for (DailyAccountBalance existing : existingBalances) {
            existingAccountIds.add(
                    existing.getLedgerAccount().getId()
            );
        }

        List<DailyAccountBalance> newBalances =
                new java.util.ArrayList<>();

        int skippedCount = 0;

        for (TrialBalanceAccountResponse account :
                trialBalance.getAccounts()) {

            if (existingAccountIds.contains(account.getAccountId())) {
                skippedCount++;
                continue;
            }

            LedgerAccount ledgerAccount =
                    accountMap.get(account.getAccountId());

            if (ledgerAccount == null) {
                throw new IllegalStateException(
                        "Ledger account not found: "
                                + account.getAccountId()
                );
            }

            newBalances.add(
                    new DailyAccountBalance(
                            ledgerAccount,
                            balanceDate,
                            account.getTotalDebits(),
                            account.getTotalCredits(),
                            account.getDebitBalance(),
                            account.getCreditBalance()
                    )
            );
        }

        dailyBalanceRepository.saveAll(newBalances);

        return new DailyBalanceGenerationResponse(
                balanceDate,
                newBalances.size(),
                skippedCount
        );
    }

    @Transactional(readOnly = true)
    public List<DailyAccountBalanceResponse> getBalancesByDate(
            LocalDate balanceDate) {

        return dailyBalanceRepository
                .findByBalanceDateOrderByLedgerAccount_AccountCode(
                        balanceDate
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DailyAccountBalanceResponse> getBalanceHistory(
            LocalDate fromDate,
            LocalDate toDate) {

        if (fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException(
                    "From date cannot be after to date"
            );
        }

        return dailyBalanceRepository
                .findByBalanceDateBetweenOrderByBalanceDateAscLedgerAccount_AccountCode(
                        fromDate,
                        toDate
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private DailyAccountBalanceResponse toResponse(
            DailyAccountBalance balance) {

        LedgerAccount account = balance.getLedgerAccount();

        return new DailyAccountBalanceResponse(
                account.getId(),
                account.getAccountCode(),
                account.getAccountName(),
                account.getAccountType(),
                balance.getBalanceDate(),
                balance.getTotalDebits(),
                balance.getTotalCredits(),
                balance.getDebitBalance(),
                balance.getCreditBalance()
        );
    }
}