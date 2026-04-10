package com.example.webautomate.service;
import com.example.webautomate.config.TestSuiteProperties;
import com.example.webautomate.driver.WebDriverFactory;
import com.example.webautomate.model.AutomationContext;
import com.example.webautomate.pipeline.AutomationTask;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
class AutomationRunnerServiceTest {
    @Test
    void stopsOnFailureWhenFailFastEnabled() {
        TestSuiteProperties properties = new TestSuiteProperties();
        properties.setBaseUrl("https://example.com");
        properties.setPostLoginUrl("https://example.com/home");
        properties.getCredentials().setUsername("u");
        properties.getCredentials().setPassword("p");
        properties.getLocators().setUsernameField("#u");
        properties.getLocators().setPasswordField("#p");
        properties.getLocators().setLoginButton("#l");
        properties.getLocators().setLogoutButton("#o");
        properties.getExecution().setFailFast(true);
        AutomationTask okTask = new StubTask("ok", false);
        AutomationTask badTask = new StubTask("bad", true);
        AutomationTask skippedTask = new StubTask("skipped", false);
        TaskPipeline taskPipeline = new TaskPipeline(List.of(okTask, badTask, skippedTask));
        RunHistoryService history = new RunHistoryService();
        WebDriverFactory factory = new WebDriverFactory();
        AutomationRunnerService service = new AutomationRunnerService(taskPipeline, properties, history, factory);
        var report = service.runSuite();
        assertThat(report.totalTasks()).isEqualTo(2);
        assertThat(report.successCount()).isEqualTo(1);
        assertThat(report.failureCount()).isEqualTo(1);
        assertThat(report.status()).isEqualTo("FAILED");
    }
    private static class StubTask implements AutomationTask {
        private final String name;
        private final boolean fail;
        private StubTask(String name, boolean fail) {
            this.name = name;
            this.fail = fail;
        }
        @Override
        public String getName() {
            return name;
        }
        @Override
        public void execute(AutomationContext context) {
            if (fail) {
                throw new RuntimeException("boom");
            }
        }
    }
}
