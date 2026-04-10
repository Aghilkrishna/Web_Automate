package com.example.webautomate.report;
import com.example.webautomate.model.AutomationRunReport;
import com.example.webautomate.model.ReportExecutionResult;
import com.example.webautomate.model.TaskExecutionResult;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
@Service
public class ExcelReportService {
    public byte[] generate(AutomationRunReport report) {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            // ── Styles ───────────────────────────────────────────────────────
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // ── Summary sheet ────────────────────────────────────────────────
            Sheet summarySheet = workbook.createSheet("Summary");
            int rowIndex = 0;
            rowIndex = writeSummaryRow(summarySheet, rowIndex, "Suite status",    report.status());
            rowIndex = writeSummaryRow(summarySheet, rowIndex, "Started at",     report.startedAt().toString());
            rowIndex = writeSummaryRow(summarySheet, rowIndex, "Ended at",       report.endedAt().toString());
            rowIndex = writeSummaryRow(summarySheet, rowIndex, "Total tasks",    String.valueOf(report.totalTasks()));
            rowIndex = writeSummaryRow(summarySheet, rowIndex, "Success count",  String.valueOf(report.successCount()));
            writeSummaryRow(summarySheet, rowIndex, "Failure count", String.valueOf(report.failureCount()));
            summarySheet.autoSizeColumn(0);
            summarySheet.autoSizeColumn(1);

            // ── Tasks sheet ──────────────────────────────────────────────────
            Sheet tasksSheet = workbook.createSheet("Tasks");
            Row taskHeader = tasksSheet.createRow(0);
            writeHeaderRow(taskHeader, headerStyle, "Task", "Status", "Duration (ms)", "Message");
            int taskRow = 1;
            for (TaskExecutionResult result : report.taskResults()) {
                Row row = tasksSheet.createRow(taskRow++);
                row.createCell(0).setCellValue(result.taskName());
                row.createCell(1).setCellValue(result.status());
                row.createCell(2).setCellValue(result.duration().toMillis());
                row.createCell(3).setCellValue(result.message());
            }
            autoSize(tasksSheet, 4);

            // ── Report Results sheet ─────────────────────────────────────────
            List<ReportExecutionResult> reportResults = report.reportResults();
            if (reportResults != null && !reportResults.isEmpty()) {
                Sheet resultsSheet = workbook.createSheet("Report Results");
                Row resHeader = resultsSheet.createRow(0);
                writeHeaderRow(resHeader, headerStyle,
                        "Vendor", "Report Level", "Report Type", "Market", "Region", "Date",
                        "Status", "Record Count", "Message");
                int resRow = 1;
                for (ReportExecutionResult r : reportResults) {
                    Row row = resultsSheet.createRow(resRow++);
                    row.createCell(0).setCellValue(r.vendor());
                    row.createCell(1).setCellValue(r.reportLevel());
                    row.createCell(2).setCellValue(r.reportType());
                    row.createCell(3).setCellValue(r.market());
                    row.createCell(4).setCellValue(r.region());
                    row.createCell(5).setCellValue(r.date());
                    row.createCell(6).setCellValue(r.success() ? "SUCCESS" : "FAILED");
                    row.createCell(7).setCellValue(r.recordCount());
                    row.createCell(8).setCellValue(r.message());
                }
                autoSize(resultsSheet, 9);
            }

            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to generate Excel report", exception);
        }
    }

    private int writeSummaryRow(Sheet sheet, int rowIndex, String key, String value) {
        Row row = sheet.createRow(rowIndex);
        row.createCell(0).setCellValue(key);
        row.createCell(1).setCellValue(value);
        return rowIndex + 1;
    }

    private void writeHeaderRow(Row row, CellStyle style, String... labels) {
        for (int i = 0; i < labels.length; i++) {
            Cell cell = row.createCell(i);
            cell.setCellValue(labels[i]);
            cell.setCellStyle(style);
        }
    }

    private void autoSize(Sheet sheet, int columns) {
        for (int i = 0; i < columns; i++) {
            sheet.autoSizeColumn(i);
        }
    }
}
