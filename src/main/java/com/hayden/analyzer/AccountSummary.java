package com.hayden.analyzer;

import java.math.BigDecimal;

public record AccountSummary(
    String accountId,
    BigDecimal totalCredits,
    BigDecimal totalDebits,
    BigDecimal endingBalance,
    BigDecimal largestTransaction,
    int transactionCount,
    boolean overdrawn
) {}