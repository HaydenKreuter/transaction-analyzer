package com.hayden.analyzer;

import com.fasterxml.jackson.core.StreamWriteFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        try (InputStream in = new FileInputStream("sample-input.json")) {
            System.out.println(analyze(in));
        }
    }

    static String analyze(InputStream in) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        TransactionLoader loader = new TransactionLoader(mapper);
        List<Transaction> transactions = loader.load(in);

        TransactionAnalyzer analyzer = new TransactionAnalyzer();
        AnalysisResult result = analyzer.analyze(transactions);
        return mapper.writerWithDefaultPrettyPrinter()
            .with(StreamWriteFeature.WRITE_BIGDECIMAL_AS_PLAIN)
            .writeValueAsString(result);
    }
}
