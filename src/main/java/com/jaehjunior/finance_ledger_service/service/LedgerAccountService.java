
package com.jaehjunior.finance_ledger_service.service;

import com.jaehjunior.finance_ledger_service.entity.LedgerAccount;
import com.jaehjunior.finance_ledger_service.repository.LedgerAccountRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LedgerAccountService {

    private final LedgerAccountRepository ledgerAccountRepository;

    public LedgerAccountService(LedgerAccountRepository ledgerAccountRepository) {
        this.ledgerAccountRepository = ledgerAccountRepository;
    }

    public LedgerAccount createAccount(LedgerAccount account) {
        return ledgerAccountRepository.save(account);
    }

    public List<LedgerAccount> getAllAccounts() {
        return ledgerAccountRepository.findAll();
    }

    public LedgerAccount getAccountById(Long id) {
        return ledgerAccountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));
    }

    public void deleteAccount(Long id) {
        ledgerAccountRepository.deleteById(id);
    }
}
