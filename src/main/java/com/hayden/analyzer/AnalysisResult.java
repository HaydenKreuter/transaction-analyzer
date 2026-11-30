package com.hayden.analyzer;

import java.util.List;

public record AnalysisResult(List<AccountSummary> summaries, String topSpender) {}
