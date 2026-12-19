package com.jaehjunior.finance_ledger_service.service;

import com.jaehjunior.finance_ledger_service.dto.ReconciliationItemResponse;
import com.jaehjunior.finance_ledger_service.dto.ReconciliationResponse;

import com.jaehjunior.finance_ledger_service.entity.Payment;
import com.jaehjunior.finance_ledger_service.entity.ReconciliationBatch;
import com.jaehjunior.finance_ledger_service.entity.ReconciliationItem;
import com.jaehjunior.finance_ledger_service.entity.ReconciliationStatus;

import com.jaehjunior.finance_ledger_service.exception.ResourceNotFoundException;

import com.jaehjunior.finance_ledger_service.repository.PaymentRepository;
import com.jaehjunior.finance_ledger_service.repository.ReconciliationBatchRepository;
import com.jaehjunior.finance_ledger_service.repository.ReconciliationItemRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;

import java.math.BigDecimal;

import java.nio.charset.StandardCharsets;

import java.time.LocalDate;

import java.time.format.DateTimeParseException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
public class ReconciliationService {

    private final PaymentRepository paymentRepository;
    private final ReconciliationBatchRepository batchRepository;
    private final ReconciliationItemRepository itemRepository;

    public ReconciliationService(
            PaymentRepository paymentRepository,
            ReconciliationBatchRepository batchRepository,
            ReconciliationItemRepository itemRepository) {

        this.paymentRepository = paymentRepository;
        this.batchRepository = batchRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional
    public ReconciliationResponse uploadStatement(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please upload a non-empty CSV file."
            );
        }

        String fileName = getSafeFileName(file.getOriginalFilename());

        if (!fileName.toLowerCase().endsWith(".csv")) {
            throw new IllegalArgumentException(
                    "Only CSV files are supported."
            );
        }

        List<StatementTransaction> transactions =
                parseCsv(file);

        if (transactions.isEmpty()) {
            throw new IllegalArgumentException(
                    "The CSV file contains no transactions."
            );
        }

        LocalDate dateFrom = transactions.stream()
                .map(StatementTransaction::transactionDate)
                .min(LocalDate::compareTo)
                .orElseThrow();

        LocalDate dateTo = transactions.stream()
                .map(StatementTransaction::transactionDate)
                .max(LocalDate::compareTo)
                .orElseThrow();

        ReconciliationBatch batch = new ReconciliationBatch();

        batch.setFileName(fileName);
        batch.setDateFrom(dateFrom);
        batch.setDateTo(dateTo);
        batch.setImportedTransactionCount(transactions.size());

        batch = batchRepository.saveAndFlush(batch);

        List<ReconciliationItem> items = new ArrayList<>();

        Set<String> seenReferences = new HashSet<>();
        Set<String> statementReferences = new LinkedHashSet<>();

        int matchedCount = 0;
        int unmatchedCount = 0;
        int amountMismatchCount = 0;
        int duplicateCount = 0;
        int missingInStatementCount = 0;

        for (StatementTransaction transaction : transactions) {

            String reference = transaction.paymentReference();

            statementReferences.add(reference);

            Optional<Payment> paymentOptional =
                    paymentRepository.findByPaymentReference(reference);

            ReconciliationItem item = new ReconciliationItem();

            item.setBatch(batch);
            item.setStatementReference(reference);
            item.setStatementAmount(transaction.amount());
            item.setTransactionDate(transaction.transactionDate());

            if (!seenReferences.add(reference)) {

                item.setStatus(ReconciliationStatus.DUPLICATE);

                item.setInternalPayment(paymentOptional.orElse(null));

                item.setMessage(
                        "This transaction reference appears more than once "
                                + "in the uploaded statement."
                );

                duplicateCount++;

            } else if (paymentOptional.isEmpty()) {

                item.setStatus(ReconciliationStatus.UNMATCHED);

                item.setMessage(
                        "No internal payment was found for this reference."
                );

                unmatchedCount++;

            } else {

                Payment payment = paymentOptional.get();

                item.setInternalPayment(payment);

                if (payment.getAmount().compareTo(transaction.amount()) == 0) {

                    item.setStatus(ReconciliationStatus.MATCHED);

                    item.setMessage(
                            "Statement transaction matches the internal payment."
                    );

                    matchedCount++;

                } else {

                    item.setStatus(ReconciliationStatus.AMOUNT_MISMATCH);

                    item.setMessage(
                            "Statement amount does not match the internal "
                                    + "payment amount."
                    );

                    amountMismatchCount++;
                }
            }

            items.add(item);
        }

