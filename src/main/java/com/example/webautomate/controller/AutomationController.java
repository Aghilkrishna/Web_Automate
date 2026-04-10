package com.example.webautomate.controller;
import com.example.webautomate.model.AutomationRunReport;
import com.example.webautomate.report.ExcelReportService;
import com.example.webautomate.service.AutomationRunnerService;
import com.example.webautomate.service.RunHistoryService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
@Controller
public class AutomationController {
    private final AutomationRunnerService automationRunnerService;
    private final RunHistoryService runHistoryService;
    private final ExcelReportService excelReportService;
    public AutomationController(AutomationRunnerService automationRunnerService,
                                RunHistoryService runHistoryService,
                                ExcelReportService excelReportService) {
        this.automationRunnerService = automationRunnerService;
        this.runHistoryService = runHistoryService;
        this.excelReportService = excelReportService;
    }
    @PostMapping("/suite/run")
    @ResponseBody
    public AutomationRunReport runSuite() {
        return automationRunnerService.runSuite();
    }
    @GetMapping("/reports/latest")
    public String latestReport(Model model) {
        model.addAttribute("report", runHistoryService.latest().orElse(null));
        return "report";
    }
    @GetMapping("/reports/latest.xlsx")
    public ResponseEntity<byte[]> latestExcelReport() {
        var report = runHistoryService.latest()
                .orElseThrow(() -> new IllegalStateException("No automation run available."));
        byte[] content = excelReportService.generate(report);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                ))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename("automation-report.xlsx")
                        .build()
                        .toString())
                .body(content);
    }
}
