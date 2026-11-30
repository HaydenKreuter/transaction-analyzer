package com.hayden.analyzer;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Account {
    private final String accountId;
    private final List<Transaction> transactionLedger = new ArrayList<>();

    public Account(String accountId) {
        if (accountId == null || accountId.isBlank()) {
            throw new IllegalArgumentException("accountId must not be null or blank");
        }   
        this.accountId = accountId;
    }

    public void recordTransaction(Transaction transaction) {
        if (!transaction.accountId().equals(accountId)) {
            throw new IllegalArgumentException("transaction accountId must match accountId");   
        }

        transactionLedger.add(transaction);
    }

    public BigDecimal totalCredits() {
        return sum(Transaction.Type.CREDIT);
    }

    public BigDecimal totalDebits() {
        return sum(Transaction.Type.DEBIT);
    }

    public BigDecimal balance() {
        return totalCredits().subtract(totalDebits());
    }

    public BigDecimal largestTransaction() {
        BigDecimal largest = BigDecimal.ZERO;
        for (Transaction transaction : transactionLedger) {
            if (transaction.amount().compareTo(largest) > 0) {
                largest = transaction.amount();
            }
        }
        return largest;
    }

    public int transactionCount() {
        return transactionLedger.size();
    }

    public boolean isOverdrawn() {
        return balance().compareTo(BigDecimal.ZERO) < 0;
    }

    public AccountSummary toSummary() {
        return new AccountSummary(
            accountId,
            totalCredits(),
            totalDebits(),
            balance(),
            largestTransaction(),
            transactionCount(),
            isOverdrawn()
        );
    }

    private BigDecimal sum(Transaction.Type type) {
        BigDecimal total = BigDecimal.ZERO;
        for (Transaction transaction : transactionLedger) {
            if (transaction.type() == type) {
                total = total.add(transaction.amount());
            }
        }
        return total;
    }
}
