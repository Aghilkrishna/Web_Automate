package com.example.webautomate.tasks;
import com.example.webautomate.model.AutomationContext;
import com.example.webautomate.pipeline.AutomationTask;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
@Component
@Order(3)
public class NavigateTask implements AutomationTask {
    @Override
    public String getName() {
        return "Navigate to post-login URL";
    }
    @Override
    public void execute(AutomationContext context) {
        context.getWebDriver().get(context.getProperties().getPostLoginUrl());
    }
}
