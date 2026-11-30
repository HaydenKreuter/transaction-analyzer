package com.hayden.analyzer;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.cfg.JsonNodeFeature;

public class TransactionLoader {
    private final ObjectMapper mapper;

    public TransactionLoader(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public List<Transaction> load(InputStream in) throws IOException {
        JsonNode root = mapper.reader()
            .with(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
            .without(JsonNodeFeature.STRIP_TRAILING_BIGDECIMAL_ZEROES)
            .readTree(in);
        if (root == null || !root.isArray()) {
            throw new IOException("Input must be a JSON array of transactions");
        }

        List<Transaction> transactions = new ArrayList<>();
        for (JsonNode node : root) {
            Transaction.tryCreate(
                text(node, "accountId"),
                text(node, "type"),
                decimal(node, "amount"),
                instant(node, "timestamp")
            ).ifPresent(transactions::add);
        }
        return transactions;
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.path(field);
        return value.isTextual() ? value.asText() : null;
    }

    private static BigDecimal decimal(JsonNode node, String field) {
        JsonNode value = node.path(field);
        if (value.isNumber()) return value.decimalValue();
        if (!value.isTextual()) return null;
        try {
            return new BigDecimal(value.asText().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Instant instant(JsonNode node, String field) {
        String raw = text(node, field);
        if (raw == null) return null;
        try {
            return Instant.parse(raw);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
