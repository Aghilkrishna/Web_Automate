package com.example.webautomate.tasks;
import com.example.webautomate.driver.WebDriverFactory;
import com.example.webautomate.model.AutomationContext;
import com.example.webautomate.pipeline.AutomationTask;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
@Component
@Order(6)
public class CloseBrowserTask implements AutomationTask {
    private final WebDriverFactory webDriverFactory;
    public CloseBrowserTask(WebDriverFactory webDriverFactory) {
        this.webDriverFactory = webDriverFactory;
    }
    @Override
    public String getName() {
        return "Close browser";
    }
    @Override
    public void execute(AutomationContext context) {
        webDriverFactory.closeDriver(context.getWebDriver());
        context.setWebDriver(null);
    }
}
