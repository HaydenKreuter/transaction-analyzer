package com.hayden.analyzer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

public class AccountTest {

    // Happy path tests
    @Test
    void calculatesBalanceFromTransactions() {
        Instant time = Instant.parse("2026-01-01T00:00:00Z");
        List<Transaction> transactions = List.of(
            new Transaction("A", Transaction.Type.CREDIT, new BigDecimal("100.00"), time),
            new Transaction("A", Transaction.Type.DEBIT, new BigDecimal("30.00"), time)
        );

        var account = new Account("A");
        transactions.forEach(account::recordTransaction);

        assertThat(account.balance()).isEqualByComparingTo("70.00");
    }

    @Test
    void totalsCreditsAndDebitsSeparately() {
        Instant time = Instant.parse("2026-01-01T00:00:00Z");
        List<Transaction> transactions = List.of(
            new Transaction("A", Transaction.Type.CREDIT, new BigDecimal("100.00"), time),
            new Transaction("A", Transaction.Type.DEBIT, new BigDecimal("30.00"), time),
            new Transaction("A", Transaction.Type.CREDIT, new BigDecimal("20.25"), time),
            new Transaction("A", Transaction.Type.DEBIT, new BigDecimal("5.50"), time)
        );

        var account = new Account("A");
        transactions.forEach(account::recordTransaction);

        assertThat(account.totalCredits()).isEqualByComparingTo("120.25");
        assertThat(account.totalDebits()).isEqualByComparingTo("35.50");
        assertThat(account.balance()).isEqualByComparingTo("84.75");
        assertThat(account.transactionCount()).isEqualTo(4);
    }

    @Test
    void findsLargestTransactionAcrossCreditsAndDebits() {
        Instant time = Instant.parse("2026-01-01T00:00:00Z");
        List<Transaction> transactions = List.of(
            new Transaction("A", Transaction.Type.CREDIT, new BigDecimal("20.00"), time),
            new Transaction("A", Transaction.Type.DEBIT, new BigDecimal("70.00"), time),
            new Transaction("A", Transaction.Type.CREDIT, new BigDecimal("30.00"), time)
        );

        var account = new Account("A");
        transactions.forEach(account::recordTransaction);

        assertThat(account.largestTransaction()).isEqualByComparingTo("70.00");
    }

    @Test
    void updatesOverdrawnStatusAsBalanceChanges() {
        Instant time = Instant.parse("2026-01-01T00:00:00Z");
        var account = new Account("A");
        account.recordTransaction(new Transaction("A", Transaction.Type.CREDIT, new BigDecimal("25.00"), time));
        account.recordTransaction(new Transaction("A", Transaction.Type.DEBIT, new BigDecimal("40.00"), time));

        assertThat(account.balance()).isEqualByComparingTo("-15.00");
        assertThat(account.isOverdrawn()).isTrue();

        account.recordTransaction(new Transaction("A", Transaction.Type.CREDIT, new BigDecimal("15.00"), time));
        assertThat(account.balance()).isEqualByComparingTo("0.00");
        assertThat(account.isOverdrawn()).isFalse();

        account.recordTransaction(new Transaction("A", Transaction.Type.CREDIT, new BigDecimal("10.00"), time));
        assertThat(account.isOverdrawn()).isFalse();
    }

    @Test
    void summarizesAccountWithTransactions() {
        Instant time = Instant.parse("2026-01-01T00:00:00Z");
        List<Transaction> transactions = List.of(
            new Transaction("A", Transaction.Type.CREDIT, new BigDecimal("100.00"), time),
            new Transaction("A", Transaction.Type.DEBIT, new BigDecimal("150.00"), time),
            new Transaction("A", Transaction.Type.CREDIT, new BigDecimal("20.00"), time)
        );

        var account = new Account("A");
        transactions.forEach(account::recordTransaction);

        assertThat(account.toSummary()).isEqualTo(new AccountSummary(
            "A",
            new BigDecimal("120.00"),
            new BigDecimal("150.00"),
            new BigDecimal("-30.00"),
            new BigDecimal("150.00"),
            3,
            true
        ));
    }

    @Test
    void rejectsTransactionsForDifferentAccount() {
        Instant time = Instant.parse("2026-01-01T00:00:00Z");
        var account = new Account("A");
        var transaction = new Transaction("B", Transaction.Type.CREDIT, new BigDecimal("100.00"), time);

        assertThatThrownBy(() -> account.recordTransaction(transaction))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("transaction accountId must match accountId");
    }

    // Empty account tests
    @Test 
    void returnsZeroBalanceForAccountWithoutTransactions() {
        var account = new Account("A");

        assertThat(account.balance()).isEqualByComparingTo(BigDecimal.ZERO);
    }   
    @Test 
    void returnsZeroForLargestTransactionWhenNoTransactions() {
        var account = new Account("A");

        assertThat(account.largestTransaction()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void returnsZeroTransactionCountWhenNoTransactions() {
        var account = new Account("A");

        assertThat(account.transactionCount()).isZero();
    }

    @Test 
    void returnsZeroTotalCreditsWhenNoTransactions() {
        var account = new Account("A");

        assertThat(account.totalCredits()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void returnsZeroTotalDebitsWhenNoTransactions() {
        var account = new Account("A");

        assertThat(account.totalDebits()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test 
    void returnsFalseForOverdrawnWhenNoTransactions() {
        var account = new Account("A");

        assertThat(account.isOverdrawn()).isFalse();
    }

    @Test
    void returnsSummaryForAccountWithoutTransactions() {
        var account = new Account("A");

        assertThat(account.toSummary()).isEqualTo(new AccountSummary(
            "A",
            BigDecimal.ZERO,
            BigDecimal.ZERO,
            BigDecimal.ZERO,
            BigDecimal.ZERO,
            0,
            false
        ));
    }
}