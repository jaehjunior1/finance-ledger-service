package com.jaehjunior.finance_ledger_service.controller;

import com.jaehjunior.finance_ledger_service.dto.DailyAccountBalanceResponse;
import com.jaehjunior.finance_ledger_service.dto.DailyBalanceGenerationResponse;
import com.jaehjunior.finance_ledger_service.service.DailyAccountBalanceService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/daily-balances")
public class DailyAccountBalanceController {

    private final DailyAccountBalanceService dailyBalanceService;

    public DailyAccountBalanceController(
            DailyAccountBalanceService dailyBalanceService) {

        this.dailyBalanceService = dailyBalanceService;
    }

    @PostMapping("/generate")
    public DailyBalanceGenerationResponse generateDailyBalances(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {

        return dailyBalanceService.generateDailyBalances(date);
    }

    @GetMapping
    public List<DailyAccountBalanceResponse> getBalancesByDate(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {

        return dailyBalanceService.getBalancesByDate(date);
    }

    @GetMapping("/history")
    public List<DailyAccountBalanceResponse> getBalanceHistory(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to) {

        return dailyBalanceService.getBalanceHistory(from, to);
    }
}