package com.example.webautomate.model;

import com.example.webautomate.config.TestSuiteProperties;
import org.openqa.selenium.WebDriver;

import java.util.ArrayList;
import java.util.List;

public class AutomationContext {
    private final TestSuiteProperties properties;
    private WebDriver webDriver;
    private final List<ReportExecutionResult> reportResults = new ArrayList<>();

    public AutomationContext(TestSuiteProperties properties) {
        this.properties = properties;
    }

    public TestSuiteProperties getProperties() {
        return properties;
    }

    public WebDriver getWebDriver() {
        return webDriver;
    }

    public void setWebDriver(WebDriver webDriver) {
        this.webDriver = webDriver;
    }

    public List<ReportExecutionResult> getReportResults() {
        return reportResults;
    }
}
