package com.example.webautomate.model;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
public record AutomationRunReport(
        Instant startedAt,
        Instant endedAt,
        Duration totalDuration,
        int totalTasks,
        int successCount,
        int failureCount,
        String status,
        List<TaskExecutionResult> taskResults,
        List<ReportExecutionResult> reportResults
) {
}
