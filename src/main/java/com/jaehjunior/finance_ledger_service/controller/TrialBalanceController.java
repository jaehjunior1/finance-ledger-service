package com.jaehjunior.finance_ledger_service.controller;

import com.jaehjunior.finance_ledger_service.dto.TrialBalanceResponse;
import com.jaehjunior.finance_ledger_service.service.TrialBalanceService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
public class TrialBalanceController {

    private final TrialBalanceService trialBalanceService;

    public TrialBalanceController(
            TrialBalanceService trialBalanceService) {

        this.trialBalanceService = trialBalanceService;
    }

    @GetMapping("/trial-balance")
    public ResponseEntity<TrialBalanceResponse> getTrialBalance(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate asOfDate) {

        return ResponseEntity.ok(
                trialBalanceService.generateTrialBalance(asOfDate)
        );
    }
}