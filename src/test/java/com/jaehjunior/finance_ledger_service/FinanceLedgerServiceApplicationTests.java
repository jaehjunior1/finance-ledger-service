
package com.jaehjunior.finance_ledger_service;

import com.jaehjunior.finance_ledger_service.dto.JournalEntryRequest;
import com.jaehjunior.finance_ledger_service.dto.JournalLineRequest;
import com.jaehjunior.finance_ledger_service.service.JournalEntryService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FinanceLedgerServiceApplicationTests {

    private JournalEntryService journalEntryService;

    @BeforeEach
    void setUp() {
        journalEntryService = new JournalEntryService(
                null,
                null,
                null
        );
    }

    private JournalEntryRequest createRequest(
            List<JournalLineRequest> lines) {

        return new JournalEntryRequest(
                "TEST-001",
                "Journal validation test",
                LocalDate.of(2026, 12, 31),
                lines
        );
    }

    @Test
    void shouldAcceptBalancedJournalEntry() {

        JournalEntryRequest request = createRequest(List.of(
                new JournalLineRequest(
                        1L, new BigDecimal("1000.00"), BigDecimal.ZERO),
                new JournalLineRequest(
                        2L, BigDecimal.ZERO, new BigDecimal("1000.00"))
        ));

        assertDoesNotThrow(
                () -> journalEntryService.validateJournalEntry(request)
        );
    }

    @Test
    void shouldRejectUnbalancedJournalEntry() {

        JournalEntryRequest request = createRequest(List.of(
                new JournalLineRequest(
                        1L, new BigDecimal("1000.00"), BigDecimal.ZERO),
                new JournalLineRequest(
                        2L, BigDecimal.ZERO, new BigDecimal("900.00"))
        ));

        assertThrows(
                IllegalArgumentException.class,
                () -> journalEntryService.validateJournalEntry(request)
        );
    }

    @Test
    void shouldRejectJournalWithLessThanTwoLines() {

        JournalEntryRequest request = createRequest(List.of(
                new JournalLineRequest(
                        1L, new BigDecimal("1000.00"), BigDecimal.ZERO)
        ));

        assertThrows(
                IllegalArgumentException.class,
                () -> journalEntryService.validateJournalEntry(request)
        );
    }

    @Test
    void shouldRejectNegativeAmounts() {

        JournalEntryRequest request = createRequest(List.of(
                new JournalLineRequest(
                        1L, new BigDecimal("-100.00"), BigDecimal.ZERO),
                new JournalLineRequest(
                        2L, BigDecimal.ZERO, new BigDecimal("-100.00"))
        ));

        assertThrows(
                IllegalArgumentException.class,
                () -> journalEntryService.validateJournalEntry(request)
        );
    }

    @Test
    void shouldRejectLineWithBothDebitAndCredit() {

        JournalEntryRequest request = createRequest(List.of(
                new JournalLineRequest(
                        1L, new BigDecimal("100.00"),
                        new BigDecimal("100.00")),
                new JournalLineRequest(
                        2L, BigDecimal.ZERO, BigDecimal.ZERO)
        ));

        assertThrows(
                IllegalArgumentException.class,
                () -> journalEntryService.validateJournalEntry(request)
        );
    }
}
