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
@Order(2)
public class LoginTask implements AutomationTask {
    @Override
    public String getName() {
        return "Login with configured credentials";
    }
    @Override
    public void execute(AutomationContext context) {
        var properties = context.getProperties();
        var locators = properties.getLocators();
        var driver = context.getWebDriver();
        var wait = new WebDriverWait(driver,
                Duration.ofSeconds(properties.getExecution().getElementWaitSeconds()));

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(locators.getUsernameField())))
                .sendKeys(properties.getCredentials().getUsername());

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(locators.getPasswordField())))
                .sendKeys(properties.getCredentials().getPassword());

        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector(locators.getLoginButton())))
                .click();
    }
}
