package com.example.webautomate.report;
import com.example.webautomate.model.AutomationRunReport;
import com.example.webautomate.model.ReportExecutionResult;
import com.example.webautomate.model.ReportParameterCombination;
import com.example.webautomate.model.TaskExecutionResult;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
class ExcelReportServiceTest {
    @Test
    void createsWorkbookWithSummaryAndTaskSheets() throws Exception {
        var now = Instant.now();
        var report = new AutomationRunReport(
                now,
                now.plusSeconds(2),
                Duration.ofSeconds(2),
                2,
                2,
                0,
                "SUCCESS",
                List.of(
                        TaskExecutionResult.success("Open", Duration.ofMillis(100)),
                        TaskExecutionResult.success("Close", Duration.ofMillis(120))
                ),
                List.of()
        );
        ExcelReportService service = new ExcelReportService();
        byte[] bytes = service.generate(report);
        assertThat(bytes).isNotEmpty();
        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            assertThat(workbook.getSheet("Summary")).isNotNull();
            assertThat(workbook.getSheet("Tasks")).isNotNull();
            assertThat(workbook.getSheet("Tasks").getLastRowNum()).isEqualTo(2);
            // No report results configured, so this sheet should not exist
            assertThat(workbook.getSheet("Report Results")).isNull();
        }
    }

    @Test
    void createsReportResultsSheetWhenPresent() throws Exception {
        var now = Instant.now();
        var combo = new ReportParameterCombination("VendorA", "Summary", "Monthly", "US", "East", "2024-01-01");
        var reportResults = List.of(
                ReportExecutionResult.success(combo, 42),
                ReportExecutionResult.failure(combo, "Timeout waiting for download")
        );
        var report = new AutomationRunReport(
                now,
                now.plusSeconds(5),
                Duration.ofSeconds(5),
                2,
                1,
                1,
                "FAILED",
                List.of(TaskExecutionResult.success("Open", Duration.ofMillis(100))),
                reportResults
        );
        ExcelReportService service = new ExcelReportService();
        byte[] bytes = service.generate(report);
        assertThat(bytes).isNotEmpty();
        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            assertThat(workbook.getSheet("Report Results")).isNotNull();
            // Header + 2 data rows
            assertThat(workbook.getSheet("Report Results").getLastRowNum()).isEqualTo(2);
        }
    }
}
