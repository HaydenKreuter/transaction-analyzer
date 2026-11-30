package com.hayden.analyzer;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class TransactionAnalyzerTest {
    private final TransactionAnalyzer analyzer = new TransactionAnalyzer();

    @Test
    void groupsTransactionsByAccount() {
        Instant time = Instant.parse("2026-01-01T00:00:00Z");
        List<Transaction> transactions = List.of(
            new Transaction("B", Transaction.Type.CREDIT, new BigDecimal("15.00"), time),
            new Transaction("A", Transaction.Type.CREDIT, new BigDecimal("100.00"), time),
            new Transaction("A", Transaction.Type.DEBIT, new BigDecimal("30.00"), time)
        );

        var summaries = analyzer.analyze(transactions).summaries();

        assertThat(summaries).extracting(AccountSummary::accountId).containsExactly("A", "B");
        assertThat(summaries.get(0).endingBalance()).isEqualByComparingTo("70.00");
        assertThat(summaries.get(0).transactionCount()).isEqualTo(2);
        assertThat(summaries.get(1).endingBalance()).isEqualByComparingTo("15.00");
    }

    @Test
    void returnsSummariesSortedByAccountId() {
        Instant time = Instant.parse("2026-01-01T00:00:00Z");
        List<Transaction> transactions = List.of(
            new Transaction("C", Transaction.Type.CREDIT, new BigDecimal("10.00"), time),
            new Transaction("B", Transaction.Type.CREDIT, new BigDecimal("30.00"), time),
            new Transaction("b", Transaction.Type.CREDIT, new BigDecimal("30.00"), time),
            new Transaction("a", Transaction.Type.CREDIT, new BigDecimal("20.00"), time),
            new Transaction("A", Transaction.Type.CREDIT, new BigDecimal("20.00"), time),
            new Transaction("1", Transaction.Type.CREDIT, new BigDecimal("10.00"), time),
            new Transaction("0", Transaction.Type.CREDIT, new BigDecimal("10.00"), time)
        );

        var summaries = analyzer.analyze(transactions).summaries();

        assertThat(summaries).extracting(AccountSummary::accountId)
            .containsExactly("0", "1", "A", "B", "C", "a", "b");
    }

    @Test
    void picksAccountWithHighestTotalDebitsAsTopSpender() {
        Instant time = Instant.parse("2026-01-01T00:00:00Z");
        List<Transaction> transactions = List.of(
            new Transaction("A", Transaction.Type.DEBIT, new BigDecimal("50.00"), time),
            new Transaction("B", Transaction.Type.DEBIT, new BigDecimal("40.00"), time),
            new Transaction("B", Transaction.Type.DEBIT, new BigDecimal("30.00"), time),
            new Transaction("C", Transaction.Type.CREDIT, new BigDecimal("500.00"), time)
        );

        assertThat(analyzer.analyze(transactions).topSpender()).isEqualTo("B");
    }

    @Test
    void breaksTopSpenderTieWithSmallerAccountId() {
        Instant time = Instant.parse("2026-01-01T00:00:00Z");
        List<Transaction> transactions = List.of(
            new Transaction("B", Transaction.Type.DEBIT, new BigDecimal("50.00"), time),
            new Transaction("A", Transaction.Type.DEBIT, new BigDecimal("20.00"), time),
            new Transaction("A", Transaction.Type.DEBIT, new BigDecimal("30.00"), time)
        );

        assertThat(analyzer.analyze(transactions).topSpender()).isEqualTo("A");
    }

    @Test
    void returnsNullTopSpenderWhenNoAccountHasDebits() {
        Instant time = Instant.parse("2026-01-01T00:00:00Z");
        List<Transaction> transactions = List.of(
            new Transaction("A", Transaction.Type.CREDIT, new BigDecimal("100.00"), time),
            new Transaction("B", Transaction.Type.CREDIT, new BigDecimal("50.00"), time)
        );

        assertThat(analyzer.analyze(transactions).topSpender()).isNull();
    }

    @Test
    void returnsNoSummariesAndNullTopSpenderForEmptyInput() {
        var result = analyzer.analyze(List.of());

        assertThat(result.summaries()).isEmpty();
        assertThat(result.topSpender()).isNull();
    }
}
