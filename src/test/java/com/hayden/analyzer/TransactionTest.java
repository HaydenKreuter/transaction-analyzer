package com.hayden.analyzer;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class TransactionTest {
    @Test
    void createsTransactionWithProvidedValues() {
        Instant time = Instant.parse("2026-01-01T00:00:00Z");
        var transaction = new Transaction("A", Transaction.Type.CREDIT, new BigDecimal("100.00"), time);

        assertThat(transaction.accountId()).isEqualTo("A");
        assertThat(transaction.type()).isEqualTo(Transaction.Type.CREDIT);
        assertThat(transaction.amount()).isEqualByComparingTo("100.00");
        assertThat(transaction.timestamp()).isEqualTo(time);
    }

    @Test 
    void rejectsZeroAmount() {
        Instant time = Instant.parse("2026-01-01T00:00:00Z");

        assertThatThrownBy(() -> new Transaction("A", Transaction.Type.CREDIT, BigDecimal.ZERO, time))
            .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> new Transaction("A", Transaction.Type.DEBIT, BigDecimal.ZERO, time))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNegativeAmount() {
        Instant time = Instant.parse("2026-01-01T00:00:00Z");

        assertThatThrownBy(() -> new Transaction("A", Transaction.Type.CREDIT, new BigDecimal("-100.00"), time))
            .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> new Transaction("A", Transaction.Type.DEBIT, new BigDecimal("-100.00"), time))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test 
    void rejectsBlankAccountId() {
        Instant time = Instant.parse("2026-01-01T00:00:00Z");

        assertThatThrownBy(() -> new Transaction("", Transaction.Type.CREDIT, new BigDecimal("100.00"), time))
            .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> new Transaction(" ", Transaction.Type.CREDIT, new BigDecimal("100.00"), time))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNullAccountId() {
        Instant time = Instant.parse("2026-01-01T00:00:00Z");

        assertThatThrownBy(() -> new Transaction(null, Transaction.Type.CREDIT, new BigDecimal("100.00"), time))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNullType() {
        Instant time = Instant.parse("2026-01-01T00:00:00Z");

        assertThatThrownBy(() -> new Transaction("A", null, new BigDecimal("100.00"), time))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNullAmount() {
        Instant time = Instant.parse("2026-01-01T00:00:00Z");

        assertThatThrownBy(() -> new Transaction("A", Transaction.Type.CREDIT, null, time))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void allowsNullTimestamp() {
        var transaction = new Transaction("A", Transaction.Type.CREDIT, new BigDecimal("100.00"), null);

        assertThat(transaction.timestamp()).isNull();
    }

    @Test 
    void tryCreateReturnsEmptyForInvalidType() {
        Instant time = Instant.parse("2026-01-01T00:00:00Z");

        assertThat(Transaction.tryCreate("A", "INVALID", new BigDecimal("100.00"), time))
            .isEmpty();
    }

    @Test
    void tryCreateReturnsEmptyForNullType() {
        Instant time = Instant.parse("2026-01-01T00:00:00Z");

        assertThat(Transaction.tryCreate("A", null, new BigDecimal("100.00"), time))
            .isEmpty();
    }

    @Test
    void tryCreateReturnsTransactionForValidType() {
        Instant time = Instant.parse("2026-01-01T00:00:00Z");

        assertThat(Transaction.tryCreate("A", "CREDIT", new BigDecimal("100.00"), time))
            .contains(new Transaction("A", Transaction.Type.CREDIT, new BigDecimal("100.00"), time));
    }

    @Test
    void tryCreateAcceptsLowercaseType() {
        Instant time = Instant.parse("2026-01-01T00:00:00Z");

        assertThat(Transaction.tryCreate("A", "credit", new BigDecimal("100.00"), time))
            .contains(new Transaction("A", Transaction.Type.CREDIT, new BigDecimal("100.00"), time));
    }

    @Test
    void tryCreateAcceptsWhitespaceAroundType() {
        Instant time = Instant.parse("2026-01-01T00:00:00Z");

        assertThat(Transaction.tryCreate("A", " credit ", new BigDecimal("100.00"), time))
            .contains(new Transaction("A", Transaction.Type.CREDIT, new BigDecimal("100.00"), time));
    }

    @Test
    void tryCreateAcceptsLowercaseTypeInTurkishLocale() {
        Instant time = Instant.parse("2026-01-01T00:00:00Z");
        Locale original = Locale.getDefault();
        Locale.setDefault(Locale.forLanguageTag("tr-TR"));
        try {
            assertThat(Transaction.tryCreate("A", "credit", new BigDecimal("100.00"), time))
                .contains(new Transaction("A", Transaction.Type.CREDIT, new BigDecimal("100.00"), time));
        } finally {
            Locale.setDefault(original);
        }
    }

    @Test
    void tryCreateReturnsEmptyForNullAmount() {
        Instant time = Instant.parse("2026-01-01T00:00:00Z");

        assertThat(Transaction.tryCreate("A", "CREDIT", null, time))
            .isEmpty();
    }

    @Test
    void tryCreateAcceptsNullTimestamp() {
        assertThat(Transaction.tryCreate("A", "CREDIT", new BigDecimal("100.00"), null))
            .contains(new Transaction("A", Transaction.Type.CREDIT, new BigDecimal("100.00"), null));
    }
}
