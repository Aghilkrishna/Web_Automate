package com.example.webautomate.tasks;
import com.example.webautomate.model.AutomationContext;
import com.example.webautomate.pipeline.AutomationTask;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.time.Duration;
@Component
@Order(5)
public class LogoutTask implements AutomationTask {

    @Override
    public String getName() {
        return "Logout";
    }

    @Override
    public void execute(AutomationContext context) {
        var wait = new WebDriverWait(context.getWebDriver(),
                Duration.ofSeconds(context.getProperties().getExecution().getElementWaitSeconds()));
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector(context.getProperties().getLocators().getLogoutButton())))
                .click();
    }
}
