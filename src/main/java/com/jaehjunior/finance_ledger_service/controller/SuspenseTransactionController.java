package com.jaehjunior.finance_ledger_service.controller;

import com.jaehjunior.finance_ledger_service.dto.ResolveSuspenseRequest;
import com.jaehjunior.finance_ledger_service.dto.SuspenseTransactionRequest;
import com.jaehjunior.finance_ledger_service.entity.SuspenseTransaction;
import com.jaehjunior.finance_ledger_service.service.SuspenseTransactionService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/suspense-transactions")
public class SuspenseTransactionController {

    private final SuspenseTransactionService suspenseService;

    public SuspenseTransactionController(
            SuspenseTransactionService suspenseService) {
        this.suspenseService = suspenseService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SuspenseTransaction recordPayment(
            @Valid @RequestBody SuspenseTransactionRequest request) {
        return suspenseService.recordUnidentifiedPayment(request);
    }

    @GetMapping
    public List<SuspenseTransaction> getAllTransactions() {
        return suspenseService.getAllTransactions();
    }

    @GetMapping("/{id}")
    public SuspenseTransaction getTransaction(@PathVariable Long id) {
        return suspenseService.getTransactionById(id);
    }

    @PostMapping("/{id}/resolve")
    public SuspenseTransaction resolveTransaction(
            @PathVariable Long id,
            @Valid @RequestBody ResolveSuspenseRequest request) {
        return suspenseService.resolveSuspenseTransaction(id, request);
    }
}