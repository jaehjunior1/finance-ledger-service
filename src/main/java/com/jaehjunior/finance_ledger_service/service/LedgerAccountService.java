
package com.jaehjunior.finance_ledger_service.service;

import com.jaehjunior.finance_ledger_service.dto.AccountBalanceResponse;
import com.jaehjunior.finance_ledger_service.dto.LedgerAccountRequest;
import com.jaehjunior.finance_ledger_service.dto.LedgerAccountResponse;

import com.jaehjunior.finance_ledger_service.entity.AccountType;
import com.jaehjunior.finance_ledger_service.entity.LedgerAccount;

import com.jaehjunior.finance_ledger_service.exception.ResourceNotFoundException;

import com.jaehjunior.finance_ledger_service.repository.JournalLineRepository;
import com.jaehjunior.finance_ledger_service.repository.LedgerAccountRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class LedgerAccountService {

    private final LedgerAccountRepository ledgerAccountRepository;
    private final JournalLineRepository journalLineRepository;

    public LedgerAccountService(
            LedgerAccountRepository ledgerAccountRepository,
            JournalLineRepository journalLineRepository) {

        this.ledgerAccountRepository = ledgerAccountRepository;
        this.journalLineRepository = journalLineRepository;
    }

    @Transactional
    public LedgerAccountResponse createAccount(LedgerAccountRequest request) {

        LedgerAccount account = new LedgerAccount(
                request.getAccountCode(),
                request.getAccountName(),
                request.getAccountType()
        );

        LedgerAccount savedAccount =
                ledgerAccountRepository.saveAndFlush(account);

        return getAccountById(savedAccount.getId());
    }

    @Transactional(readOnly = true)
    public List<LedgerAccountResponse> getAllAccounts() {

        return ledgerAccountRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LedgerAccountResponse getAccountById(Long id) {

        LedgerAccount account = ledgerAccountRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Ledger account not found with ID: " + id
                        )
                );

        return convertToResponse(account);
    }

    @Transactional(readOnly = true)
    public AccountBalanceResponse getAccountBalance(Long id) {

        LedgerAccount account = ledgerAccountRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Ledger account not found with ID: " + id
                        )
                );

        BigDecimal totalDebits =
                journalLineRepository.calculateTotalDebits(id);

        BigDecimal totalCredits =
                journalLineRepository.calculateTotalCredits(id);

        BigDecimal balance;

        if (account.getAccountType() == AccountType.ASSET
                || account.getAccountType() == AccountType.EXPENSE) {

            balance = totalDebits.subtract(totalCredits);

        } else {

            balance = totalCredits.subtract(totalDebits);
        }

        return new AccountBalanceResponse(
                account.getId(),
                account.getAccountCode(),
                account.getAccountName(),
                account.getAccountType(),
                totalDebits,
                totalCredits,
                balance
        );
    }

    @Transactional
    public void deleteAccount(Long id) {

        LedgerAccount account = ledgerAccountRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Ledger account not found with ID: " + id
                        )
                );

        ledgerAccountRepository.delete(account);
    }

    private LedgerAccountResponse convertToResponse(
            LedgerAccount account) {

        return new LedgerAccountResponse(
                account.getId(),
                account.getAccountCode(),
                account.getAccountName(),
                account.getAccountType(),
                account.getCreatedAt()
        );
    }
}
