package com.example.webautomate.model;

/**
 * Captures the outcome of running a single report parameter combination.
 */
public record ReportExecutionResult(
        String vendor,
        String reportLevel,
        String reportType,
        String market,
        String region,
        String date,
        boolean success,
        int recordCount,
        String message
) {
    public static ReportExecutionResult success(ReportParameterCombination combo, int recordCount) {
        return new ReportExecutionResult(
                combo.vendor(), combo.reportLevel(), combo.reportType(),
                combo.market(), combo.region(), combo.date(),
                true, recordCount, "Report generated successfully");
    }

    public static ReportExecutionResult failure(ReportParameterCombination combo, String message) {
        return new ReportExecutionResult(
                combo.vendor(), combo.reportLevel(), combo.reportType(),
                combo.market(), combo.region(), combo.date(),
                false, 0, message);
    }
}

