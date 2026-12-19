package com.jaehjunior.finance_ledger_service.controller;

import com.jaehjunior.finance_ledger_service.dto.ReconciliationItemResponse;
import com.jaehjunior.finance_ledger_service.dto.ReconciliationResponse;
import com.jaehjunior.finance_ledger_service.service.ReconciliationService;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/reconciliation")
public class ReconciliationController {

    private final ReconciliationService reconciliationService;

    public ReconciliationController(
            ReconciliationService reconciliationService) {

        this.reconciliationService = reconciliationService;
    }

    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<ReconciliationResponse> uploadStatement(
            @RequestParam("file") MultipartFile file) {

        ReconciliationResponse response =
                reconciliationService.uploadStatement(file);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<ReconciliationResponse>> getAllBatches() {

        return ResponseEntity.ok(
                reconciliationService.getAllBatches()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReconciliationResponse> getBatchById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                reconciliationService.getBatchById(id)
        );
    }

    @GetMapping("/{id}/items")
    public ResponseEntity<List<ReconciliationItemResponse>> getBatchItems(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                reconciliationService.getBatchItems(id)
        );
    }
}