        /*
         * Find internal payments whose payment dates fall inside
         * the imported statement date range but whose references
         * do not appear anywhere in the statement.
         */
        List<Payment> internalPayments =
                paymentRepository.findAllByPaymentDateBetween(
                        dateFrom,
                        dateTo
                );

        for (Payment payment : internalPayments) {

            if (!statementReferences.contains(
                    payment.getPaymentReference())) {

                ReconciliationItem item = new ReconciliationItem();

                item.setBatch(batch);
                item.setTransactionDate(payment.getPaymentDate());
                item.setStatus(
                        ReconciliationStatus.MISSING_IN_STATEMENT
                );
                item.setInternalPayment(payment);

                item.setMessage(
                        "Internal payment was not found in the uploaded "
                                + "bank or gateway statement."
                );

                items.add(item);

                missingInStatementCount++;
            }
        }

        itemRepository.saveAll(items);

        batch.setMatchedCount(matchedCount);
        batch.setUnmatchedCount(unmatchedCount);
        batch.setAmountMismatchCount(amountMismatchCount);
        batch.setDuplicateCount(duplicateCount);
        batch.setMissingInStatementCount(missingInStatementCount);

        ReconciliationBatch savedBatch =
                batchRepository.save(batch);

        return convertToResponse(savedBatch);
    }

    @Transactional(readOnly = true)
    public List<ReconciliationResponse> getAllBatches() {

        return batchRepository.findAllByOrderByUploadedAtDesc()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReconciliationResponse getBatchById(Long id) {

        ReconciliationBatch batch = batchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reconciliation batch not found with ID: " + id
                ));

        return convertToResponse(batch);
    }

    @Transactional(readOnly = true)
    public List<ReconciliationItemResponse> getBatchItems(Long batchId) {

        if (!batchRepository.existsById(batchId)) {
            throw new ResourceNotFoundException(
                    "Reconciliation batch not found with ID: " + batchId
            );
        }

        return itemRepository
                .findAllByBatch_IdOrderByIdAsc(batchId)
                .stream()
                .map(this::convertToItemResponse)
                .toList();
    }

    private List<StatementTransaction> parseCsv(MultipartFile file) {

        List<StatementTransaction> transactions = new ArrayList<>();

        try {
            String content = new String(
                    file.getBytes(),
                    StandardCharsets.UTF_8
            );

            if (content.startsWith("\uFEFF")) {
                content = content.substring(1);
            }

            try (BufferedReader reader =
                         new BufferedReader(new StringReader(content))) {

                String headerLine = reader.readLine();

                if (headerLine == null || headerLine.isBlank()) {
                    throw new IllegalArgumentException(
                            "CSV header is missing."
                    );
                }

                List<String> headers = parseCsvLine(headerLine);

                Map<String, Integer> headerIndexes = new HashMap<>();

                for (int i = 0; i < headers.size(); i++) {

                    String header = headers.get(i)
                            .trim()
                            .toLowerCase();

                    headerIndexes.put(header, i);
                }

                if (!headerIndexes.containsKey("paymentreference")
                        || !headerIndexes.containsKey("amount")
                        || !headerIndexes.containsKey("transactiondate")) {

                    throw new IllegalArgumentException(
                            "CSV must contain these columns: "
                                    + "paymentReference, amount, transactionDate."
                    );
                }

                String line;
                int lineNumber = 1;

                while ((line = reader.readLine()) != null) {

                    lineNumber++;

                    if (line.isBlank()) {
                        continue;
                    }

                    try {
                        List<String> values = parseCsvLine(line);

                        String reference = getColumnValue(
                                values,
                                headerIndexes,
                                "paymentreference"
                        ).trim();

                        String amountValue = getColumnValue(
                                values,
                                headerIndexes,
                                "amount"
                        ).trim();

                        String dateValue = getColumnValue(
                                values,
                                headerIndexes,
                                "transactiondate"
                        ).trim();

                        if (reference.isBlank()) {
                            throw new IllegalArgumentException(
                                    "Payment reference is required."
                            );
                        }

                        if (reference.length() > 80) {
                            throw new IllegalArgumentException(
                                    "Payment reference cannot exceed 80 characters."
                            );
                        }

                        BigDecimal amount =
                                new BigDecimal(amountValue);

                        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                            throw new IllegalArgumentException(
                                    "Transaction amount must be greater than zero."
                            );
                        }

                        if (amount.scale() > 2) {
                            throw new IllegalArgumentException(
                                    "Transaction amount cannot have more "
                                            + "than two decimal places."
                            );
                        }

                        LocalDate transactionDate =
                                LocalDate.parse(dateValue);

                        transactions.add(
                                new StatementTransaction(
                                        reference,
                                        amount,
                                        transactionDate
                                )
                        );

                    } catch (NumberFormatException
                             | DateTimeParseException ex) {

                        throw new IllegalArgumentException(
                                "Invalid amount or transaction date on CSV line "
                                        + lineNumber + "."
                        );

                    } catch (IllegalArgumentException ex) {

                        throw new IllegalArgumentException(
                                "CSV line " + lineNumber + ": "
                                        + ex.getMessage()
                        );
                    }
                }
            }

        } catch (IOException ex) {

            throw new IllegalArgumentException(
                    "Unable to read the uploaded CSV file."
            );
        }

        return transactions;
    }

    private String getColumnValue(
            List<String> values,
            Map<String, Integer> indexes,
            String columnName) {

        int index = indexes.get(columnName);

        if (index >= values.size()) {
            throw new IllegalArgumentException(
                    "Missing value for column: " + columnName
            );
        }

        return values.get(index);
    }

    /*
     * Handles quoted CSV values, commas inside quotes,
     * and escaped double quotes.
     *
     * Each transaction must occupy one physical CSV line.
     */
    private List<String> parseCsvLine(String line) {

        List<String> values = new ArrayList<>();

        StringBuilder currentValue = new StringBuilder();

        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {

            char character = line.charAt(i);

            if (character == '"') {

                if (insideQuotes
                        && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {

                    currentValue.append('"');
                    i++;

                } else {

                    insideQuotes = !insideQuotes;
                }

            } else if (character == ',' && !insideQuotes) {

                values.add(currentValue.toString());
                currentValue.setLength(0);

            } else {

                currentValue.append(character);
            }
        }

        if (insideQuotes) {
            throw new IllegalArgumentException(
                    "CSV contains an unclosed quotation mark."
            );
        }

        values.add(currentValue.toString());

        return values;
    }

    private String getSafeFileName(String originalFileName) {

        if (originalFileName == null
                || originalFileName.isBlank()) {

            return "uploaded-statement.csv";
        }

        String normalized = originalFileName.replace("\\", "/");

        return normalized.substring(
                normalized.lastIndexOf('/') + 1
        );
    }

    private ReconciliationResponse convertToResponse(
            ReconciliationBatch batch) {

        return new ReconciliationResponse(
                batch.getId(),
                batch.getFileName(),
                batch.getDateFrom(),
                batch.getDateTo(),
                batch.getImportedTransactionCount(),
                batch.getMatchedCount(),
                batch.getUnmatchedCount(),
                batch.getAmountMismatchCount(),
                batch.getDuplicateCount(),
                batch.getMissingInStatementCount(),
                batch.getUploadedAt()
        );
    }

    private ReconciliationItemResponse convertToItemResponse(
            ReconciliationItem item) {

        Payment payment = item.getInternalPayment();

        return new ReconciliationItemResponse(
                item.getId(),
                item.getStatementReference(),
                item.getStatementAmount(),
                item.getTransactionDate(),
                item.getStatus(),
                payment != null ? payment.getId() : null,
                payment != null ? payment.getPaymentReference() : null,
                payment != null ? payment.getAmount() : null,
                item.getMessage()
        );
    }

    private record StatementTransaction(
            String paymentReference,
            BigDecimal amount,
            LocalDate transactionDate) {
    }
}