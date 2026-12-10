
package com.jaehjunior.finance_ledger_service.controller;

import com.jaehjunior.finance_ledger_service.dto.JournalEntryRequest;
import com.jaehjunior.finance_ledger_service.dto.JournalEntryResponse;
import com.jaehjunior.finance_ledger_service.service.JournalEntryService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/journal-entries")
public class JournalEntryController {

    private final JournalEntryService journalEntryService;

    public JournalEntryController(
            JournalEntryService journalEntryService) {
        this.journalEntryService = journalEntryService;
    }

    @PostMapping
    public ResponseEntity<JournalEntryResponse> createJournalEntry(
            @RequestBody JournalEntryRequest request) {

        JournalEntryResponse entry =
                journalEntryService.createJournalEntry(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(entry);
    }

    @GetMapping
    public ResponseEntity<List<JournalEntryResponse>> getAllJournalEntries() {

        return ResponseEntity.ok(
                journalEntryService.getAllJournalEntries()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<JournalEntryResponse> getJournalEntryById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                journalEntryService.getJournalEntryById(id)
        );
    }

    @PostMapping("/{id}/post")
    public ResponseEntity<JournalEntryResponse> postJournalEntry(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                journalEntryService.postJournalEntry(id)
        );
    }
}