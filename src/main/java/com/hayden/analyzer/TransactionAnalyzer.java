package com.hayden.analyzer;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

public class TransactionAnalyzer {
    public AnalysisResult analyze(List<Transaction> transactions) {
        SortedMap<String, Account> accounts = groupByAccount(transactions);

        List<AccountSummary> summaries = new ArrayList<>();
        for (Account account : accounts.values()) {
            summaries.add(account.toSummary());
        }

        return new AnalysisResult(summaries, topSpender(summaries));
    }

    private SortedMap<String, Account> groupByAccount(List<Transaction> transactions) {
        SortedMap<String, Account> accounts = new TreeMap<>();

        for (Transaction transaction : transactions) {
            String accountId = transaction.accountId();
            Account account = accounts.computeIfAbsent(accountId, id -> new Account(id));
            account.recordTransaction(transaction);
        }

        return accounts;
    }

    private String topSpender(List<AccountSummary> summaries) {
        String topSpender = null;
        BigDecimal highestDebits = BigDecimal.ZERO;
        for (AccountSummary summary : summaries) {
            if (summary.totalDebits().compareTo(highestDebits) > 0) {
                topSpender = summary.accountId();
                highestDebits = summary.totalDebits();
            }
        }
        return topSpender;
    }
}
