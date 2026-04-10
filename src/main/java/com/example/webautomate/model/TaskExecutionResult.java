package com.example.webautomate.model;
import java.time.Duration;
public record TaskExecutionResult(
        String taskName,
        String status,
        Duration duration,
        String message
) {
    public static TaskExecutionResult success(String taskName, Duration duration) {
        return new TaskExecutionResult(taskName, "SUCCESS", duration, "Completed");
    }
    public static TaskExecutionResult failure(String taskName, Duration duration, String message) {
        return new TaskExecutionResult(taskName, "FAILED", duration, message);
    }
}
