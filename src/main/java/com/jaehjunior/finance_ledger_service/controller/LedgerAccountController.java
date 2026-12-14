
package com.jaehjunior.finance_ledger_service.controller;

import com.jaehjunior.finance_ledger_service.dto.AccountBalanceResponse;
import com.jaehjunior.finance_ledger_service.dto.LedgerAccountRequest;
import com.jaehjunior.finance_ledger_service.dto.LedgerAccountResponse;

import com.jaehjunior.finance_ledger_service.service.LedgerAccountService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ledger-accounts")
public class LedgerAccountController {

    private final LedgerAccountService ledgerAccountService;

    public LedgerAccountController(
            LedgerAccountService ledgerAccountService) {

        this.ledgerAccountService = ledgerAccountService;
    }

    @PostMapping
    public ResponseEntity<LedgerAccountResponse> createAccount(
            @RequestBody LedgerAccountRequest request) {

        LedgerAccountResponse account =
                ledgerAccountService.createAccount(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(account);
    }

    @GetMapping
    public ResponseEntity<List<LedgerAccountResponse>> getAllAccounts() {

        return ResponseEntity.ok(
                ledgerAccountService.getAllAccounts()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<LedgerAccountResponse> getAccountById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                ledgerAccountService.getAccountById(id)
        );
    }

    @GetMapping("/{id}/balance")
    public ResponseEntity<AccountBalanceResponse> getAccountBalance(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                ledgerAccountService.getAccountBalance(id)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccount(
            @PathVariable Long id) {

        ledgerAccountService.deleteAccount(id);

        return ResponseEntity.noContent().build();
    }
}
