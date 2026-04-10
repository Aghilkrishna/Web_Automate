package com.example.webautomate.service;
import com.example.webautomate.config.TestSuiteProperties;
import com.example.webautomate.driver.WebDriverFactory;
import com.example.webautomate.model.AutomationContext;
import com.example.webautomate.model.AutomationRunReport;
import com.example.webautomate.model.TaskExecutionResult;
import com.example.webautomate.pipeline.AutomationTask;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
@Service
public class AutomationRunnerService {
    private static final Logger log = LoggerFactory.getLogger(AutomationRunnerService.class);
    private final TaskPipeline taskPipeline;
    private final TestSuiteProperties properties;
    private final RunHistoryService runHistoryService;
    private final WebDriverFactory webDriverFactory;
    public AutomationRunnerService(TaskPipeline taskPipeline,
                                   TestSuiteProperties properties,
                                   RunHistoryService runHistoryService,
                                   WebDriverFactory webDriverFactory) {
        this.taskPipeline = taskPipeline;
        this.properties = properties;
        this.runHistoryService = runHistoryService;
        this.webDriverFactory = webDriverFactory;
    }
    public AutomationRunReport runSuite() {
        log.info("=== Automation suite starting ===");
        Instant suiteStart = Instant.now();
        AutomationContext context = new AutomationContext(properties);
        List<TaskExecutionResult> results = new ArrayList<>();
        int successCount = 0;
        int failureCount = 0;
        boolean hadFailure = false;
        try {
            for (AutomationTask task : taskPipeline.getOrderedTasks()) {
                log.info("[TASK] {} ...", task.getName());
                Instant taskStart = Instant.now();
                try {
                    task.execute(context);
                    Duration duration = Duration.between(taskStart, Instant.now());
                    results.add(TaskExecutionResult.success(task.getName(), duration));
                    successCount++;
                    log.info("[PASS] {} ({}ms)", task.getName(), duration.toMillis());
                } catch (Exception exception) {
                    Duration duration = Duration.between(taskStart, Instant.now());
                    results.add(TaskExecutionResult.failure(task.getName(), duration, exception.getMessage()));
                    failureCount++;
                    hadFailure = true;
                    log.error("[FAIL] {} ({}ms): {}", task.getName(), duration.toMillis(), exception.getMessage());
                    if (properties.getExecution().isFailFast()) {
                        log.warn("Stopping suite early due to fail-fast=true");
                        break;
                    }
                }
            }
        } finally {
            if (hadFailure) {
                int holdSeconds = properties.getExecution().getFailureHoldSeconds();
                if (holdSeconds > 0 && context.getWebDriver() != null) {
                    log.info("Keeping browser open for {}s so you can inspect the failure...", holdSeconds);
                    try {
                        Thread.sleep(holdSeconds * 1000L);
                    } catch (InterruptedException ignored) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
            webDriverFactory.closeDriver(context.getWebDriver());
            context.setWebDriver(null);
        }
        Instant suiteEnd = Instant.now();
        String status = failureCount == 0 ? "SUCCESS" : "FAILED";
        log.info("=== Suite {} | tasks={} passed={} failed={} duration={}ms ===",
                status, results.size(), successCount, failureCount,
                Duration.between(suiteStart, suiteEnd).toMillis());
        AutomationRunReport report = new AutomationRunReport(
                suiteStart,
                suiteEnd,
                Duration.between(suiteStart, suiteEnd),
                results.size(),
                successCount,
                failureCount,
                status,
                List.copyOf(results),
                List.copyOf(context.getReportResults())
        );
        runHistoryService.save(report);
        return report;
    }
}
