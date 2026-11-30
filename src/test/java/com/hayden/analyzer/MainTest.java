package com.hayden.analyzer;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

public class MainTest {
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void producesExampleOutputForExampleInput() throws IOException {
        String input = """
            [
              { "accountId": "A100", "type": "credit", "amount": 500, "timestamp": "2026-05-10T10:00:00Z" },
              { "accountId": "A100", "type": "debit",  "amount": 200, "timestamp": "2026-05-10T12:00:00Z" },
              { "accountId": "B200", "type": "debit",  "amount": 50,  "timestamp": "2026-05-10T11:00:00Z" },
              { "accountId": "B200", "type": "credit", "amount": 20,  "timestamp": "2026-05-10T13:00:00Z" },
              { "accountId": "",     "type": "credit", "amount": 100, "timestamp": "2026-05-10T14:00:00Z" }
            ]
            """;
        String expected = """
            {
              "summaries": [
                {
                  "accountId": "A100",
                  "totalCredits": 500,
                  "totalDebits": 200,
                  "endingBalance": 300,
                  "largestTransaction": 500,
                  "transactionCount": 2,
                  "overdrawn": false
                },
                {
                  "accountId": "B200",
                  "totalCredits": 20,
                  "totalDebits": 50,
                  "endingBalance": -30,
                  "largestTransaction": 50,
                  "transactionCount": 2,
                  "overdrawn": true
                }
              ],
              "topSpender": "A100"
            }
            """;

        String output = Main.analyze(inputStream(input));

        assertThat(mapper.readTree(output)).isEqualTo(mapper.readTree(expected));
    }

    @Test
    void printsAmountsInPlainNotation() throws IOException {
        String input = """
            [
              { "accountId": "A", "type": "credit", "amount": 1e2, "timestamp": "2026-05-10T10:00:00Z" }
            ]
            """;

        String output = Main.analyze(inputStream(input));

        assertThat(mapper.readTree(output).at("/summaries/0/largestTransaction").asText()).isEqualTo("100");
    }

    private static ByteArrayInputStream inputStream(String json) {
        return new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
    }
}
