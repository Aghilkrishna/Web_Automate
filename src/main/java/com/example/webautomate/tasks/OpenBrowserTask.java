package com.example.webautomate.tasks;
import com.example.webautomate.driver.WebDriverFactory;
import com.example.webautomate.model.AutomationContext;
import com.example.webautomate.pipeline.AutomationTask;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
@Component
@Order(1)
public class OpenBrowserTask implements AutomationTask {
    private final WebDriverFactory webDriverFactory;
    public OpenBrowserTask(WebDriverFactory webDriverFactory) {
        this.webDriverFactory = webDriverFactory;
    }
    @Override
    public String getName() {
        return "Open browser and navigate to base URL";
    }
    @Override
    public void execute(AutomationContext context) {
        context.setWebDriver(webDriverFactory.createDriver(context.getProperties()));
        context.getWebDriver().get(context.getProperties().getBaseUrl());
    }
}
