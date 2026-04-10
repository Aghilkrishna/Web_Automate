package com.example.webautomate.tasks;

import com.example.webautomate.model.AutomationContext;
import com.example.webautomate.model.ReportExecutionResult;
import com.example.webautomate.model.ReportParameterCombination;
import com.example.webautomate.pipeline.AutomationTask;
import com.example.webautomate.service.ReportParameterService;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Iterates over every combination produced by {@link ReportParameterService},
 * fills the report generation form, triggers the download, reads the CSV and
 * records the result (success + record count, or failure + error message) in
 * the shared {@link AutomationContext}.
 *
 * <p>Order 4 — runs after login and navigation to the report menu URL.</p>
 */
@Component
@Order(4)
public class GenerateReportForAllCombinationsTask implements AutomationTask {

    private static final Logger log = LoggerFactory.getLogger(GenerateReportForAllCombinationsTask.class);

    private final ReportParameterService reportParameterService;

    public GenerateReportForAllCombinationsTask(ReportParameterService reportParameterService) {
        this.reportParameterService = reportParameterService;
    }

    @Override
    public String getName() {
        return "Generate reports for all parameter combinations";
    }

    @Override
    public void execute(AutomationContext context) {
        List<ReportParameterCombination> combinations = reportParameterService.generateCombinations();
        if (combinations.isEmpty()) {
            log.info("No report parameter combinations configured – skipping report generation task.");
            return;
        }

        var props        = context.getProperties();
        var reportProps  = props.getReport();
        var locators     = reportProps.getLocators();
        WebDriver driver = context.getWebDriver();
        long waitSecs    = props.getExecution().getElementWaitSeconds();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(waitSecs));

        // Ensure download directory exists
        new File(reportProps.getDownloadDir()).mkdirs();

        log.info("Running {} report parameter combination(s)", combinations.size());

        for (ReportParameterCombination combo : combinations) {
            log.info("[COMBO] Starting: {}", combo.getLabel());
            try {
                // ── Navigate to report menu ──────────────────────────────────
                driver.get(reportProps.getMenuUrl());

                // ── Snapshot current CSV files before interaction ────────────
                Set<String> existingCsvFiles = snapshotCsvFiles(reportProps.getDownloadDir());

                // ── Fill form fields ─────────────────────────────────────────
                selectDropdownByText(wait, locators.getVendorDropdown(), combo.vendor());
                selectDropdownByText(wait, locators.getReportLevelDropdown(), combo.reportLevel());
                selectDropdownByText(wait, locators.getReportTypeDropdown(), combo.reportType());
                selectDropdownByText(wait, locators.getMarketDropdown(), combo.market());
                selectDropdownByText(wait, locators.getRegionDropdown(), combo.region());
                fillTextField(wait, locators.getDateField(), combo.date());

                // ── Click Generate ───────────────────────────────────────────
                wait.until(ExpectedConditions.elementToBeClickable(
                        By.cssSelector(locators.getGenerateButton()))).click();
                log.debug("[COMBO] Generate clicked for: {}", combo.getLabel());

                // ── Handle optional explicit download link ────────────────────
                if (isPresent(locators.getDownloadLink())) {
                    try {
                        WebElement dlLink = wait.until(ExpectedConditions.elementToBeClickable(
                                By.cssSelector(locators.getDownloadLink())));
                        dlLink.click();
                        log.debug("[COMBO] Download link clicked");
                    } catch (Exception ex) {
                        log.warn("[COMBO] Could not click download link ({}), continuing with file poll",
                                ex.getMessage());
                    }
                }

                // ── Handle any new browser tabs opened during generation ──────
                closeExtraTabs(driver);

                // ── Wait for new CSV and count records ────────────────────────
                int recordCount = waitForNewCsvAndCount(
                        reportProps.getDownloadDir(), existingCsvFiles, waitSecs);

                context.getReportResults().add(ReportExecutionResult.success(combo, recordCount));
                log.info("[OK] {} → {} data record(s)", combo.getLabel(), recordCount);

            } catch (Exception ex) {
                log.error("[FAIL] {}: {}", combo.getLabel(), ex.getMessage(), ex);
                context.getReportResults().add(ReportExecutionResult.failure(combo, ex.getMessage()));
                // Clean up any stray tabs before the next iteration
                closeExtraTabs(driver);
            }
        }

        log.info("Report generation complete: {} combination(s) processed", combinations.size());
    }

    // ── Form helpers ──────────────────────────────────────────────────────────

    private void selectDropdownByText(WebDriverWait wait, String cssSelector, String visibleText) {
        if (!isPresent(cssSelector) || !isPresent(visibleText)) return;
        WebElement el = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector(cssSelector)));
        new Select(el).selectByVisibleText(visibleText);
    }

    private void fillTextField(WebDriverWait wait, String cssSelector, String value) {
        if (!isPresent(cssSelector) || !isPresent(value)) return;
        WebElement el = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector(cssSelector)));
        el.clear();
        el.sendKeys(value);
    }

    private boolean isPresent(String value) {
        return value != null && !value.isBlank();
    }

    // ── Tab management ────────────────────────────────────────────────────────

    private void closeExtraTabs(WebDriver driver) {
        List<String> handles = new ArrayList<>(driver.getWindowHandles());
        if (handles.size() <= 1) return;
        String mainHandle = handles.get(0);
        for (int i = 1; i < handles.size(); i++) {
            driver.switchTo().window(handles.get(i)).close();
        }
        driver.switchTo().window(mainHandle);
    }

    // ── Download detection ────────────────────────────────────────────────────

    /** Returns the names of all .csv files currently in the download directory. */
    private Set<String> snapshotCsvFiles(String downloadDir) {
        File[] files = new File(downloadDir).listFiles(
                f -> f.isFile() && f.getName().toLowerCase().endsWith(".csv"));
        if (files == null) return Set.of();
        return Arrays.stream(files).map(File::getName).collect(Collectors.toSet());
    }

    /**
     * Polls the download directory until a CSV file appears that was NOT in
     * {@code existingFiles}.  Once found, counts data rows (lines − 1 for header)
     * and deletes the file so subsequent combinations get a clean slate.
     */
    private int waitForNewCsvAndCount(String downloadDir, Set<String> existingFiles, long waitSecs)
            throws InterruptedException {

        long deadline = System.currentTimeMillis() + waitSecs * 1_000L;

        while (System.currentTimeMillis() < deadline) {
            File[] candidates = new File(downloadDir).listFiles(f ->
                    f.isFile()
                    && f.getName().toLowerCase().endsWith(".csv")
                    && !f.getName().endsWith(".crdownload")
                    && !existingFiles.contains(f.getName()));

            if (candidates != null && candidates.length > 0) {
                // Pick the newest file among any matches
                File newest = candidates[0];
                for (File f : candidates) {
                    if (f.lastModified() > newest.lastModified()) newest = f;
                }
                return countAndDelete(newest.toPath());
            }

            Thread.sleep(500);
        }

        throw new RuntimeException(
                "Timed out waiting for CSV download in directory: " + downloadDir);
    }

    private int countAndDelete(Path csvPath) {
        try {
            List<String> lines = Files.readAllLines(csvPath);
            // Subtract header row; ensure non-negative
            int dataRows = Math.max(0, lines.size() - 1);
            Files.deleteIfExists(csvPath);
            return dataRows;
        } catch (IOException ex) {
            throw new RuntimeException("Failed to read downloaded CSV: " + csvPath, ex);
        }
    }
}

