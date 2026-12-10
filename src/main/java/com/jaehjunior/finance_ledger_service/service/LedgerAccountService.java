
package com.jaehjunior.finance_ledger_service.service;

import com.jaehjunior.finance_ledger_service.dto.LedgerAccountRequest;
import com.jaehjunior.finance_ledger_service.dto.LedgerAccountResponse;
import com.jaehjunior.finance_ledger_service.entity.LedgerAccount;
import com.jaehjunior.finance_ledger_service.exception.ResourceNotFoundException;
import com.jaehjunior.finance_ledger_service.repository.LedgerAccountRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LedgerAccountService {

    private final LedgerAccountRepository ledgerAccountRepository;

    public LedgerAccountService(
            LedgerAccountRepository ledgerAccountRepository) {
        this.ledgerAccountRepository = ledgerAccountRepository;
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
