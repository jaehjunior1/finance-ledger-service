
package com.jaehjunior.finance_ledger_service.service;

import com.jaehjunior.finance_ledger_service.entity.JournalLine;
import com.jaehjunior.finance_ledger_service.repository.JournalLineRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JournalLineService {

    private final JournalLineRepository journalLineRepository;

    public JournalLineService(JournalLineRepository journalLineRepository) {
        this.journalLineRepository = journalLineRepository;
    }

    public List<JournalLine> getAllJournalLines() {
        return journalLineRepository.findAll();
    }

    public JournalLine getJournalLineById(Long id) {
        return journalLineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Journal line not found"));
    }
}
