package com.hayden.analyzer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

class TransactionLoaderTest {
    private final TransactionLoader loader = new TransactionLoader(new ObjectMapper());

    @Test
    void loadsValidTransactionsAndSkipsInvalidOnes() throws IOException {
        String json = """
            [
              {"accountId":"A","type":"CREDIT","amount":100.00,"timestamp":"2026-01-01T00:00:00Z"},
              {"accountId":"B","type":"TRANSFER","amount":25.00,"timestamp":"2026-01-01T00:00:00Z"},
              {"accountId":"","type":"CREDIT","amount":100.00,"timestamp":"2026-01-01T00:00:00Z"},
              {"accountId":"C","type":"DEBIT","amount":0,"timestamp":"2026-01-01T00:00:00Z"}
            ]
            """;

        var transactions = loader.load(inputStream(json));

        assertThat(transactions).hasSize(1);
        assertThat(transactions.get(0).accountId()).isEqualTo("A");
        assertThat(transactions.get(0).type()).isEqualTo(Transaction.Type.CREDIT);
        assertThat(transactions.get(0).amount()).isEqualByComparingTo("100.00");
        assertThat(transactions.get(0).timestamp()).isEqualTo(Instant.parse("2026-01-01T00:00:00Z"));
    }

    @Test
    void keepsTransactionsWithMissingOrUnparseableTimestamp() throws IOException {
        String json = """
            [
              {"accountId":"A","type":"CREDIT","amount":100.00},
              {"accountId":"B","type":"DEBIT","amount":10.00,"timestamp":"not-an-instant"}
            ]
            """;

        var transactions = loader.load(inputStream(json));

        assertThat(transactions).extracting(Transaction::accountId).containsExactly("A", "B");
        assertThat(transactions).extracting(Transaction::timestamp).containsOnlyNulls();
    }

    @Test
    void keepsDecimalAmountsExactlyAsWritten() throws IOException {
        String json = """
            [
              {"accountId":"A","type":"CREDIT","amount":12345678901234567.89,"timestamp":"2026-01-01T00:00:00Z"},
              {"accountId":"B","type":"CREDIT","amount":100.50,"timestamp":"2026-01-01T00:00:00Z"}
            ]
            """;

        var transactions = loader.load(inputStream(json));

        assertThat(transactions).extracting(Transaction::amount)
            .containsExactly(new BigDecimal("12345678901234567.89"), new BigDecimal("100.50"));
    }

    @Test
    void acceptsNumericStringAmountsAndSkipsOtherStrings() throws IOException {
        String json = """
            [
              {"accountId":"A","type":"CREDIT","amount":"50","timestamp":"2026-01-01T00:00:00Z"},
              {"accountId":"B","type":"CREDIT","amount":" 12.30 ","timestamp":"2026-01-01T00:00:00Z"},
              {"accountId":"C","type":"CREDIT","amount":"abc","timestamp":"2026-01-01T00:00:00Z"},
              {"accountId":"D","type":"CREDIT","amount":"","timestamp":"2026-01-01T00:00:00Z"}
            ]
            """;

        var transactions = loader.load(inputStream(json));

        assertThat(transactions).extracting(Transaction::amount)
            .containsExactly(new BigDecimal("50"), new BigDecimal("12.30"));
    }

    @Test
    void rejectsInputThatIsNotAJsonArray() {
        assertThatThrownBy(() -> loader.load(inputStream("""
            {"accountId":"A","type":"CREDIT","amount":100.00,"timestamp":"2026-01-01T00:00:00Z"}
            """)))
            .isInstanceOf(IOException.class)
            .hasMessage("Input must be a JSON array of transactions");
    }

    private static ByteArrayInputStream inputStream(String json) {
        return new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
    }
}
