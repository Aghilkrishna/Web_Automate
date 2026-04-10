package com.example.webautomate.model;

/**
 * Immutable value object representing a single permutation of report parameters.
 */
public record ReportParameterCombination(
        String vendor,
        String reportLevel,
        String reportType,
        String market,
        String region,
        String date
) {
    /** Human-readable label used in logs and Excel output. */
    public String getLabel() {
        return String.join(" | ", vendor, reportLevel, reportType, market, region, date);
    }
}

