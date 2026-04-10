package com.example.webautomate.service;
import com.example.webautomate.config.TestSuiteProperties;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
@Component
public class StartupSuiteRunner implements CommandLineRunner {
    private final TestSuiteProperties properties;
    private final AutomationRunnerService automationRunnerService;
    public StartupSuiteRunner(TestSuiteProperties properties, AutomationRunnerService automationRunnerService) {
        this.properties = properties;
        this.automationRunnerService = automationRunnerService;
    }
    @Override
    public void run(String... args) {
        if (properties.getExecution().isEnabled()) {
            automationRunnerService.runSuite();
        }
    }
}
