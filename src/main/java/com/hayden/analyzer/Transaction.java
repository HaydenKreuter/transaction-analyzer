package com.hayden.analyzer;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Locale;
import java.util.Optional;

public record Transaction(String accountId, Type type, BigDecimal amount, Instant timestamp) {
    public enum Type { CREDIT, DEBIT }

    public Transaction {
        if (accountId == null || accountId.isBlank()) throw new IllegalArgumentException("accountId is required");
        if (type == null) throw new IllegalArgumentException("type is required");
        if (amount == null || amount.signum() <= 0) throw new IllegalArgumentException("amount must be positive");
    }

    public static Optional<Transaction> tryCreate(String accountId, String type, BigDecimal amount, Instant timestamp) {
        if (type == null) return Optional.empty();
        String cleanType = type.trim().toUpperCase(Locale.ROOT);
        try {
            return Optional.of(new Transaction(
                accountId,
                Type.valueOf(cleanType),
                amount,
                timestamp));
        } catch (IllegalArgumentException e) {
            return Optional.empty(); 
        }
    }
}
