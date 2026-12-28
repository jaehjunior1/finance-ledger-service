package com.jaehjunior.finance_ledger_service.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "daily_account_balances",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_daily_balance_account_date",
            columnNames = {"ledger_account_id", "balance_date"}
        )
    }
)
public class DailyAccountBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ledger_account_id", nullable = false)
    private LedgerAccount ledgerAccount;

    @Column(name = "balance_date", nullable = false)
    private LocalDate balanceDate;

    @Column(name = "total_debits", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalDebits;

    @Column(name = "total_credits", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalCredits;

    @Column(name = "debit_balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal debitBalance;

    @Column(name = "credit_balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal creditBalance;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    protected DailyAccountBalance() {
    }

    public DailyAccountBalance(
            LedgerAccount ledgerAccount,
            LocalDate balanceDate,
            BigDecimal totalDebits,
            BigDecimal totalCredits,
            BigDecimal debitBalance,
            BigDecimal creditBalance) {

        this.ledgerAccount = ledgerAccount;
        this.balanceDate = balanceDate;
        this.totalDebits = totalDebits;
        this.totalCredits = totalCredits;
        this.debitBalance = debitBalance;
        this.creditBalance = creditBalance;
    }

    public Long getId() {
        return id;
    }

    public LedgerAccount getLedgerAccount() {
        return ledgerAccount;
    }

    public LocalDate getBalanceDate() {
        return balanceDate;
    }

    public BigDecimal getTotalDebits() {
        return totalDebits;
    }

    public BigDecimal getTotalCredits() {
        return totalCredits;
    }

    public BigDecimal getDebitBalance() {
        return debitBalance;
    }

    public BigDecimal getCreditBalance() {
        return creditBalance;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}